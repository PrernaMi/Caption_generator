package com.prernamittal.captiongenerator.ai.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordRepairTest {

    private fun token(text: String, startMs: Long, endMs: Long) = WordTimestamp(text, startMs, endMs)

    @Test
    fun `tokens that spell the text are left alone`() {
        val tokens = listOf(token(" Norm", 0, 200), token("ally,", 200, 400), token(" I", 400, 500))
        assertNull(repairWordsFromFullText(tokens, "Normally, I"))
    }

    @Test
    fun `broken Hindi tokens take their words from the full text`() {
        // What the model returned for "मैंने कहीं पढ़ा था": letters cut in half are missing
        val tokens = listOf(
            token(" म", 160, 250), token("ने", 250, 299),
            token(" कही", 299, 620),
            token(" ", 620, 700), token("ा", 700, 740),
            token(" ", 740, 800), token("ा", 800, 840)
        )
        val words = repairWordsFromFullText(tokens, "मैंने कहीं पढ़ा था")!!

        assertEquals(listOf("मैंने", "कहीं", "पढ़ा", "था"), words.map { it.word })
        assertEquals(listOf(160L, 299L, 620L, 740L), words.map { it.startMs })
        assertEquals(840L, words.last().endMs)
    }

    @Test
    fun `a different number of words still gives times in order inside the audio`() {
        val tokens = listOf(token(" ा", 0, 400), token(" ो", 400, 1000))
        val words = repairWordsFromFullText(tokens, "एक दो तीन चार पाँच")!!

        assertEquals(5, words.size)
        assertTrue(words.zipWithNext().all { (a, b) -> a.startMs < b.startMs })
        assertTrue(words.all { it.endMs > it.startMs })
        assertTrue(words.first().startMs == 0L && words.last().startMs < 1000L)
    }
}
