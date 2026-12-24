package com.example.mymandarin

import android.content.Context

/** Eine Zeile der Wortliste: Deutsch, Englisch, Chinesisch und die Aussprachen. */
data class WordRow(
    val de: String,
    val en: String,
    val zh: String,
    val py: String,
    val tr: String,
    val dePron: String,
    val cat: String = ""
) {
    fun textIn(lang: Lang): String = when (lang) {
        Lang.DE -> de
        Lang.EN -> en
        Lang.ZH -> ChineseScriptConverter.toSimplified(zh)
        Lang.ZH_HANT -> ChineseScriptConverter.toTraditional(zh)
        Lang.YUE -> throw UnsupportedOperationException("The built-in vocabulary has no Cantonese translations yet.")
    }
}

/** Liest die eingebaute Wortliste (assets/Wordlist_English.csv) einmal und sucht darin. */
object WordList {
    @Volatile
    private var rows: List<WordRow>? = null

    private fun all(context: Context): List<WordRow> {
        rows?.let { return it }
        synchronized(this) {
            rows?.let { return it }
            val loaded = context.assets.open("Wordlist_English.csv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.drop(1).mapNotNull { parse(it) }.toList()
            }
            rows = loaded
            return loaded
        }
    }

    private fun parse(line: String): WordRow? {
        val c = line.removePrefix("\uFEFF").split(";")
        if (c.size < 5) return null
        val pron = c[3].split("|").map { it.trim() }
        val py = pron.getOrElse(0) { "" }
        // Missing Turkish or German pronunciation is filled in from the pinyin, per the Help table.
        return WordRow(
            de = c[1].trim(),
            en = c[2].trim(),
            zh = c[4].trim(),
            py = py,
            tr = pron.getOrElse(1) { "" }.ifBlank { PinyinPronunciation.turkish(py) },
            dePron = pron.getOrElse(2) { "" }.ifBlank { PinyinPronunciation.german(py) },
            cat = c[0].trim()
        )
    }

    /** Alle Zeilen der eingebauten Wortliste (für die Kategorie-Ansicht). */
    fun rows(context: Context): List<WordRow> = all(context)

    fun find(context: Context, text: String, from: Lang): WordRow? {
        val t = text.trim()
        if (t.isEmpty()) return null
        val lower = t.lowercase()
        return all(context).firstOrNull { row ->
            when (from) {
                Lang.DE -> row.de.lowercase() == lower
                Lang.EN -> row.en.lowercase() == lower
                // Chinese input: characters, or pinyin with or without tone marks and spaces
                Lang.ZH, Lang.ZH_HANT -> row.zh == ChineseScriptConverter.toSimplified(t) || normalizePinyin(row.py) == normalizePinyin(t)
                Lang.YUE -> false
            }
        }
    }

    /** Kleinbuchstaben, ohne Tonzeichen, Leerzeichen, Apostroph und Bindestrich: "píng guǒ" wird "pingguo". */
    fun normalizePinyin(text: String): String {
        val decomposed = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{M}+"), "")
            .lowercase()
            .replace(Regex("[\\s'\\-]"), "")
    }
}
