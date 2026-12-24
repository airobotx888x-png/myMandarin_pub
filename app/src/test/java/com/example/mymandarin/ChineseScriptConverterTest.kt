package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Test

class ChineseScriptConverterTest {
    @Test
    fun convertsSimplifiedToTraditionalAndBack() {
        assertEquals("奮鬥", ChineseScriptConverter.toTraditional("奋斗"))
        assertEquals("奋斗", ChineseScriptConverter.toSimplified("奮鬥"))
    }

    @Test
    fun supportsHongKongTraditionalVariant() {
        assertEquals("千家萬户瞳瞳日 總把新桃換舊符", ChineseScriptConverter.toHongKongTraditional("千家万户瞳瞳日 总把新桃换旧符"))
    }

    @Test
    fun exposesOnlyGermanEnglishAndMandarinScriptChoices() {
        assertEquals(true, Lang.ZH.isMandarin)
        assertEquals(true, Lang.ZH_HANT.isMandarin)
        assertEquals(false, Lang.YUE in Lang.CORE_CHOICES)
        assertEquals(listOf(Lang.DE, Lang.EN, Lang.ZH, Lang.ZH_HANT), Lang.CORE_CHOICES)
    }
}
