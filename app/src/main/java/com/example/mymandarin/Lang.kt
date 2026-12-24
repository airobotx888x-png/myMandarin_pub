package com.example.mymandarin

import net.sourceforge.pinyin4j.PinyinHelper
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType
import java.util.Locale

/**
 * Language choices shown to learners.
 * ZH and ZH_HANT are Mandarin in different writing systems.
 */
enum class Lang(
    val label: String,
    val shortLabel: String,
    val deeplSource: String,
    val deeplTarget: String,
    val speechTag: String,
    val locale: Locale
) {
    DE("German", "DE", "DE", "DE", "de-DE", Locale.GERMANY),
    EN("English", "EN", "EN", "EN-US", "en-US", Locale.US),
    ZH("Mandarin · Simplified", "简体", "ZH", "ZH", "zh-CN", Locale.SIMPLIFIED_CHINESE),
    ZH_HANT("Mandarin · Traditional", "繁體", "ZH", "ZH", "zh-TW", Locale.TRADITIONAL_CHINESE),
    @Deprecated("Legacy saved-data compatibility only; not selectable or supported")
    YUE("Legacy unsupported", "—", "", "", "", Locale.ROOT);

    val isMandarin: Boolean get() = this == ZH || this == ZH_HANT

    companion object {
        val CORE_CHOICES: List<Lang> = listOf(DE, EN, ZH, ZH_HANT)
    }
}

/** Converts Chinese characters to Mandarin Pinyin with tone marks. */
fun toPinyin(text: String): String {
    val format = HanyuPinyinOutputFormat().apply {
        caseType = HanyuPinyinCaseType.LOWERCASE
        toneType = HanyuPinyinToneType.WITH_TONE_MARK
        vCharType = HanyuPinyinVCharType.WITH_U_UNICODE
    }
    val sb = StringBuilder()
    for (ch in text) {
        val readings = PinyinHelper.toHanyuPinyinStringArray(ch, format)
        if (!readings.isNullOrEmpty()) sb.append(readings[0]).append(' ') else sb.append(ch)
    }
    return sb.toString().replace(Regex("\\s+"), " ").trim()
}
