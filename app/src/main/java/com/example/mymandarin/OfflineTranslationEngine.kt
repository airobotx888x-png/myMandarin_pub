package com.example.mymandarin

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.concurrent.TimeUnit

/**
 * No-cost on-device translation prototype.
 * ML Kit provides free on-device German/English/Chinese translation.
 * Simplified/Traditional conversion is performed locally with OpenCC.
 */
object OfflineTranslationEngine {
    fun supportsTranslation(language: Lang): Boolean = language != Lang.YUE

    fun providerCode(language: Lang): String = when (language) {
        Lang.DE -> TranslateLanguage.GERMAN
        Lang.EN -> TranslateLanguage.ENGLISH
        Lang.ZH, Lang.ZH_HANT -> TranslateLanguage.CHINESE
        Lang.YUE -> throw UnsupportedOperationException(
            "This legacy language entry is not supported. Choose German, English or Mandarin."
        )
    }

    private fun modelLanguage(language: Lang): Lang =
        if (language == Lang.ZH_HANT) Lang.ZH else language

    private fun remoteModel(language: Lang) =
        TranslateRemoteModel.Builder(providerCode(modelLanguage(language))).build()

    fun isModelDownloaded(language: Lang): Boolean {
        if (language == Lang.EN) return true
        require(supportsTranslation(language)) { "This language is not supported." }
        return Tasks.await(
            RemoteModelManager.getInstance().isModelDownloaded(remoteModel(language)),
            30, TimeUnit.SECONDS
        )
    }

    fun downloadModel(language: Lang) {
        require(language != Lang.EN) { "English is included and does not need a separate model." }
        require(supportsTranslation(language)) { "This language is not supported." }
        val wifiOnly = DownloadConditions.Builder().requireWifi().build()
        Tasks.await(
            RemoteModelManager.getInstance().download(remoteModel(language), wifiOnly),
            10, TimeUnit.MINUTES
        )
    }

    fun translate(text: String, from: Lang, to: Lang): String {
        require(text.isNotBlank()) { "Enter text to translate." }
        require(from != to) { "Choose two different languages or writing systems." }
        require(supportsTranslation(from) && supportsTranslation(to)) {
            "This legacy language entry is not supported. Choose German, English or Mandarin."
        }

        // Script-only conversion must not invoke a machine-translation model.
        if (from.isMandarin && to.isMandarin) {
            return when (to) {
                Lang.ZH -> ChineseScriptConverter.toSimplified(text)
                Lang.ZH_HANT -> ChineseScriptConverter.toTraditional(text)
                else -> text
            }
        }

        val normalizedInput = if (from == Lang.ZH_HANT) {
            ChineseScriptConverter.toSimplified(text)
        } else text

        listOf(from, to).map(::modelLanguage).distinct().filter { it != Lang.EN }.forEach { language ->
            if (!isModelDownloaded(language)) {
                throw IllegalStateException(
                    "The offline ${language.label} model is not installed. Open Menu → Offline translation models and download it over Wi-Fi first."
                )
            }
        }

        val translator = Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(providerCode(from))
                .setTargetLanguage(providerCode(to))
                .build()
        )
        return try {
            val translated = TranslationTextChunker.split(normalizedInput).joinToString("") { chunk ->
                val part = if (chunk.text.isBlank()) "" else {
                    Tasks.await(translator.translate(chunk.text), 90, TimeUnit.SECONDS).trim()
                }
                part + chunk.separator
            }
            if (translated.isBlank()) throw IllegalStateException("The offline model returned an empty translation.")
            if (to == Lang.ZH_HANT) ChineseScriptConverter.toTraditional(translated) else translated
        } finally {
            translator.close()
        }
    }
}
