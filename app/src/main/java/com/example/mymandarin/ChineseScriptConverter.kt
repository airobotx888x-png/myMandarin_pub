package com.example.mymandarin

import com.github.houbb.opencc4j.util.ZhConverterUtil
import com.github.houbb.opencc4j.util.ZhHkConverterUtil

/**
 * Offline, deterministic character/phrase conversion.
 * This changes writing systems; it does not translate Mandarin into Cantonese.
 */
object ChineseScriptConverter {
    fun toSimplified(text: String): String = ZhConverterUtil.toSimple(text)

    fun toTraditional(text: String): String = ZhConverterUtil.toTraditional(text)

    /** Hong Kong regional traditional forms, distinct from Taiwan forms. */
    fun toHongKongTraditional(text: String): String = ZhHkConverterUtil.toTraditional(text)
}
