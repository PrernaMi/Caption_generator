package com.prernamittal.captiongenerator.ai.engine

/**
 * Rebuilds the words of a transcript from its full text when the model's tokens do not spell it.
 *
 * Whisper cuts text into pieces of bytes, not letters. A Hindi letter is three bytes, so a piece
 * often ends in the middle of a letter, and such a piece arrives here with that letter missing:
 * "मैंने" came out as "मने". The full text is put together before it is turned into letters, so
 * it is complete. This takes the words from the full text and the times from the tokens.
 *
 * Returns null when the tokens already spell the full text, as they do for English.
 */
internal fun repairWordsFromFullText(tokens: List<WordTimestamp>, fullText: String): List<WordTimestamp>? {
    val textWords = fullText.split(WHITESPACE).filter { it.isNotBlank() }
    if (textWords.isEmpty() || tokens.isEmpty()) return null
    val spelled = tokens.joinToString("") { it.word }.filterNot { it.isWhitespace() }
    if (spelled == textWords.joinToString("")) return null

    // A token that begins with a space begins a word; that space is one byte and is never lost
    val spans = mutableListOf<LongArray>()
    for (token in tokens) {
        if (spans.isEmpty() || token.word.startsWith(" ")) {
            spans.add(longArrayOf(token.startMs, token.endMs))
        } else {
            val last = spans.last()
            last[1] = maxOf(last[1], token.endMs)
        }
    }

    return textWords.mapIndexed { index, word ->
        // Same number of words: one span each. Otherwise spread the words over the spans evenly.
        val span = if (spans.size == textWords.size) index else index * spans.size / textWords.size
        val nextSpan = if (spans.size == textWords.size) index + 1 else (index + 1) * spans.size / textWords.size
        val start = spans[span][0]
        val end = if (nextSpan > span) spans[span][1] else start
        WordTimestamp(word = word, startMs = start, endMs = maxOf(end, start + MIN_WORD_MS))
    }.let { spreadSharedSpans(it) }
}

/** Words that landed on the same span share its time in order, instead of all starting together. */
private fun spreadSharedSpans(words: List<WordTimestamp>): List<WordTimestamp> {
    val result = words.toMutableList()
    var index = 0
    while (index < result.size) {
        var last = index
        while (last + 1 < result.size && result[last + 1].startMs == result[index].startMs) last++
        if (last > index) {
            val start = result[index].startMs
            val end = maxOf(result[last].endMs, start + MIN_WORD_MS * (last - index + 1))
            val each = (end - start) / (last - index + 1)
            for (i in index..last) {
                val from = start + (i - index) * each
                result[i] = result[i].copy(startMs = from, endMs = from + each)
            }
        }
        index = last + 1
    }
    return result
}

private val WHITESPACE = Regex("\\s+")
private const val MIN_WORD_MS = 100L
