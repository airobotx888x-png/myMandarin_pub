package com.example.mymandarin

import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

/** Selects installed local voices for German, English and Mandarin only. */
object OfflineVoiceSupport {
    fun isExactLocale(voiceLocale: Locale, language: Lang): Boolean {
        val requested = language.locale
        if (!voiceLocale.language.equals(requested.language, ignoreCase = true)) return false
        return when (language) {
            Lang.ZH -> voiceLocale.country.equals("CN", ignoreCase = true)
            Lang.ZH_HANT -> voiceLocale.country.equals("TW", ignoreCase = true)
            Lang.YUE -> false // Cantonese is handled by the dedicated Qwen voice, never Mandarin system TTS.
            else -> true
        }
    }

    fun findOfflineVoice(voices: Set<Voice>?, language: Lang): Voice? {
        if (language == Lang.YUE) return null
        return voices?.asSequence()
            ?.filterNot { it.isNetworkConnectionRequired }
            ?.filter { isExactLocale(it.locale, language) }
            ?.sortedBy { it.name }
            ?.firstOrNull()
    }

    fun speak(tts: TextToSpeech, text: String, language: Lang): Boolean {
        if (text.isBlank()) return false
        val voice = findOfflineVoice(tts.voices, language) ?: return false
        tts.voice = voice
        return tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "myMANDARIN-" + language.name) == TextToSpeech.SUCCESS
    }
}
