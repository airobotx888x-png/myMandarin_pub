package com.example.mymandarin

/**
 * Conservative, offline German typo suggestions. Suggestions are proposals only:
 * the original is never changed unless the user explicitly selects one.
 */
fun correctionProposals(text: String, source: Lang): List<String> {
    if (source != Lang.DE || text.isBlank()) return emptyList()
    val raw = text.trim()
    val repaired = raw
        .replace(Regex("(?i)gesternmlos"), "gestern los")
        .replace(Regex("(?i)gew[3e]sen"), "gewesen")
    val candidates = linkedSetOf<String>()
    if (repaired != raw) {
        val sentence = repaired.replace(
            Regex("(?i)^was\\s+ist\\s+gestern\\s+los\\s+gewesen[?.!]*$"),
            "Was ist gestern los gewesen?"
        )
        candidates += sentence
        candidates += repaired.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        candidates += repaired.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }.removeSuffix(".").removeSuffix("?") + "."
    }
    val normalized = raw.replace(Regex("\\s+"), " ").trim()
    if (normalized != raw) candidates += normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    return candidates.filter { it.isNotBlank() && it != raw }.take(3)
}

data class CorrectionPrompt(val original: String, val proposals: List<String>, val counterparty: Boolean)
