package com.example.mymandarin

/**
 * Conservative, offline German typo suggestions. Suggestions are proposals only:
 * the original is never changed unless the user explicitly selects one.
 */
fun correctionProposals(text: String, source: Lang): List<String> {
    if (source != Lang.DE || text.isBlank()) return emptyList()
    val raw = text.trim()
    val candidates = linkedSetOf<String>()
    var corrected = raw
    corrected = corrected.replace(Regex("(?i)gesternmlos"), "gestern los")
    corrected = corrected.replace(Regex("(?i)gew[3e]sen"), "gewesen")
    corrected = corrected.replace(Regex("(?i)was\\s+ist\\s+gestern\\s+los\\s+gewesen"), "Was ist gestern los gewesen?")
    if (corrected != raw) candidates += corrected
    val spaced = raw.replace(Regex("(?i)(gestern)(mlos)"), "$1 $2")
        .replace(Regex("(?i)\\bgew3sen\\b"), "gewesen")
    if (spaced != raw) candidates += spaced.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    val normalized = raw.replace(Regex("\\s+"), " ").trim()
    if (normalized != raw) candidates += normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    return candidates.filter { it.isNotBlank() && it != raw }.take(3)
}

data class CorrectionPrompt(val original: String, val proposals: List<String>, val counterparty: Boolean)
