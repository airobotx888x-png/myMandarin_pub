package com.example.mymandarin.nllb

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import com.example.mymandarin.Lang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object NllbLanguageCodes {
    fun forLanguage(language: Lang): String = when (language) {
        Lang.DE -> "deu_Latn"
        Lang.EN -> "eng_Latn"
        Lang.ZH -> "zho_Hans"
        Lang.ZH_HANT -> "zho_Hant"
        Lang.YUE -> throw IllegalArgumentException("This legacy language entry is not supported.")
    }
}

/**
 * App-facing NLLB coordinator. It loads one verified model into ONNX Runtime
 * and serializes CPU inference; it never sends text to a server.
 */
class NllbTranslationService(context: Context) {
    private val app = context.applicationContext
    private val modelManager = NllbModelManager(app)
    private val lock = Any()
    @Volatile private var engine: NllbTranslatorEngine? = null
    @Volatile private var cachedTokenizer: NllbTokenizer? = null

    fun isModelReady(): Boolean = modelManager.isModelReady()
    fun setSharedModelsTreeUri(uri: Uri) = modelManager.setSharedModelsTreeUri(uri)
    fun isSharedModelsFolderConfigured(): Boolean = modelManager.isSharedModelsFolderConfigured()
    fun sharedModelMetadata(): String? = modelManager.sharedModelMetadata()
    suspend fun publishLocalModelToShared(): Boolean = modelManager.publishLocalModelToShared()
    fun deleteSharedModel(): Unit = modelManager.deleteSharedModel()
    fun modelSizeBytes(): Long = modelManager.installedSizeBytes()
    fun availableStorageBytes(): Long = modelManager.availableFreeBytes()

    suspend fun installModel(onProgress: (DownloadProgress) -> Unit) {
        modelManager.downloadModel(onProgress)
    }

    suspend fun translate(text: String, source: Lang, target: Lang): String {
        if (text.isBlank()) return ""
        if (source == target) return text
        if (modelManager.isModelReady()) modelManager.prepareModel()
        if (!modelManager.isModelReady()) {
            throw IOException("The offline NLLB model is not installed. Install the 658 MB offline model first.")
        }
        val memory = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        memory.getMemoryInfo(info)
        if (info.availMem < MIN_AVAILABLE_RAM_BYTES) {
            throw IOException("NLLB needs about 1.8 GB of available RAM. Close other apps and try again.")
        }
        return withContext(Dispatchers.Default) {
            synchronized(lock) {
                val active = engine ?: NllbTranslatorEngine.load(
                    modelDir = modelManager.modelDir,
                    cachedTokenizer = cachedTokenizer
                ).also {
                    engine = it
                    cachedTokenizer = it.tokenizer
                }
                active.translate(
                    text,
                    NllbLanguageCodes.forLanguage(source),
                    NllbLanguageCodes.forLanguage(target)
                )
            }
        }
    }

    suspend fun deleteModel() {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                engine?.close()
                engine = null
                cachedTokenizer = null
                modelManager.deleteModel()
            }
        }
    }

    /** Call when the app is backgrounded to release the model's large native memory footprint. */
    fun evictFromMemory() {
        synchronized(lock) {
            engine?.close()
            engine = null
            cachedTokenizer = null
        }
    }

    companion object {
        private const val MIN_AVAILABLE_RAM_BYTES = 1_800_000_000L
    }
}
