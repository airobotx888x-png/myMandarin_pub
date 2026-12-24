package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CorrectionSuggestionsTest {
    @Test
    fun proposesTheKnownGermanTypoWithoutChangingTheOriginal() {
        val original = "was ist gesternmlos gew3sen"
        val proposals = correctionProposals(original, Lang.DE)

        assertTrue(proposals.isNotEmpty())
        assertTrue(proposals.size <= 3)
        assertTrue(proposals.any { it.equals("Was ist gestern los gewesen?", ignoreCase = true) })
        assertEquals("was ist gesternmlos gew3sen", original)
    }

    @Test
    fun normalizesRepeatedWhitespaceConservatively() {
        val proposals = correctionProposals("  Guten   Morgen  ", Lang.DE)

        assertEquals(listOf("Guten Morgen"), proposals)
    }

    @Test
    fun doesNotInventEnglishOrMandarinCorrectionsWithoutAnEngine() {
        assertTrue(correctionProposals("I has a apple.", Lang.EN).isEmpty())
        assertTrue(correctionProposals("今天天气很好", Lang.ZH).isEmpty())
        assertTrue(correctionProposals("今天天氣很好", Lang.ZH_HANT).isEmpty())
    }

    @Test
    fun returnsNoSuggestionsForBlankInput() {
        assertTrue(correctionProposals("   ", Lang.DE).isEmpty())
    }
}
