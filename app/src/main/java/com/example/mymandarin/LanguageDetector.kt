package com.example.mymandarin

/** Conservative local detection for German, English and Mandarin writing systems. */
data class LanguageDetection(
    val language: Lang?,
    val confidence: Float,
    val needsManualChoice: Boolean,
    val explanation: String
)

object LanguageDetector {
    private val germanWords = setOf("der", "die", "das", "und", "ist", "nicht", "ich", "du", "wir", "mit", "ein", "eine", "für", "auf", "aber", "hallo")
    private val englishWords = setOf("the", "and", "is", "are", "not", "i", "you", "we", "with", "for", "on", "but", "hello", "what", "where")
    private val simplifiedMarkers = setOf('这', '个', '吗', '们', '为', '没', '发', '后', '里', '与', '从', '说', '国')
    private val traditionalMarkers = setOf('這', '個', '嗎', '們', '為', '沒', '發', '後', '裡', '與', '從', '說', '國')

    fun detect(text: String): LanguageDetection {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return LanguageDetection(null, 0f, true, "Enter text first.")
        val words = Regex("[\\p{L}]+").findAll(trimmed.lowercase()).map { it.value }.toSet()
        val germanHits = words.intersect(germanWords).size
        val englishHits = words.intersect(englishWords).size
        val hasGermanDiacritic = trimmed.any { it in "äöüÄÖÜß" }
        if (hasGermanDiacritic || germanHits >= 2 && germanHits > englishHits) {
            return LanguageDetection(Lang.DE, if (hasGermanDiacritic) 0.96f else 0.82f, false, "Detected German.")
        }
        if (englishHits >= 1 && englishHits > germanHits) {
            return LanguageDetection(Lang.EN, 0.78f, false, "Detected English.")
        }

        val han = trimmed.filter { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }
        if (han.isNotEmpty()) {
            val simplifiedHits = han.toSet().intersect(simplifiedMarkers).size
            val traditionalHits = han.toSet().intersect(traditionalMarkers).size
            if (simplifiedHits > 0 && traditionalHits == 0) {
                return LanguageDetection(Lang.ZH, 0.78f, false, "Detected Simplified Chinese script; please confirm Mandarin.")
            }
            if (traditionalHits > 0 && simplifiedHits == 0) {
                return LanguageDetection(null, 0.55f, true, "Traditional Chinese script detected. Select Mandarin Traditional if that is your intended language.")
            }
            return LanguageDetection(null, 0.35f, true, "Chinese characters detected, but the language or script is ambiguous. Choose it manually.")
        }
        if (germanHits > 0) return LanguageDetection(Lang.DE, 0.62f, false, "Likely German; please check.")
        if (englishHits > 0) return LanguageDetection(Lang.EN, 0.62f, false, "Likely English; please check.")
        return LanguageDetection(null, 0f, true, "Could not reliably detect the language. Choose it manually.")
    }
}
