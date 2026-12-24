package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenVoiceChunkingTest {
    @Test fun preservesMandarinPunctuationAndChunkBoundaries() {
        val input = "今天天气很好，我们出去走走吧。再去喝茶！"
        val chunks = QwenVoiceEngine.splitAtPunctuation(input, 8)
        assertTrue(chunks.all { it.length <= 8 })
        assertEquals(input, chunks.joinToString(""))
    }

    @Test fun splitsLongTextEvenWhenThereIsNoPunctuation() {
        assertEquals(listOf("abcd", "efgh", "ijk"), QwenVoiceEngine.splitAtPunctuation("abcdefghijk", 4))
    }

    @Test fun chunkingPreservesSpacesBetweenWords() {
        val input = "This is a long sentence."
        assertEquals(input, QwenVoiceEngine.splitAtPunctuation(input, 8).joinToString(""))
    }

    @Test fun emptyTextProducesNoChunks() {
        assertTrue(QwenVoiceEngine.splitAtPunctuation("   ", 45).isEmpty())
    }
}
