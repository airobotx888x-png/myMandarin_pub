package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationTextChunkerTest {
    @Test fun preservesAllCharactersAndWhitespaceAcrossLongEnglishText() {
        val input = "This is a long translation request. ".repeat(30)
        val chunks = TranslationTextChunker.split(input, 40)
        assertTrue(chunks.all { it.text.length <= 40 })
        assertEquals(input, chunks.joinToString("") { it.text + it.separator })
    }

    @Test fun preservesChinesePunctuationAcrossChunks() {
        val input = "今天天气很好，我们出去走走吧。".repeat(40)
        val chunks = TranslationTextChunker.split(input, 30)
        assertTrue(chunks.all { it.text.length <= 30 })
        assertEquals(input, chunks.joinToString("") { it.text + it.separator })
    }

    @Test fun preservesLineBreaksAndEmptyWhitespaceChunks() {
        val input = "Hello world.\n\n你好世界！\n"
        assertEquals(input, TranslationTextChunker.split(input, 8).joinToString("") { it.text + it.separator })
    }

    @Test fun shortTextStaysInOneChunk() {
        assertEquals(listOf(TranslationChunk("hello", "")), TranslationTextChunker.split("hello"))
    }

    @Test fun shortMultilineTextKeepsLineBreaksAsChunkSeparators() {
        val input = "Hello\n你好"
        val chunks = TranslationTextChunker.split(input)
        assertEquals(input, chunks.joinToString("") { it.text + it.separator })
        assertEquals("\n", chunks.first().separator)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveChunkSize() {
        TranslationTextChunker.split("hello", 0)
    }
}
