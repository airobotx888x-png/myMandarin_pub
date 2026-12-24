package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationPlanTest {
    @Test fun germanTranslatesToEnglishAndMandarin() {
        assertEquals(listOf(Lang.EN, Lang.ZH), TranslationPlan.targetsFor(Lang.DE))
    }

    @Test fun englishTranslatesToGermanAndMandarin() {
        assertEquals(listOf(Lang.DE, Lang.ZH), TranslationPlan.targetsFor(Lang.EN))
    }

    @Test fun simplifiedMandarinTranslatesToGermanAndEnglish() {
        assertEquals(listOf(Lang.DE, Lang.EN), TranslationPlan.targetsFor(Lang.ZH))
    }

    @Test fun traditionalMandarinTranslatesToGermanAndEnglish() {
        assertEquals(listOf(Lang.DE, Lang.EN), TranslationPlan.targetsFor(Lang.ZH_HANT))
    }

    @Test fun onlyFourSupportedLanguageChoicesAreVisible() {
        assertEquals(listOf(Lang.DE, Lang.EN, Lang.ZH, Lang.ZH_HANT), Lang.CORE_CHOICES)
        assertTrue(Lang.YUE !in Lang.CORE_CHOICES)
    }
}
