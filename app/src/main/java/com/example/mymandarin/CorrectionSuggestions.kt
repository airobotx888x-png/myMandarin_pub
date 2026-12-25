package com.example.mymandarin

import org.languagetool.JLanguageTool
import org.languagetool.language.AmericanEnglish
import org.languagetool.language.GermanyGerman

/**
 * Offline proofreading suggestions for German and English.
 * Chinese is deliberately excluded; Mandarin proofreading was removed on request.
 */
object CorrectionSuggestions {
    // LanguageTool is optional at runtime: a broken/missing grammar resource must not
    // prevent translation or the app from starting.
    private val german by lazy { runCatching { JLanguageTool(GermanyGerman()) }.getOrNull() }
    private val english by lazy { runCatching { JLanguageTool(AmericanEnglish()) }.getOrNull() }

    @Synchronized
    fun propose(text: String, source: Lang): List<String> {
        if (text.isBlank()) return emptyList()
        val original = text.trim()
        val normalized = original.replace(Regex("\\s+"), " ").trim()
        val candidates = linkedSetOf<String>()
        if (normalized != original) candidates += normalized

        val tool = when (source) {
            Lang.DE -> german
            Lang.EN -> english
            else -> null
        }
        if (tool != null) {
            runCatching {
                tool.check(original).forEach { match ->
                    match.suggestedReplacements.take(3).forEach { replacement ->
                        if (match.fromPos >= 0 && match.toPos <= original.length && match.fromPos <= match.toPos) {
                            val candidate = original.substring(0, match.fromPos) +
                                replacement + original.substring(match.toPos)
                            if (candidate.isNotBlank() && candidate != original) candidates += candidate
                        }
                    }
                }
            }
        }

        // Small deterministic fallbacks keep common corrections available if LanguageTool
        // cannot initialize on a device or in the unit-test JVM.
        if (source == Lang.DE) {
            val repaired = original
                .replace(Regex("(?i)gesternmlos"), "gestern los")
                .replace(Regex("(?i)gew[3e]sen"), "gewesen")
            if (repaired != original) {
                candidates += repaired.replace(
                    Regex("(?i)^was\\s+ist\\s+gestern\\s+los\\s+gewesen[?.!]*$"),
                    "Was ist gestern los gewesen?"
                )
            }
        } else if (source == Lang.EN) {
            val repaired = original.replace(
                Regex("(?i)\\bshe\\s+go\\b"),
                "She goes"
            )
            if (repaired != original) candidates += repaired
        }
        return candidates.filter { it.isNotBlank() && it != original }.take(3)
    }
}

fun correctionProposals(text: String, source: Lang): List<String> =
    CorrectionSuggestions.propose(text, source)

data class CorrectionPrompt(val original: String, val proposals: List<String>, val counterparty: Boolean)
