package com.example.mymandarin.nllb

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * Shared, user-visible model archive in Downloads/myMandarin/models.
 *
 * The app asks the user to select this folder once per installed package using
 * ACTION_OPEN_DOCUMENT_TREE. Each APK version can then reuse the same verified
 * model files while ONNX Runtime uses a private, memory-mappable working copy.
 */
class SharedNllbModelStore(private val context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun setTreeUri(uri: Uri) {
        preferences.edit().putString(KEY_TREE_URI, uri.toString()).apply()
    }

    fun treeUri(): Uri? = preferences.getString(KEY_TREE_URI, null)?.let(Uri::parse)

    fun isConfigured(): Boolean = treeUri() != null

    private fun root(): DocumentFile? = runCatching {
        val uri = treeUri() ?: return null
        DocumentFile.fromTreeUri(context, uri)
    }.getOrNull()

    /**
     * A shared pack is reusable only when every file matches its pinned size and SHA-256.
     * SAF providers can return a file with the expected length but corrupted/truncated content.
     */
    fun containsCompleteModel(files: List<ModelFileSpec>): Boolean {
        val root = root() ?: return false
        val metadata = root.findFile(METADATA_FILE)
        if (metadata?.isFile != true) return false
        return files.all { spec ->
            val file = root.findFile(spec.name) ?: return@all false
            file.isFile && file.length() == spec.sizeBytes && runCatching {
                val digest = MessageDigest.getInstance("SHA-256")
                context.contentResolver.openInputStream(file.uri)?.buffered()?.use { input ->
                    val buffer = ByteArray(128 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                } ?: return@runCatching false
                digest.digest().joinToString("") { "%02x".format(it) }
                    .equals(spec.sha256, ignoreCase = true)
            }.getOrDefault(false)
        }
    }

    fun readNllbMetadata(): String? = readMetadata(root()?.findFile(METADATA_FILE))

    fun readExternalMetadata(folderName: String, metadataName: String): String? {
        val folder = root()?.findFile(folderName) ?: return null
        return readMetadata(folder.findFile(metadataName))
    }

    private fun readMetadata(file: DocumentFile?): String? = runCatching {
        if (file == null || !file.isFile) return null
        context.contentResolver.openInputStream(file.uri)?.bufferedReader()?.use { it.readText() }
    }.getOrNull()

    @Throws(IOException::class)
    fun restoreInto(destination: File, files: List<ModelFileSpec>, revision: String) {
        val root = root() ?: throw IOException("Choose Downloads/myMandarin/models first.")
        if (!containsCompleteModel(files)) throw IOException("No complete shared NLLB model was found in the selected folder.")
        if (!destination.exists() && !destination.mkdirs()) throw IOException("Cannot create the local model cache.")
        for (spec in files) {
            val source = root.findFile(spec.name) ?: throw IOException("Shared model file missing: ${spec.name}")
            val target = File(destination, spec.name)
            context.contentResolver.openInputStream(source.uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output, DEFAULT_BUFFER_SIZE) }
            } ?: throw IOException("Cannot read shared model file: ${spec.name}")
            if (target.length() != spec.sizeBytes || sha256(target) != spec.sha256) {
                target.delete()
                // Invalidate the shared completion marker so the UI permits a clean re-download.
                source.delete()
                root.findFile(METADATA_FILE)?.delete()
                throw IOException("Shared model verification failed for ${spec.name}; the damaged shared copy was invalidated. Download it again.")
            }
        }
        File(destination, ".verified_${revision.take(12)}").writeText("shared-copy\n")
    }

    @Throws(IOException::class)
    fun publishFrom(source: File, files: List<ModelFileSpec>, revision: String, appVersion: String) {
        val root = root() ?: throw IOException("Choose Downloads/myMandarin/models before downloading the offline model.")
        if (!root.canWrite()) throw IOException("The selected shared model folder is not writable.")
        // Remove the completion marker first; a partial replacement must never look complete.
        root.findFile(METADATA_FILE)?.delete()
        for (spec in files) {
            val sourceFile = File(source, spec.name)
            if (!sourceFile.isFile || sourceFile.length() != spec.sizeBytes || sha256(sourceFile) != spec.sha256) {
                throw IOException("Local model verification failed for ${spec.name}; shared copy was not published.")
            }
            val existing = root.findFile(spec.name)
            existing?.delete()
            val target = root.createFile("application/octet-stream", spec.name)
                ?: throw IOException("Cannot create ${spec.name} in the shared model folder.")
            context.contentResolver.openOutputStream(target.uri, "w")?.use { output ->
                sourceFile.inputStream().use { input -> input.copyTo(output, DEFAULT_BUFFER_SIZE) }
            } ?: throw IOException("Cannot write ${spec.name} to the shared model folder.")
            if (target.length() != spec.sizeBytes) {
                target.delete()
                throw IOException("Shared copy size check failed for ${spec.name}.")
            }
        }
        root.findFile(METADATA_FILE)?.delete()
        val metadata = root.createFile("text/plain", METADATA_FILE)
            ?: throw IOException("Cannot create shared model metadata.")
        val body = buildString {
            appendLine("model_id=${NllbModelCatalog.REPO_ID}")
            appendLine("revision=$revision")
            appendLine("model_name=${NllbModelCatalog.MODEL_DISPLAY_NAME}")
            appendLine("created_at_epoch_ms=${System.currentTimeMillis()}")
            appendLine("created_by_app_version=$appVersion")
            appendLine("license=${NllbModelCatalog.LICENSE_NAME}")
            files.forEach { appendLine("sha256.${it.name}=${it.sha256}") }
        }
        context.contentResolver.openOutputStream(metadata.uri, "w")?.bufferedWriter()?.use { it.write(body) }
            ?: throw IOException("Cannot write shared model metadata.")
    }

    fun deleteSharedModel(files: List<ModelFileSpec>) {
        val root = root() ?: return
        files.forEach { root.findFile(it.name)?.delete() }
        root.findFile(METADATA_FILE)?.delete()
    }

    /** Shared Qwen voice pack uses its own subfolder so it cannot collide with NLLB files. */
    fun hasExternalModel(folderName: String, files: List<ModelFileSpec>, metadataName: String): Boolean {
        val folder = root()?.findFile(folderName) ?: return false
        return folder.isDirectory && folder.findFile(metadataName)?.isFile == true &&
            files.all { spec ->
                val file = folder.findFile(spec.name) ?: return@all false
                file.isFile && file.length() == spec.sizeBytes && runCatching {
                    val digest = MessageDigest.getInstance("SHA-256")
                    context.contentResolver.openInputStream(file.uri)?.buffered()?.use { input ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            digest.update(buffer, 0, count)
                        }
                    } ?: return@runCatching false
                    digest.digest().joinToString("") { "%02x".format(it) }
                        .equals(spec.sha256, ignoreCase = true)
                }.getOrDefault(false)
            }
    }

    @Throws(IOException::class)
    fun restoreExternalInto(
        folderName: String,
        destination: File,
        files: List<ModelFileSpec>,
        metadataName: String
    ) {
        val sourceFolder = root()?.findFile(folderName)
            ?: throw IOException("The shared $folderName model pack was not found.")
        if (!hasExternalModel(folderName, files, metadataName)) {
            throw IOException("The shared $folderName model pack is incomplete.")
        }
        if (!destination.exists() && !destination.mkdirs()) throw IOException("Cannot create the local model folder.")
        for (spec in files) {
            val source = sourceFolder.findFile(spec.name) ?: throw IOException("Missing shared file: ${spec.name}")
            val target = File(destination, spec.name)
            context.contentResolver.openInputStream(source.uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IOException("Cannot read shared file: ${spec.name}")
            if (target.length() != spec.sizeBytes || sha256(target) != spec.sha256) {
                target.delete()
                // Invalidate the shared completion marker so the UI permits a clean re-download.
                source.delete()
                sourceFolder.findFile(metadataName)?.delete()
                throw IOException("SHA-256 verification failed for ${spec.name}; the damaged shared copy was invalidated. Download it again.")
            }
        }
    }

    @Throws(IOException::class)
    fun publishExternalFrom(
        folderName: String,
        source: File,
        files: List<ModelFileSpec>,
        metadataName: String,
        modelId: String,
        modelName: String,
        revision: String,
        license: String,
        appVersion: String
    ) {
        val parent = root() ?: throw IOException("Choose Downloads/myMandarin/models first.")
        val folder = parent.findFile(folderName) ?: parent.createDirectory(folderName)
            ?: throw IOException("Cannot create shared folder $folderName.")
        if (!folder.isDirectory || !folder.canWrite()) throw IOException("Shared folder $folderName is not writable.")
        folder.findFile(metadataName)?.delete()
        for (spec in files) {
            val local = File(source, spec.name)
            if (!local.isFile || local.length() != spec.sizeBytes || sha256(local) != spec.sha256) {
                throw IOException("Local verification failed for ${spec.name}.")
            }
            folder.findFile(spec.name)?.delete()
            val target = folder.createFile("application/octet-stream", spec.name)
                ?: throw IOException("Cannot create shared file ${spec.name}.")
            context.contentResolver.openOutputStream(target.uri, "w")?.use { output ->
                local.inputStream().use { input -> input.copyTo(output) }
            } ?: throw IOException("Cannot write shared file ${spec.name}.")
            if (target.length() != spec.sizeBytes) throw IOException("Shared copy size check failed for ${spec.name}.")
        }
        val metadata = folder.createFile("text/plain", metadataName)
            ?: throw IOException("Cannot create model metadata.")
        val body = buildString {
            appendLine("model_id=$modelId")
            appendLine("model_name=$modelName")
            appendLine("revision=$revision")
            appendLine("license=$license")
            appendLine("created_at_epoch_ms=${System.currentTimeMillis()}")
            appendLine("created_by_app_version=$appVersion")
            files.forEach { appendLine("sha256.${it.name}=${it.sha256}") }
        }
        context.contentResolver.openOutputStream(metadata.uri, "w")?.bufferedWriter()?.use { it.write(body) }
            ?: throw IOException("Cannot write model metadata.")
    }

    fun deleteExternalModel(folderName: String) {
        root()?.findFile(folderName)?.delete()
    }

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

    companion object {
        private const val PREFERENCES = "shared_model_storage"
        private const val KEY_TREE_URI = "downloads_models_tree_uri"
        private const val METADATA_FILE = "nllb-model.properties"
    }
}
