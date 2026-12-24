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
    // Expensive full-file SHA checks are done once per process before first inference.
    private val localModelsVerified = AtomicBoolean(false)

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
            isVerifiedModelFile(File(modelsDir, name), expected.first, expected.second)
        }
        if (localValid) {
            localModelsVerified.set(true)
            return@withContext true
        }
        // Remove damaged local copies so the verified shared archive can restore cleanly.
        localFiles.forEach { (name, expected) ->
            val file = File(modelsDir, name)
            if (file.exists() && !isVerifiedModelFile(file, expected.first, expected.second)) {
                file.delete()
            }
        }
        if (!sharedStore.hasExternalModel(sharedFolderName, sharedFiles, sharedMetadataName)) return@withContext false
        sharedStore.restoreExternalInto(sharedFolderName, modelsDir, sharedFiles, sharedMetadataName)
        val restoredValid = localFiles.all { (name, expected) ->
            isVerifiedModelFile(File(modelsDir, name), expected.first, expected.second)
        }
        localModelsVerified.set(restoredValid)
        restoredValid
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

    fun hasLocalWorkingCopy(): Boolean = hasLocalGeneralModels()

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

    /** Deletes only this installed APK's private Qwen working copy. Shared master remains reusable. */
    fun deleteLocalModels(): Boolean {
        localModelsVerified.set(false)
        return !modelsDir.exists() || modelsDir.deleteRecursively()
    }

    /** Removes only the shared Qwen master; local APK copies are left untouched. */
    fun deleteSharedModels() = sharedStore.deleteExternalModel(sharedFolderName)

    /** Downloads the Apache-2.0 multilingual Qwen model from a pinned HF revision, verifying both SHA-256 hashes. */
    suspend fun installGeneralModels(progress: suspend (Long, Long) -> Unit): String? = withContext(Dispatchers.IO) {
        val total = TALKER_BYTES + CODEC_BYTES
        try {
            if (!sharedStore.isConfigured()) {
                return@withContext "Choose the shared Downloads/myMandarin/models folder before downloading Qwen. This lets your other APK versions reuse the same voice pack."
            }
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
            localModelsVerified.set(true)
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
            // Never infer from file sizes alone: verify both GGUF hashes before the first
            // model load in this process, restoring a clean local copy from shared storage if needed.
            if (!localModelsVerified.get()) {
                val verified = runCatching { prepareSharedModels() }.getOrDefault(false)
                if (!verified) {
                    return@withContext QwenVoiceResult(
                        QwenVoiceStatus.MODEL_MISSING,
                        "The Qwen voice files are missing or failed SHA-256 verification. Open Offline models and restore or download the pack again."
                    )
                }
            }
            if (!hasLocalGeneralModels()) {
                localModelsVerified.set(false)
                return@withContext QwenVoiceResult(QwenVoiceStatus.MODEL_MISSING, "The verified Qwen voice files are no longer available. Open Offline models and retry.")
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

    /**
     * Resumable, pinned download. A network interruption leaves the verified-length
     * prefix in .part so the next attempt can continue with an HTTP Range request.
     * A full-size file is still SHA-256 checked before it is promoted to the model.
     */
    private suspend fun downloadVerified(
        url: String,
        target: File,
        expectedBytes: Long,
        expectedSha: String,
        progress: suspend (Long) -> Unit
    ) {
        if (isVerifiedModelFile(target, expectedBytes, expectedSha)) return

        target.parentFile?.mkdirs()
        val part = File(target.parentFile, target.name + ".part")
        if (part.exists() && part.length() > expectedBytes) part.delete()

        if (part.isFile && part.length() == expectedBytes) {
            if (sha256File(part) == expectedSha) {
                target.delete()
                if (!part.renameTo(target)) throw IllegalStateException("Could not finalize ${target.name}.")
                return
            }
            part.delete()
        }

        var resumeFrom = if (part.isFile) part.length() else 0L
        var connection = openRedirectedConnection(url, resumeFrom)
        try {
            var response = connection.responseCode
            if (response == 416 && resumeFrom > 0L) {
                connection.disconnect()
                part.delete()
                connection = openRedirectedConnection(url, 0L)
                resumeFrom = 0L
                response = connection.responseCode
            }
            val append = when (response) {
                HttpURLConnection.HTTP_PARTIAL -> true
                HttpURLConnection.HTTP_OK -> {
                    // The server ignored Range: restart this file rather than append a duplicate.
                    resumeFrom = 0L
                    false
                }
                else -> throw IllegalStateException("Download failed for ${target.name} (HTTP $response).")
            }

            connection.inputStream.use { input ->
                java.io.FileOutputStream(part, append).use { sink ->
                    val buffer = ByteArray(1024 * 1024)
                    var copied = resumeFrom
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        sink.write(buffer, 0, count)
                        copied += count
                        if (copied > expectedBytes) {
                            part.delete()
                            throw IllegalStateException("Downloaded ${target.name} exceeds its expected size.")
                        }
                        progress(copied)
                    }
                    sink.flush()
                    sink.fd.sync()
                }
            }

            if (part.length() != expectedBytes) {
                // Keep the partial file. A later attempt can resume from this exact byte offset.
                throw IllegalStateException("Download interrupted for ${target.name}: ${part.length()} / $expectedBytes bytes. Retry to resume.")
            }

            val actual = sha256File(part)
            if (actual != expectedSha) {
                part.delete()
                throw IllegalStateException("SHA-256 mismatch for ${target.name}; the incomplete/corrupt download was discarded.")
            }
            target.delete()
            if (!part.renameTo(target)) throw IllegalStateException("Could not finalize ${target.name}.")
        } catch (e: Exception) {
            // Preserve a bounded partial download for retry, but never keep an oversized file.
            if (part.exists() && part.length() > expectedBytes) part.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }

    /** Follow Hugging Face/CDN redirects manually so the Range header survives each hop. */
    private fun openRedirectedConnection(startUrl: String, rangeStart: Long): HttpURLConnection {
        var currentUrl = startUrl
        repeat(10) {
            val connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 30_000
                readTimeout = 120_000
                setRequestProperty("User-Agent", "myMandarin-Android/1.0")
                if (rangeStart > 0L) setRequestProperty("Range", "bytes=$rangeStart-")
            }
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 || code == 308
            ) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect without Location header from $currentUrl.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return connection
            }
        }
        throw IllegalStateException("Too many redirects while downloading $startUrl.")
    }
}
