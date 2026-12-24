package com.example.mymandarin

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.PlaybackParams
import android.os.StatFs
import ggtts.Ggtts
import ggtts.GgttsException
import ggtts.PieceListener
import com.example.mymandarin.nllb.ModelFileSpec
import com.example.mymandarin.nllb.SharedNllbModelStore
import com.example.mymandarin.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

enum class QwenVoiceStatus { PLAYED, MODEL_MISSING, CANCELLED, FAILED }
data class QwenVoiceResult(val status: QwenVoiceStatus, val message: String = "")

/** Local-only Qwen3-TTS. Models are opt-in downloads; synthesis never calls a hosted inference API. */
class QwenVoiceEngine(context: Context) {
    private val app = context.applicationContext
    private val modelsDir = File(app.filesDir, "voice-models")
    private val cacheDir = File(app.filesDir, "qwen-voice-cache")
    private val sharedStore = SharedNllbModelStore(app)
    private val sharedFolderName = "qwen3-tts-general"
    private val sharedMetadataName = "qwen3-tts.properties"
    private val sharedFiles = listOf(
        ModelFileSpec(GENERAL_TALKER, TALKER_BYTES, TALKER_SHA),
        ModelFileSpec(GENERAL_CODEC, CODEC_BYTES, CODEC_SHA)
    )
    private val cancelled = AtomicBoolean(false)

    @Volatile private var activeTrack: AudioTrack? = null

    companion object {
        const val GENERAL_TALKER = "qwen-talker-0.6b-customvoice-Q4_K_M.gguf"
        const val GENERAL_CODEC = "qwen-tokenizer-12hz-Q4_K_M.gguf"
        private const val TALKER_BYTES = 604_878_080L
        private const val CODEC_BYTES = 254_974_752L
        private const val TALKER_SHA = "b3a7e6613d80f8a703c06267fc1e94d48ce91932ab82ab6e31c50f4ca4868e1e"
        private const val CODEC_SHA = "cf3788b4d50aaa665fb6e57c170396aae03a3555fea52d2b5d0cda902d658039"
        private const val HF_REVISION = "9c57e72bc889ca381fe5e463dd9e22e8201e01fa"
        private const val BASE_URL = "https://huggingface.co/CC-TM/Qwen3-TTS-GGUF/resolve/$HF_REVISION/"
        private const val GENERAL_REQUIRED_BYTES = 1_100_000_000L
        private const val SAMPLE_RATE = 24_000

        fun splitAtPunctuation(text: String, maxChars: Int): List<String> {
            val clean = text.trim()
            if (clean.isEmpty()) return emptyList()
            val punctuation = "，。：；！？!?.,;\n"
            val chunks = mutableListOf<String>()
            var start = 0
            while (start < clean.length) {
                val hardEnd = minOf(start + maxChars, clean.length)
                if (hardEnd == clean.length) {
                    chunks += clean.substring(start)
                    break
                }
                val boundary = clean.substring(start, hardEnd).indexOfLast { it in punctuation }
                val end = if (boundary >= 0 && boundary >= maxChars / 2) start + boundary + 1 else hardEnd
                chunks += clean.substring(start, end)
                start = end
            }
            return chunks.filter { it.isNotBlank() }
        }
    }

    fun hasGeneralModels(): Boolean =
        (File(modelsDir, GENERAL_TALKER).let { it.isFile && it.length() == TALKER_BYTES } &&
            File(modelsDir, GENERAL_CODEC).let { it.isFile && it.length() == CODEC_BYTES }) ||
            sharedStore.hasExternalModel(sharedFolderName, sharedFiles, sharedMetadataName)

    fun sharedModelMetadata(): String? = sharedStore.readExternalMetadata(sharedFolderName, sharedMetadataName)

    /** Restore the shared master into this APK's private GGUF working directory. */
    suspend fun prepareSharedModels(): Boolean = withContext(Dispatchers.IO) {
        // Do not trust size-only local cache checks before loading multi-hundred-MB GGUF files.
        val localFiles = listOf(
            GENERAL_TALKER to (TALKER_BYTES to TALKER_SHA),
            GENERAL_CODEC to (CODEC_BYTES to CODEC_SHA)
        )
        val localValid = localFiles.all { (name, expected) ->
            val file = File(modelsDir, name)
            file.isFile && file.length() == expected.first && sha256File(file) == expected.second
        }
        if (localValid) return@withContext true
        // Remove damaged local copies so the verified shared archive can restore cleanly.
        localFiles.forEach { (name, expected) ->
            val file = File(modelsDir, name)
            if (file.exists() && (!file.isFile || file.length() != expected.first ||
                    runCatching { sha256File(file) != expected.second }.getOrDefault(true))) {
                file.delete()
            }
        }
        if (!sharedStore.hasExternalModel(sharedFolderName, sharedFiles, sharedMetadataName)) return@withContext false
        sharedStore.restoreExternalInto(sharedFolderName, modelsDir, sharedFiles, sharedMetadataName)
        localFiles.all { (name, expected) ->
            val file = File(modelsDir, name)
            file.isFile && file.length() == expected.first && sha256File(file) == expected.second
        }
    }

    private fun sha256File(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun hasLocalGeneralModels(): Boolean =
        File(modelsDir, GENERAL_TALKER).let { it.isFile && it.length() == TALKER_BYTES } &&
            File(modelsDir, GENERAL_CODEC).let { it.isFile && it.length() == CODEC_BYTES }

    /** Publish an already-installed local voice pack after the user selects the shared folder. */
    suspend fun publishLocalModelsToShared(): Boolean = withContext(Dispatchers.IO) {
        if (!hasLocalGeneralModels()) return@withContext false
        sharedStore.publishExternalFrom(
            sharedFolderName, modelsDir, sharedFiles, sharedMetadataName,
            "qwen3-tts-general", "Qwen3-TTS GGUF multilingual voice pack",
            HF_REVISION, "Apache-2.0", BuildConfig.VERSION_NAME
        )
        true
    }

    /** Removes only the shared Qwen master; local APK copies are left untouched. */
    fun deleteSharedModels() = sharedStore.deleteExternalModel(sharedFolderName)

    /** Downloads the Apache-2.0 multilingual Qwen model from a pinned HF revision, verifying both SHA-256 hashes. */
    suspend fun installGeneralModels(progress: suspend (Long, Long) -> Unit): String? = withContext(Dispatchers.IO) {
        val total = TALKER_BYTES + CODEC_BYTES
        try {
            if (sharedStore.hasExternalModel(sharedFolderName, sharedFiles, sharedMetadataName)) {
                val restoreRequired = total + 100L * 1024L * 1024L
                if (StatFs(app.filesDir.absolutePath).availableBytes < restoreRequired) {
                    return@withContext "Not enough storage to restore the shared Qwen voice pack. Free at least ${restoreRequired / (1024 * 1024)} MB."
                }
                sharedStore.restoreExternalInto(sharedFolderName, modelsDir, sharedFiles, sharedMetadataName)
                return@withContext null
            }
            val required = total * 2L + 150L * 1024L * 1024L
            val available = StatFs(app.filesDir.absolutePath).availableBytes
            if (available < required) {
                return@withContext "Not enough free storage for the Qwen working copy and shared archive. Free at least ${required / (1024 * 1024)} MB."
            }
            modelsDir.mkdirs()
            NetworkCostGuard.requireUnmetered(app)
            downloadVerified(BASE_URL + GENERAL_TALKER, File(modelsDir, GENERAL_TALKER), TALKER_BYTES, TALKER_SHA) {
                copied -> progress(copied, total)
            }
            downloadVerified(BASE_URL + GENERAL_CODEC, File(modelsDir, GENERAL_CODEC), CODEC_BYTES, CODEC_SHA) {
                copied -> progress(TALKER_BYTES + copied, total)
            }
            sharedStore.publishExternalFrom(
                sharedFolderName, modelsDir, sharedFiles, sharedMetadataName,
                "qwen3-tts-general", "Qwen3-TTS GGUF multilingual voice pack",
                HF_REVISION, "Apache-2.0", BuildConfig.VERSION_NAME
            )
            null
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            e.message ?: "The Qwen voice pack could not be downloaded."
        }
    }

    suspend fun speak(text: String, language: Lang, speechRate: Float = 1.0f): QwenVoiceResult =
        withContext(Dispatchers.IO) {
            if (text.isBlank()) return@withContext QwenVoiceResult(QwenVoiceStatus.FAILED, "There is no text to speak.")
            cancelled.set(false)
            if (!hasLocalGeneralModels() && sharedStore.hasExternalModel(sharedFolderName, sharedFiles, sharedMetadataName)) {
                runCatching { prepareSharedModels() }
            }
            if (!hasLocalGeneralModels()) {
                return@withContext QwenVoiceResult(QwenVoiceStatus.MODEL_MISSING, "The shared Qwen voice pack could not be restored and verified. Open Offline models and retry.")
            }
            var engine: Ggtts? = null
            var track: AudioTrack? = null
            try {
                cacheDir.mkdirs()
                if (language == Lang.YUE) {
                    return@withContext QwenVoiceResult(QwenVoiceStatus.FAILED, "This legacy language entry is not supported.")
                }
                engine = run {
                    if (!hasLocalGeneralModels()) {
                        return@withContext QwenVoiceResult(QwenVoiceStatus.MODEL_MISSING, "Install the Qwen German/English/Mandarin voice pack first.")
                    }
                    val languageCode = when (language) {
                        Lang.DE -> "de"
                        Lang.EN -> "en"
                        Lang.ZH, Lang.ZH_HANT -> "zh"
                        else -> return@withContext QwenVoiceResult(QwenVoiceStatus.FAILED, "This Qwen voice pack does not support ${language.label}.")
                    }
                    val speaker = if (language == Lang.ZH || language == Lang.ZH_HANT) "Vivian" else "Ryan"
                    Ggtts.load(
                        engine = "qwen3-tts",
                        model = File(modelsDir, GENERAL_TALKER).absolutePath,
                        codec = File(modelsDir, GENERAL_CODEC).absolutePath,
                        speaker = speaker,
                        threads = 4,
                        cacheDir = cacheDir.absolutePath,
                        allowDownload = false,
                        options = """{"load":{"language":"$languageCode"}}"""
                    )
                }
                val minBuffer = AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_FLOAT)
                val bufferBytes = maxOf(minBuffer, SAMPLE_RATE * 4)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                activeTrack = track
                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    track.playbackParams = PlaybackParams().setSpeed(speechRate.coerceIn(0.6f, 1.4f))
                }
                track.play()

                val maxChunk = 120
                for (chunk in splitAtPunctuation(text, maxChunk)) {
                    currentCoroutineContext().ensureActive()
                    if (cancelled.get()) return@withContext QwenVoiceResult(QwenVoiceStatus.CANCELLED)
                    val completed = engine.renderStream(chunk, listener = PieceListener { samples, rate ->
                        if (cancelled.get() || rate != SAMPLE_RATE) return@PieceListener false
                        var offset = 0
                        while (offset < samples.size) {
                            if (cancelled.get()) return@PieceListener false
                            val written = track.write(samples, offset, samples.size - offset, AudioTrack.WRITE_BLOCKING)
                            if (written <= 0) return@PieceListener false
                            offset += written
                        }
                        true
                    })
                    if (!completed) {
                        return@withContext if (cancelled.get()) QwenVoiceResult(QwenVoiceStatus.CANCELLED)
                        else QwenVoiceResult(QwenVoiceStatus.FAILED, "Qwen voice rendering did not complete.")
                    }
                }
                QwenVoiceResult(QwenVoiceStatus.PLAYED)
            } catch (e: GgttsException) {
                val status = if (!hasGeneralModels()) QwenVoiceStatus.MODEL_MISSING else QwenVoiceStatus.FAILED
                QwenVoiceResult(status, e.message ?: "Qwen voice engine error.")
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                QwenVoiceResult(QwenVoiceStatus.FAILED, e.message ?: "Qwen voice playback failed.")
            } finally {
                activeTrack = null
                runCatching { track?.stop() }
                runCatching { track?.release() }
                runCatching { engine?.close() }
            }
        }

    /** Stops current audio immediately; the active render stops at its next bounded audio chunk. */
    fun stop() {
        cancelled.set(true)
        runCatching {
            activeTrack?.pause()
            activeTrack?.flush()
        }
    }

    fun close() = stop()

    private suspend fun downloadVerified(
        url: String,
        target: File,
        expectedBytes: Long,
        expectedSha: String,
        progress: suspend (Long) -> Unit
    ) {
        if (target.isFile && target.length() == expectedBytes) {
            val existingDigest = MessageDigest.getInstance("SHA-256")
            target.inputStream().use { input ->
                val buffer = ByteArray(1024 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    existingDigest.update(buffer, 0, count)
                }
            }
            val existingSha = existingDigest.digest().joinToString("") { "%02x".format(it) }
            if (existingSha == expectedSha) return
        }
        target.parentFile?.mkdirs()
        target.delete()
        val part = File(target.parentFile, target.name + ".part")
        part.delete()
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 120_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "myMandarin-Android/1.0")
        }
        try {
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(1024 * 1024)
                    var copied = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        copied += n
                        progress(copied)
                    }
                    output.fd.sync()
                    if (copied != expectedBytes) throw IllegalStateException("Downloaded ${target.name}: $copied bytes, expected $expectedBytes.")
                }
            }
            val digest = MessageDigest.getInstance("SHA-256")
            part.inputStream().use { input ->
                val buffer = ByteArray(1024 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (actual != expectedSha) throw IllegalStateException("SHA-256 mismatch for ${target.name}; download discarded.")
            if (!part.renameTo(target)) throw IllegalStateException("Could not finalize ${target.name}.")
        } catch (e: Exception) {
            part.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }
}
