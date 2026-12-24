package com.example.mymandarin

import java.text.Normalizer

/**
 * Approximate Turkish and German spellings of pinyin, following the "Pinyin pronunciation" section of the Help screen.
 * Tone marks are ignored. Syllables that cannot be read are skipped.
 * Convention: "v" in the internal keys stands for ü.
 */
object PinyinPronunciation {

    private val initials = listOf("zh", "ch", "sh", "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h", "j", "q", "x", "r", "z", "c", "s")

    private val initialTr = mapOf(
        "b" to "p", "p" to "p", "m" to "m", "f" to "f", "d" to "t", "t" to "t", "n" to "n", "l" to "l",
        "g" to "k", "k" to "k", "h" to "h", "j" to "c", "q" to "ç", "x" to "ş", "zh" to "ç", "ch" to "ç",
        "sh" to "ş", "r" to "j", "z" to "dz", "c" to "ts", "s" to "s"
    )

    private val initialDe = mapOf(
        "b" to "p", "p" to "ph", "m" to "m", "f" to "f", "d" to "t", "t" to "th", "n" to "n", "l" to "l",
        "g" to "k", "k" to "kh", "h" to "ch", "j" to "dsch", "q" to "tsch", "x" to "sch", "zh" to "dsch",
        "ch" to "tsch", "sh" to "sch", "r" to "r", "z" to "dz", "c" to "z", "s" to "s"
    )

    private val finalTr = mapOf(
        "a" to "a", "o" to "o", "e" to "ı", "i" to "i", "ı" to "ı", "u" to "u", "v" to "ü",
        "ai" to "ay", "ei" to "ey", "ao" to "au", "ou" to "ou", "an" to "an", "en" to "en", "ang" to "ang",
        "eng" to "eng", "ong" to "ung", "er" to "er", "ia" to "ya", "ie" to "ye", "iao" to "yau", "iu" to "yu",
        "ian" to "yen", "in" to "in", "iang" to "yang", "ing" to "ing", "iong" to "yung", "ua" to "va",
        "uo" to "vo", "uai" to "vay", "ui" to "vey", "uan" to "van", "un" to "vun", "uang" to "vang",
        "ueng" to "veng", "ve" to "üe", "van" to "üan", "vn" to "ün"
    )

    private val finalDe = mapOf(
        "a" to "a", "o" to "o", "e" to "ö", "i" to "i", "ı" to "i", "u" to "u", "v" to "ü",
        "ai" to "ai", "ei" to "ei", "ao" to "ao", "ou" to "ou", "an" to "an", "en" to "en", "ang" to "ang",
        "eng" to "eng", "ong" to "ong", "er" to "er", "ia" to "ja", "ie" to "je", "iao" to "jau", "iu" to "jo",
        "ian" to "jen", "in" to "in", "iang" to "jang", "ing" to "ing", "iong" to "jung", "ua" to "wa",
        "uo" to "wo", "uai" to "wai", "ui" to "wei", "uan" to "wan", "un" to "wen", "uang" to "wang",
        "ueng" to "weng", "ve" to "üe", "van" to "üan", "vn" to "ün"
    )

    /** Spellings that start with y or w are written with no initial; map them to their real finals. */
    private val zeroInitialSpelling = mapOf(
        "yi" to "i", "ya" to "ia", "ye" to "ie", "yao" to "iao", "you" to "iu", "yan" to "ian", "yin" to "in",
        "yang" to "iang", "ying" to "ing", "yong" to "iong", "wu" to "u", "wa" to "ua", "wo" to "uo",
        "wai" to "uai", "wei" to "ui", "wan" to "uan", "wen" to "un", "wang" to "uang", "weng" to "ueng",
        "yu" to "v", "yue" to "ve", "yuan" to "van", "yun" to "vn"
    )

    /** Turkish spelling of a whole pinyin string, e.g. "nǐ hǎo" -> "ni hau". */
    fun turkish(py: String): String = render(py).first

    /** German spelling of a whole pinyin string, e.g. "nǐ hǎo" -> "ni chau". */
    fun german(py: String): String = render(py).second

    private fun render(py: String): Pair<String, String> {
        val syllables = py.split(' ', '-', '\'').filter { it.isNotBlank() }
        val tr = mutableListOf<String>()
        val de = mutableListOf<String>()
        for (raw in syllables) {
            val pair = syllable(raw) ?: continue
            tr += pair.first
            de += pair.second
        }
        return tr.joinToString(" ") to de.joinToString(" ")
    }

    private fun syllable(raw: String): Pair<String, String>? {
        var s = raw.lowercase().replace("ü", "v").replace("u:", "v")
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{Mn}"), "")
        zeroInitialSpelling[s]?.let { s = it }
        val ini = initials.firstOrNull { s.startsWith(it) } ?: ""
        var fin = s.substring(ini.length)
        if ((ini == "j" || ini == "q" || ini == "x") && fin.startsWith("u")) {
            fin = "v" + fin.substring(1)
        }
        if (ini in listOf("zh", "ch", "sh", "r", "z", "c", "s") && fin == "i") fin = "ı"
        val trFinal = finalTr[fin] ?: return null
        val deFinal = finalDe[fin] ?: return null
        return Pair((initialTr[ini] ?: "") + trFinal, (initialDe[ini] ?: "") + deFinal)
    }
}
