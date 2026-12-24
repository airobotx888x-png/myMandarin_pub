package com.example.mymandarin

import com.google.mlkit.nl.translate.TranslateLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test

class OfflineTranslationTest {
    @Test
    fun mapsMandarinScriptsToTheChineseModel() {
        assertEquals(TranslateLanguage.GERMAN, OfflineTranslationEngine.providerCode(Lang.DE))
        assertEquals(TranslateLanguage.ENGLISH, OfflineTranslationEngine.providerCode(Lang.EN))
        assertEquals(TranslateLanguage.CHINESE, OfflineTranslationEngine.providerCode(Lang.ZH))
        assertEquals(TranslateLanguage.CHINESE, OfflineTranslationEngine.providerCode(Lang.ZH_HANT))
    }

    @Test
    fun legacyLanguageIsNotAvailableInTranslationEngine() {
        assertFalse(OfflineTranslationEngine.supportsTranslation(Lang.YUE))
        try {
            OfflineTranslationEngine.providerCode(Lang.YUE)
            fail("Legacy language must not be mapped to Mandarin.")
        } catch (_: UnsupportedOperationException) {
            // Expected: this app supports German, English and Mandarin only.
        }
    }
}
