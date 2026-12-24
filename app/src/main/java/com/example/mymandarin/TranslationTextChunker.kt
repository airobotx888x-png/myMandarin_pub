package com.example.mymandarin

data class TranslationChunk(val text: String, val separator: String)

/**
 * Splits long input before model token limits while preserving every original
 * whitespace separator and sentence punctuation. Both local engines use it.
 */
object TranslationTextChunker {
    const val DEFAULT_MAX_CHARS = 240
    private val sentencePunctuation = setOf('。', '！', '？', '.', '!', '?', ';', '；')

    fun split(text: String, maxChars: Int = DEFAULT_MAX_CHARS): List<TranslationChunk> {
        require(maxChars > 0) { "Maximum chunk size must be positive." }
        if (text.isEmpty()) return emptyList()
        if (text.length <= maxChars && '\n' !in text) return listOf(TranslationChunk(text, ""))

        val chunks = mutableListOf<TranslationChunk>()
        var start = 0
        while (start < text.length) {
            val nextLineBreak = text.indexOf('\n', start)
            val hardLineLimit = minOf(start + maxChars, text.length)
            if (nextLineBreak in start until hardLineLimit) {
                val contentEnd = if (nextLineBreak > start && text[nextLineBreak - 1] == '\r') nextLineBreak - 1 else nextLineBreak
                chunks += TranslationChunk(text.substring(start, contentEnd), text.substring(contentEnd, nextLineBreak + 1))
                start = nextLineBreak + 1
                continue
            }
            if (text[start].isWhitespace()) {
                var end = start + 1
                while (end < text.length && text[end].isWhitespace()) end++
                chunks += TranslationChunk("", text.substring(start, end))
                start = end
                continue
            }

            var hardEnd = minOf(start + maxChars, text.length)
            if (hardEnd < text.length && hardEnd > start && Character.isLowSurrogate(text[hardEnd])) {
                hardEnd--
            }
            if (hardEnd <= start) hardEnd = minOf(start + 1, text.length)
            if (hardEnd == text.length) {
                chunks += TranslationChunk(text.substring(start), "")
                break
            }

            val window = text.substring(start, hardEnd)
            val punctuation = window.indexOfLast { it in sentencePunctuation }
            val whitespace = window.indexOfLast { it.isWhitespace() }
            val punctuationEnd = if (punctuation >= 0) punctuation + 1 else -1
            val whitespaceEnd = whitespace
            val preferredEnd = maxOf(punctuationEnd, whitespaceEnd)
            val splitEnd = if (preferredEnd >= maxChars / 2) {
                start + preferredEnd
            } else {
                hardEnd
            }

            var separatorEnd = splitEnd
            if (splitEnd < text.length && text[splitEnd].isWhitespace()) {
                while (separatorEnd < text.length && text[separatorEnd].isWhitespace()) {
                    separatorEnd++
                }
            }
            chunks += TranslationChunk(
                text.substring(start, splitEnd),
                text.substring(splitEnd, separatorEnd)
            )
            start = separatorEnd
        }
        return chunks
    }
}
