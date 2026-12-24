package com.example.mymandarin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class OfflineVoiceSupportTest {
    @Test fun legacyLanguageHasNoVoiceSupport() {
        assertFalse(OfflineVoiceSupport.isExactLocale(Locale.forLanguageTag("yue-HK"), Lang.YUE))
    }

    @Test fun mandarinScriptsRequireTheirExpectedRegion() {
        assertTrue(OfflineVoiceSupport.isExactLocale(Locale.forLanguageTag("zh-CN"), Lang.ZH))
        assertTrue(OfflineVoiceSupport.isExactLocale(Locale.forLanguageTag("zh-TW"), Lang.ZH_HANT))
        assertFalse(OfflineVoiceSupport.isExactLocale(Locale.forLanguageTag("yue-HK"), Lang.ZH))
        assertFalse(OfflineVoiceSupport.isExactLocale(Locale.forLanguageTag("zh-CN"), Lang.ZH_HANT))
    }

    @Test fun europeanLanguageVoicesMatchTheirLanguage() {
        assertTrue(OfflineVoiceSupport.isExactLocale(Locale.GERMANY, Lang.DE))
        assertTrue(OfflineVoiceSupport.isExactLocale(Locale.UK, Lang.EN))
        assertFalse(OfflineVoiceSupport.isExactLocale(Locale.FRENCH, Lang.EN))
    }
}
