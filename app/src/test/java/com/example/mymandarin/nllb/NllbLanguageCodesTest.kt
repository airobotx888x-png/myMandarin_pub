package com.example.mymandarin.nllb

import com.example.mymandarin.Lang
import org.junit.Assert.assertEquals
import org.junit.Test

class NllbLanguageCodesTest {
    @Test fun mapsGermanEnglishAndBothMandarinScriptsToNllbCodes() {
        assertEquals("deu_Latn", NllbLanguageCodes.forLanguage(Lang.DE))
        assertEquals("eng_Latn", NllbLanguageCodes.forLanguage(Lang.EN))
        assertEquals("zho_Hans", NllbLanguageCodes.forLanguage(Lang.ZH))
        assertEquals("zho_Hant", NllbLanguageCodes.forLanguage(Lang.ZH_HANT))
        try {
            NllbLanguageCodes.forLanguage(Lang.YUE)
            throw AssertionError("Legacy language must not have a model mapping")
        } catch (_: IllegalArgumentException) {
            // Legacy history values are intentionally unsupported.
        }
    }
}
