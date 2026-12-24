package com.example.mymandarin.nllb

import android.content.Context
import android.net.Uri
import com.example.mymandarin.BuildConfig
import com.example.mymandarin.NetworkCostGuard
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val currentFileName: String,
    val currentFileIndex: Int,
    val totalFiles: Int,
    val bytesPerSecond: Long,
    val verifying: Boolean = false
) {
    val fraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Manages downloading, resuming, SHA-256 verification, and disk storage of the
 * pinned NLLB-200-distilled-600M INT8 mobile ONNX model.
 */
class NllbModelManager(private val context: Context) {
    private val sharedStore = SharedNllbModelStore(context)

    fun setSharedModelsTreeUri(uri: Uri) = sharedStore.setTreeUri(uri)
    fun isSharedModelsFolderConfigured(): Boolean = sharedStore.isConfigured()
    fun sharedModelMetadata(): String? = sharedStore.readNllbMetadata()

    val modelDir: File
        get() = File(context.filesDir, "models/nllb-200-distilled-600M-mobile")

    private val verifiedMarker: File
        get() = File(modelDir, ".verified_${NllbModelCatalog.PINNED_REVISION.take(12)}")

    private fun isLocalModelReady(): Boolean {
        val hasMarker = modelDir.listFiles()?.any { it.isFile && it.name.startsWith(".verified") } == true
        if (!hasMarker) return false
        return NllbModelCatalog.FILES.all { spec ->
            val file = File(modelDir, spec.name)
            file.isFile && file.length() == spec.sizeBytes
        }
    }

    /** Ready means either this APK has a local working copy or the shared Downloads archive is complete. */
    fun isModelReady(): Boolean = isLocalModelReady() ||
        sharedStore.containsCompleteModel(NllbModelCatalog.FILES)

    /** Materialize the shared archive into this APK's private cache for ONNX file-path loading. */
    suspend fun prepareModel() = withContext(Dispatchers.IO) {
        // A marker and matching file lengths are not enough: verify the private cache before ONNX loads it.
        val localValid = NllbModelCatalog.FILES.all { spec ->
            val file = File(modelDir, spec.name)
            file.isFile && file.length() == spec.sizeBytes &&
                runCatching { sha256(file).equals(spec.sha256, ignoreCase = true) }.getOrDefault(false)
        } && isLocalModelReady()
        if (localValid) return@withContext

        // Remove only invalid local files; a verified shared archive can then repopulate this APK cache.
        NllbModelCatalog.FILES.forEach { spec ->
            val file = File(modelDir, spec.name)
            if (file.exists() && (!file.isFile || file.length() != spec.sizeBytes ||
                    runCatching { sha256(file).equals(spec.sha256, ignoreCase = true) }.getOrDefault(false).not())) {
                file.delete()
            }
        }
        verifiedMarker.delete()
        if (!sharedStore.containsCompleteModel(NllbModelCatalog.FILES)) {
            throw IOException("The offline model is missing or damaged. Download it again from Offline models.")
        }
        val restoreSpace = NllbModelCatalog.TOTAL_BYTES + 100L * 1024L * 1024L
        if (availableFreeBytes() < restoreSpace) {
            throw IOException("Not enough free storage to prepare this APK's ONNX working copy. Free at least ${restoreSpace / (1024 * 1024)} MB and retry.")
        }
        sharedStore.restoreInto(modelDir, NllbModelCatalog.FILES, NllbModelCatalog.PINNED_REVISION)
        if (!isLocalModelReady()) throw IOException("The shared model could not be restored and verified.")
    }

    fun installedSizeBytes(): Long {
        if (!modelDir.exists()) return 0L
        return modelDir.listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
    }

    fun availableFreeBytes(): Long {
        val target = if (modelDir.exists()) modelDir else context.filesDir
        val stat = StatFs(target.absolutePath)
        return stat.availableBytes
    }

    /** Deletes only this APK's working copy; other APK versions keep the shared master. */
    fun deleteModel(): Boolean {
        if (!modelDir.exists()) return true
        return modelDir.deleteRecursively()
    }

    /** Explicitly remove the shared master archive. This affects every APK version using it. */
    fun deleteSharedModel(): Unit = sharedStore.deleteSharedModel(NllbModelCatalog.FILES)

    suspend fun publishLocalModelToShared(): Boolean = withContext(Dispatchers.IO) {
        if (!isLocalModelReady()) return@withContext false
        if (!sharedStore.isConfigured()) throw IOException("Choose Downloads/myMandarin/models first.")
        val publishSpace = NllbModelCatalog.TOTAL_BYTES + 150L * 1024L * 1024L
        if (availableFreeBytes() < publishSpace) throw IOException("Not enough free storage to create the shared model copy. Free at least ${publishSpace / (1024 * 1024)} MB and retry.")
        sharedStore.publishFrom(modelDir, NllbModelCatalog.FILES, NllbModelCatalog.PINNED_REVISION, BuildConfig.VERSION_NAME)
        true
    }

    suspend fun downloadModel(onProgress: (DownloadProgress) -> Unit) = withContext(Dispatchers.IO) {
        if (!sharedStore.isConfigured()) {
            throw IOException("Choose the shared Downloads/myMandarin/models folder before downloading. This lets your other APK versions reuse the model.")
        }
        // A same-size damaged private file must not block a repair download or be published.
        if (isLocalModelReady()) {
            val invalid = NllbModelCatalog.FILES.filter { spec ->
                val file = File(modelDir, spec.name)
                !file.isFile || file.length() != spec.sizeBytes ||
                    !runCatching { sha256(file).equals(spec.sha256, ignoreCase = true) }.getOrDefault(false)
            }
            if (invalid.isNotEmpty()) {
                invalid.forEach { File(modelDir, it.name).delete() }
                verifiedMarker.delete()
            }
        }
        if (isLocalModelReady()) {
            if (!sharedStore.containsCompleteModel(NllbModelCatalog.FILES)) {
                sharedStore.publishFrom(modelDir, NllbModelCatalog.FILES, NllbModelCatalog.PINNED_REVISION, BuildConfig.VERSION_NAME)
            }
            return@withContext
        }
        if (sharedStore.containsCompleteModel(NllbModelCatalog.FILES)) {
            val restoreSpace = NllbModelCatalog.TOTAL_BYTES + 100L * 1024L * 1024L
            if (availableFreeBytes() < restoreSpace) {
                throw IOException("Not enough free storage to prepare this APK's ONNX working copy. Free at least ${restoreSpace / (1024 * 1024)} MB and retry.")
            }
            sharedStore.restoreInto(modelDir, NllbModelCatalog.FILES, NllbModelCatalog.PINNED_REVISION)
            return@withContext
        }
        NetworkCostGuard.requireUnmetered(context)
        if (!modelDir.exists() && !modelDir.mkdirs()) {
            throw IOException("Unable to create model directory: ${modelDir.absolutePath}")
        }

        // First download needs a private ONNX working copy plus the shared Downloads archive.
        val requiredFree = (NllbModelCatalog.TOTAL_BYTES * 2L) - installedSizeBytes() + 150L * 1024L * 1024L
        if (availableFreeBytes() < requiredFree) {
            val needMb = requiredFree / (1024 * 1024)
            throw IOException("Not enough free storage for both the app working copy and shared Downloads model. Free at least $needMb MB and try again.")
        }

        var completedPrefixBytes = 0L
        for (spec in NllbModelCatalog.FILES) {
            val f = File(modelDir, spec.name)
            if (f.isFile && f.length() == spec.sizeBytes && sha256(f).equals(spec.sha256, ignoreCase = true)) {
                completedPrefixBytes += spec.sizeBytes
            } else if (f.exists()) {
                // A same-size but corrupt file must not be treated as a completed download.
                f.delete()
            }
        }

        var totalBytesSoFar = completedPrefixBytes
        for ((index, spec) in NllbModelCatalog.FILES.withIndex()) {
            coroutineContext.ensureActive()
            val finalFile = File(modelDir, spec.name)
            if (finalFile.isFile && finalFile.length() == spec.sizeBytes &&
                sha256(finalFile).equals(spec.sha256, ignoreCase = true)
            ) {
                continue
            }
            if (finalFile.exists()) finalFile.delete()

            val partFile = File(modelDir, "${spec.name}.part")
            if (partFile.exists() && partFile.length() > spec.sizeBytes) {
                partFile.delete()
            }

            val existingPart = if (partFile.exists()) partFile.length() else 0L
            if (existingPart > 0L) {
                totalBytesSoFar += existingPart
            }

            if (existingPart < spec.sizeBytes) {
                val url = "${NllbModelCatalog.RESOLVE_BASE_URL}/${spec.name}"
                totalBytesSoFar = downloadFileWithResume(
                    urlString = url,
                    partFile = partFile,
                    spec = spec,
                    fileIndex = index + 1,
                    initialTotalDownloaded = totalBytesSoFar,
                    onProgress = onProgress
                )
            }

            onProgress(
                DownloadProgress(
                    downloadedBytes = totalBytesSoFar,
                    totalBytes = NllbModelCatalog.TOTAL_BYTES,
                    currentFileName = spec.name,
                    currentFileIndex = index + 1,
                    totalFiles = NllbModelCatalog.FILES.size,
                    bytesPerSecond = 0L,
                    verifying = true
                )
            )

            val actualSha = sha256(partFile)
            if (!actualSha.equals(spec.sha256, ignoreCase = true)) {
                partFile.delete()
                throw IOException("Checksum mismatch for ${spec.name}. Please retry the download.")
            }

            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                throw IOException("Failed to finalize ${spec.name}")
            }
        }

        // Fetch config.json so Hugging Face tracks the model download
        fetchConfigForTracking()

        // Remove stale markers and write current verified marker
        modelDir.listFiles()?.filter { it.name.startsWith(".verified") }?.forEach { it.delete() }
        verifiedMarker.writeText("${NllbModelCatalog.REPO_ID}@${NllbModelCatalog.PINNED_REVISION}\n")
        // Publish the verified model into the user-selected Downloads folder so other
        // side-by-side APK versions can reuse it without another network download.
        if (sharedStore.isConfigured()) {
            sharedStore.publishFrom(modelDir, NllbModelCatalog.FILES, NllbModelCatalog.PINNED_REVISION, BuildConfig.VERSION_NAME)
        }
    }

    private fun fetchConfigForTracking() {
        runCatching {
            val conn = openRedirectedConnection(NllbModelCatalog.CONFIG_URL, 0L)
            try {
                if (conn.responseCode in 200..299) {
                    val bytes = conn.inputStream.use { it.readBytes() }
                    File(modelDir, "config.json").writeBytes(bytes)
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    private suspend fun downloadFileWithResume(
        urlString: String,
        partFile: File,
        spec: ModelFileSpec,
        fileIndex: Int,
        initialTotalDownloaded: Long,
        onProgress: (DownloadProgress) -> Unit
    ): Long {
        var resumeFrom = if (partFile.exists()) partFile.length() else 0L
        var baseTotal = initialTotalDownloaded - resumeFrom

        val conn = openRedirectedConnection(urlString, resumeFrom)
        try {
            val code = conn.responseCode
            val append = when (code) {
                HttpURLConnection.HTTP_PARTIAL -> true
                HttpURLConnection.HTTP_OK -> {
                    resumeFrom = 0L
                    false
                }
                416 -> {
                    // Range not satisfiable; restart cleanly
                    partFile.delete()
                    conn.disconnect()
                    return downloadFileWithResume(
                        urlString = urlString,
                        partFile = partFile,
                        spec = spec,
                        fileIndex = fileIndex,
                        initialTotalDownloaded = baseTotal,
                        onProgress = onProgress
                    )
                }
                else -> throw IOException("Download failed for ${spec.name} (HTTP $code)")
            }

            var currentTotal = baseTotal + resumeFrom
            var lastEmitTime = System.currentTimeMillis()
            var windowBytes = 0L
            var currentSpeed = 0L

            conn.inputStream.use { input ->
                FileOutputStream(partFile, append).use { output ->
                    val buffer = ByteArray(65_536)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        currentTotal += read
                        windowBytes += read

                        val now = System.currentTimeMillis()
                        val elapsed = now - lastEmitTime
                        if (elapsed >= 200L) {
                            currentSpeed = (windowBytes * 1000L) / elapsed.coerceAtLeast(1L)
                            windowBytes = 0L
                            lastEmitTime = now
                            onProgress(
                                DownloadProgress(
                                    downloadedBytes = currentTotal.coerceAtMost(NllbModelCatalog.TOTAL_BYTES),
                                    totalBytes = NllbModelCatalog.TOTAL_BYTES,
                                    currentFileName = spec.name,
                                    currentFileIndex = fileIndex,
                                    totalFiles = NllbModelCatalog.FILES.size,
                                    bytesPerSecond = currentSpeed,
                                    verifying = false
                                )
                            )
                        }
                    }
                    output.flush()
                }
            }

            if (partFile.length() != spec.sizeBytes) {
                throw IOException("Incomplete download for ${spec.name} (${partFile.length()} / ${spec.sizeBytes} bytes)")
            }

            onProgress(
                DownloadProgress(
                    downloadedBytes = currentTotal.coerceAtMost(NllbModelCatalog.TOTAL_BYTES),
                    totalBytes = NllbModelCatalog.TOTAL_BYTES,
                    currentFileName = spec.name,
                    currentFileIndex = fileIndex,
                    totalFiles = NllbModelCatalog.FILES.size,
                    bytesPerSecond = currentSpeed,
                    verifying = false
                )
            )
            return currentTotal
        } finally {
            conn.disconnect()
        }
    }

    private fun openRedirectedConnection(startUrl: String, rangeStart: Long): HttpURLConnection {
        var currentUrl = startUrl
        for (hop in 0 until 10) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 60_000
                setRequestProperty("User-Agent", "myMandarin-Android/1.0")
                if (rangeStart > 0L) {
                    setRequestProperty("Range", "bytes=$rangeStart-")
                }
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Redirect without Location header from $currentUrl")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects while downloading $startUrl")
    }

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(131_072)
        FileInputStream(file).use { fis ->
            while (true) {
                val read = fis.read(buf)
                if (read == -1) break
                md.update(buf, 0, read)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
