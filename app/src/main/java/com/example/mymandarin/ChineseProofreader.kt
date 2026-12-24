package com.example.mymandarin

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.LongBuffer
import java.security.MessageDigest

/**
 * Optional, on-device Chinese spelling correction using the Apache-2.0 MacBERT CSC ONNX export.
 * The model is never bundled in the APK and no text is sent to a server.
 */
class ChineseProofreader(private val context: Context) : AutoCloseable {
    private val modelDir = File(context.filesDir, "models/macbert4csc")
    private val modelFile get() = File(modelDir, "model.onnx")
    private val vocabFile get() = File(modelDir, "vocab.txt")
    private var session: OrtSession? = null
    private var vocab: Map<String, Int>? = null
    private var reverseVocab: List<String>? = null
    private var verifiedCache: String? = null

    fun deleteModel(): Boolean { close(); return !modelDir.exists() || modelDir.deleteRecursively() }

    fun isInstalled(): Boolean =
        modelFile.isFile && modelFile.length() >= MIN_MODEL_BYTES &&
            vocabFile.isFile && vocabFile.length() in 50_000L..300_000L

    suspend fun install(onProgress: (Float) -> Unit = {}) = withContext(Dispatchers.IO) {
        if (isVerifiedInstalled()) { onProgress(1f); return@withContext }
        NetworkCostGuard.requireUnmetered(context)
        if (!modelDir.exists() && !modelDir.mkdirs()) error("Cannot create Chinese proofreading model folder.")
        val base = "https://huggingface.co/$REPO_ID/resolve/$REVISION/onnx"
        download("$base/model.onnx", modelFile, MIN_MODEL_BYTES, verifyRemoteSha256 = true) { onProgress(it * 0.95f) }
        download("$base/vocab.txt", vocabFile, 50_000L, verifyRemoteSha256 = false) { onProgress(0.96f + it * 0.04f) }
        check(isInstalled() && validVocabulary()) { "Chinese proofreading model files are incomplete or the tokenizer is invalid. Retry the download." }
        // The revision is immutable and fetched over HTTPS. Store a local digest manifest for later
        // corruption detection; the next launch rechecks the exact downloaded bytes.
        File(modelDir, "verified.properties").writeText(
            "repo=$REPO_ID\nrevision=$REVISION\nmodel.sha256=${sha256(modelFile)}\nvocab.sha256=${sha256(vocabFile)}\n"
        )
        onProgress(1f)
    }

    fun isVerifiedInstalled(): Boolean {
        if (!validVocabulary()) return false
        if (!isInstalled()) return false
        val cacheKey = listOf(modelFile.length(), modelFile.lastModified(), vocabFile.length(), vocabFile.lastModified()).joinToString(":")
        if (verifiedCache == cacheKey) return true
        val manifest = File(modelDir, "verified.properties")
        if (!manifest.isFile) return false
        val values = manifest.readLines().mapNotNull {
            val p = it.indexOf('=')
            if (p < 1) null else it.substring(0, p) to it.substring(p + 1)
        }.toMap()
        val valid = values["repo"] == REPO_ID && values["revision"] == REVISION &&
            values["model.sha256"] == runCatching { sha256(modelFile) }.getOrNull() &&
            values["vocab.sha256"] == runCatching { sha256(vocabFile) }.getOrNull()
        if (valid) verifiedCache = cacheKey
        return valid
    }

    fun propose(originalText: String, traditional: Boolean = false): List<String> {
        if (originalText.isBlank() || !isVerifiedInstalled()) return emptyList()
        return runCatching {
            val simplified = ChineseScriptConverter.toSimplified(originalText)
            // OpenCC conversion is expected to be one code unit per Han character for this
            // correction path. Refuse ambiguous offset mapping rather than altering the wrong text.
            if (simplified.length != originalText.length) return emptyList()
            val tokens = tokenize(simplified)
            if (tokens.isEmpty() || tokens.size > MAX_TOKENS) return emptyList()
            val ids = LongArray(tokens.size + 2)
            ids[0] = CLS_ID.toLong()
            tokens.forEachIndexed { index, token -> ids[index + 1] = token.id.toLong() }
            ids[ids.lastIndex] = SEP_ID.toLong()
            val model = loadSession()
            val names = model.inputNames
            val inputs = linkedMapOf<String, OnnxTensor>()
            val env = OrtEnvironment.getEnvironment()
            try {
                inputs["input_ids"] = OnnxTensor.createTensor(env, LongBuffer.wrap(ids), longArrayOf(1, ids.size.toLong()))
                if ("attention_mask" in names) {
                    inputs["attention_mask"] = OnnxTensor.createTensor(env, LongBuffer.wrap(LongArray(ids.size) { 1L }), longArrayOf(1, ids.size.toLong()))
                }
                if ("token_type_ids" in names) {
                    inputs["token_type_ids"] = OnnxTensor.createTensor(env, LongBuffer.wrap(LongArray(ids.size)), longArrayOf(1, ids.size.toLong()))
                }
                val outputName = model.outputNames.firstOrNull { it.contains("logits", ignoreCase = true) }
                    ?: model.outputNames.first()
                model.run(inputs).use { result ->
                    val logits = result.get(outputName).get().value as Array<Array<FloatArray>>
                    val bestChanges = mutableListOf<Change>()
                    for (i in tokens.indices) {
                        val token = tokens[i]
                        if (!isHan(token.text)) continue
                        val scores = logits[0][i + 1]
                        var bestId = -1
                        var bestScore = Float.NEGATIVE_INFINITY
                        var secondId = -1
                        var secondScore = Float.NEGATIVE_INFINITY
                        for (id in scores.indices) {
                            val score = scores[id]
                            if (score > bestScore) {
                                secondScore = bestScore; secondId = bestId
                                bestScore = score; bestId = id
                            } else if (score > secondScore) {
                                secondScore = score; secondId = id
                            }
                        }
                        val replacement = tokenForId(bestId)
                        val confidence = softmaxConfidence(bestScore, scores)
                        if (replacement != token.text && isSingleHan(replacement) && confidence >= MIN_CONFIDENCE) {
                            bestChanges += Change(token.start, token.end, replacement, confidence)
                        }
                    }
                    if (bestChanges.isEmpty()) return emptyList()
                    val candidates = linkedSetOf<String>()
                    candidates += applyChanges(simplified, bestChanges)
                    bestChanges.sortedByDescending { it.confidence }.forEach { change ->
                        if (candidates.size < 3) candidates += applyChanges(simplified, listOf(change))
                    }
                    return candidates.map { candidate -> if (traditional) ChineseScriptConverter.toTraditional(candidate) else candidate }
                        .filter { it.isNotBlank() && it != originalText }.take(3)
                }
            } finally {
                inputs.values.forEach { runCatching { it.close() } }
            }
        }.getOrDefault(emptyList())
    }

    private fun validVocabulary(): Boolean {
        val lines = runCatching { vocabFile.readLines(Charsets.UTF_8) }.getOrNull() ?: return false
        return lines.size > 10_000 && lines.getOrNull(0) == "[PAD]" &&
            lines.getOrNull(100) == "[UNK]" && lines.getOrNull(101) == "[CLS]" && lines.getOrNull(102) == "[SEP]"
    }

    private fun loadSession(): OrtSession {
        session?.let { return it }
        val env = OrtEnvironment.getEnvironment()
        val options = OrtSession.SessionOptions().apply { setIntraOpNumThreads(2) }
        return env.createSession(modelFile.absolutePath, options).also { session = it }
    }

    private fun tokenize(text: String): List<Token> {
        val idsByToken = vocab ?: vocabFile.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapIndexed { index, token -> token to index }.toMap()
        }.also { vocab = it; reverseVocab = it.entries.sortedBy { entry -> entry.value }.map { entry -> entry.key } }
        val unk = idsByToken["[UNK]"] ?: 100
        val out = ArrayList<Token>()
        var index = 0
        while (index < text.length) {
            val cp = text.codePointAt(index)
            val count = Character.charCount(cp)
            val piece = text.substring(index, index + count)
            val token = if (piece.isBlank()) null else piece
            if (token != null) out += Token(idsByToken[token] ?: unk, token, index, index + count)
            index += count
        }
        return out
    }

    private fun tokenForId(id: Int): String = reverseVocab?.getOrNull(id) ?: run {
        vocabFile.readLines(Charsets.UTF_8).also { reverseVocab = it }.getOrNull(id) ?: "[UNK]"
    }

    private fun softmaxConfidence(best: Float, scores: FloatArray): Float {
        val max = scores.maxOrNull() ?: return 0f
        var sum = 0.0
        for (score in scores) sum += kotlin.math.exp((score - max).toDouble())
        return (kotlin.math.exp((best - max).toDouble()) / sum).toFloat()
    }

    private fun applyChanges(text: String, changes: List<Change>): String {
        val result = StringBuilder(text)
        changes.sortedByDescending { it.start }.forEach { result.replace(it.start, it.end, it.replacement) }
        return result.toString()
    }

    private fun isHan(value: String): Boolean =
        value.codePointCount(0, value.length) == 1 && Character.UnicodeScript.of(value.codePointAt(0)) == Character.UnicodeScript.HAN
    private fun isSingleHan(value: String): Boolean = isHan(value)
    private fun isTraditionalHint(c: Char): Boolean = c.code in 0x4E00..0x9FFF && c in "體國門學車書電話語這為會來時點東風萬與發後裡開關長見實對無應讓從進過還說嗎聽買賣"

    override fun close() {
        runCatching { session?.close() }
        session = null
        vocab = null
        reverseVocab = null
    }

    private data class Token(val id: Int, val text: String, val start: Int, val end: Int)
    private data class Change(val start: Int, val end: Int, val replacement: String, val confidence: Float)

    companion object {
        const val REPO_ID = "shibing624/macbert4csc-base-chinese"
        const val REVISION = "fb92948ae90997cc6aa9d5ab958b14e633809d12"
        const val MODEL_DISPLAY_NAME = "MacBERT Chinese spelling correction"
        const val LICENSE = "Apache-2.0"
        private const val MIN_MODEL_BYTES = 450_000_000L
        private const val MAX_TOKENS = 510
        private const val CLS_ID = 101
        private const val SEP_ID = 102
        private const val MIN_CONFIDENCE = 0.65f

        private fun sha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().buffered().use { input ->
                val buffer = ByteArray(128 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        private suspend fun download(url: String, target: File, minimumBytes: Long, verifyRemoteSha256: Boolean, progress: (Float) -> Unit) {
            target.delete()
            val part = File(target.parentFile, target.name + ".part")
            part.delete()
            var connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 180_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "myMandarin-Android")
            }
            try {
                connection.connect()
                var responseCode = connection.responseCode
                val expectedSha = connection.getHeaderField("X-Linked-Etag")?.trim()?.trim('"')
                if (responseCode in 300..399) {
                    val redirect = connection.getHeaderField("Location")
                        ?: error("The model host returned a redirect without a download location.")
                    connection.disconnect()
                    connection = (URL(redirect).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 30_000
                        readTimeout = 180_000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "myMandarin-Android")
                    }
                    connection.connect()
                    responseCode = connection.responseCode
                }
                val length = connection.contentLengthLong
                if (responseCode !in 200..299) error("Model download failed (HTTP $responseCode).")
                if (verifyRemoteSha256 && (expectedSha.isNullOrBlank() || !expectedSha.matches(Regex("[a-fA-F0-9]{64}")))) {
                    error("The model host did not provide a valid SHA-256 digest. The model was not installed.")
                }
                connection.inputStream.use { input ->
                    part.outputStream().buffered().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var copied = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            copied += count
                            progress(if (length > 0) (copied.toFloat() / length).coerceIn(0f, 1f) else 0f)
                        }
                    }
                }
                check(part.length() >= minimumBytes && (length <= 0 || part.length() == length)) {
                    "Downloaded model file has an unexpected size. The incomplete file was discarded."
                }
                if (verifyRemoteSha256) check(sha256(part).equals(expectedSha, ignoreCase = true)) {
                    "MacBERT model SHA-256 verification failed. The downloaded file was discarded."
                }
                target.delete()
                check(part.renameTo(target)) { "Could not install downloaded model file." }
            } finally {
                connection.disconnect()
                if (part.exists()) part.delete()
            }
        }
    }
}
