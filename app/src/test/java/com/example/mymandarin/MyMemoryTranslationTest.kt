package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MyMemoryTranslationTest {
    @Test
    fun mapsAllThreeSupportedLanguagesToExplicitProviderCodes() {
        assertEquals("de", MyMemoryLanguageCodes.code(Lang.DE))
        assertEquals("en", MyMemoryLanguageCodes.code(Lang.EN))
        assertEquals("zh-CN", MyMemoryLanguageCodes.code(Lang.ZH))
    }

    @Test
    fun dailySafetyBudgetIsBelowPublishedAnonymousQuota() {
        assertTrue(MyMandarinTranslators.DAILY_CHARACTER_BUDGET in 1..4_500)
    }
}
