package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageDetectorTest {
    @Test fun detectsGermanAndEnglish() {
        assertEquals(Lang.DE, LanguageDetector.detect("Ich möchte heute nach Hause gehen.").language)
        assertEquals(Lang.EN, LanguageDetector.detect("I would like to go home today.").language)
    }

    @Test fun recognizesShortGermanQuestionWithUmlautBeforePinyinHeuristics() {
        val detection = LanguageDetector.detect("wie spät ist es?")
        assertEquals(Lang.DE, detection.language)
        assertTrue(detection.confidence >= 0.75f)
    }

    @Test fun detectsSimplifiedScriptAndAsksForTraditionalScriptConfirmation() {
        assertEquals(Lang.ZH, LanguageDetector.detect("这个东西没有问题").language)
        val traditional = LanguageDetector.detect("我不知道這是什麼")
        assertTrue(traditional.needsManualChoice)
        assertEquals(null, traditional.language)
    }

    @Test fun emptyAndUnclearTextAreNotGuessed() {
        assertTrue(LanguageDetector.detect("   ").needsManualChoice)
        assertTrue(LanguageDetector.detect("12345").needsManualChoice)
    }
}
