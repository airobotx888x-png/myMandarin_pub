package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Test

class PinyinPronunciationTest {
    @Test
    fun keepsTurkishPronunciationHelpAvailableInCore() {
        assertEquals("ni hau", PinyinPronunciation.turkish("nǐ hǎo"))
    }

    @Test
    fun keepsGermanPronunciationHelpAvailableInCore() {
        assertEquals("ni chao", PinyinPronunciation.german("nǐ hǎo"))
    }
}
