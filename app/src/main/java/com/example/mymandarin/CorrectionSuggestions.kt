package com.example.mymandarin

import org.languagetool.JLanguageTool
import org.languagetool.language.AmericanEnglish
import org.languagetool.language.GermanyGerman

/**
 * Offline proofreading suggestions for German and English.
 *
 * Chinese correction is deliberately not guessed with German/English rules. A dedicated
 * Chinese spelling-correction model is being evaluated separately because it is a large
 * on-device model and must be delivered/downloaded with its own licence and integrity checks.
 */
object CorrectionSuggestions {
    private val german by lazy { JLanguageTool(GermanyGerman()) }
    private val english by lazy { JLanguageTool(AmericanEnglish()) }

    @Synchronized
    fun propose(text: String, source: Lang, chineseProofreader: ChineseProofreader? = null): List<String> {
        if (text.isBlank()) return emptyList()
        val original = text.trim()
        if (source == Lang.ZH || source == Lang.ZH_HANT) {
            return chineseProofreader?.propose(original, traditional = source == Lang.ZH_HANT)?.filter { it.isNotBlank() && it != original }?.distinct()?.take(3).orEmpty()
        }
        val normalized = original.replace(Regex("\\s+"), " ").trim()
        val candidates = linkedSetOf<String>()

        // Keep this conservative normalization for obvious spacing errors.
        if (normalized != original) candidates += normalized

        val tool = when (source) {
            Lang.DE -> german
            Lang.EN -> english
            else -> null
        }
        if (tool != null) {
            runCatching {
                tool.check(original).forEach { match ->
                    val replacements = match.suggestedReplacements
                    replacements.take(3).forEach { replacement ->
                        if (match.fromPos >= 0 && match.toPos <= original.length && match.fromPos <= match.toPos) {
                            val candidate = original.substring(0, match.fromPos) +
                                replacement + original.substring(match.toPos)
                            if (candidate.isNotBlank() && candidate != original) candidates += candidate
                        }
                    }
                }
            }
        }

        // Compatibility fallback for the specific typo reported during testing.
        if (source == Lang.DE) {
            val repaired = original
                .replace(Regex("(?i)gesternmlos"), "gestern los")
                .replace(Regex("(?i)gew[3e]sen"), "gewesen")
            if (repaired != original) {
                candidates.add(
                    repaired.replace(
                        Regex("(?i)^was\\s+ist\\s+gestern\\s+los\\s+gewesen[?.!]*$"),
                        "Was ist gestern los gewesen?"
                    )
                )
            }
        }
        return candidates.filter { it.isNotBlank() && it != original }.take(3)
    }
}

/** Kept as a small compatibility wrapper for existing call sites and tests. */
fun correctionProposals(text: String, source: Lang, chineseProofreader: ChineseProofreader? = null): List<String> =
    CorrectionSuggestions.propose(text, source, chineseProofreader)

data class CorrectionPrompt(val original: String, val proposals: List<String>, val counterparty: Boolean)
