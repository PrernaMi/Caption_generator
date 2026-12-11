package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CaptionEditingTest {

    private fun segment(id: String, startMs: Long, endMs: Long, vararg words: String): CaptionSegment {
        val perWord = (endMs - startMs) / words.size
        return CaptionSegment(
            id = id,
            text = words.joinToString(" "),
            startMs = startMs,
            endMs = endMs,
            words = words.mapIndexed { i, w ->
                RecognizedWord("${id}_$i", w, startMs + i * perWord, startMs + (i + 1) * perWord)
            }
        )
    }

    private val list = listOf(
        segment("a", 0, 2000, "one", "two", "three", "four"),
        segment("b", 3000, 4000, "five")
    )

    @Test
    fun split_cutsAtThePlayhead() {
        val result = CaptionEditing.split(list, "a", positionMs = 1600, newId = "n")

        assertEquals(listOf("one two three", "four", "five"), result.map { it.text })
        assertEquals(1500L, result[0].endMs)
        assertEquals(1500L, result[1].startMs)
        assertEquals(2000L, result[1].endMs)
    }

    @Test
    fun split_usesMiddleWordWhenPlayheadIsElsewhere() {
        val result = CaptionEditing.split(list, "a", positionMs = 9000, newId = "n")

        assertEquals(listOf("one two", "three four", "five"), result.map { it.text })
    }

    @Test
    fun split_leavesSingleWordCaptionAlone() {
        assertEquals(list, CaptionEditing.split(list, "b", positionMs = 3500, newId = "n"))
    }

    @Test
    fun mergeWithNext_joinsTextWordsAndTimes() {
        val result = CaptionEditing.mergeWithNext(list, "a")

        assertEquals(1, result.size)
        assertEquals("one two three four five", result[0].text)
        assertEquals(0L, result[0].startMs)
        assertEquals(4000L, result[0].endMs)
        assertEquals(5, result[0].words.size)
        assertEquals(list, CaptionEditing.mergeWithNext(list, "b"))
    }

    @Test
    fun freeSlot_startsAfterTheCaptionUnderThePlayheadAndStopsAtTheNext() {
        assertEquals(CaptionEditing.Range(2000, 3000), CaptionEditing.freeSlot(list, 500, 10_000))
        assertEquals(CaptionEditing.Range(5000, 7000), CaptionEditing.freeSlot(list, 5000, 10_000))
        assertNull(CaptionEditing.freeSlot(list, 9900, 10_000))
    }

    @Test
    fun add_keepsListInTimeOrder() {
        val result = CaptionEditing.add(list, "n", "new words", CaptionEditing.Range(2000, 3000))

        assertEquals(listOf("a", "n", "b"), result.map { it.id })
        assertEquals(2, result[1].words.size)
    }

    @Test
    fun update_movesWordsWithTheNewTimes() {
        val result = CaptionEditing.update(list, "a", list[0].text, startMs = 1000, endMs = 3000)

        assertEquals(1000L, result[0].words.first().startMs)
        assertEquals(3000L, result[0].words.last().endMs)
    }

    @Test
    fun bounds_stopAtNeighboursAndVideoEnd() {
        assertEquals(CaptionEditing.Range(0, 3000), CaptionEditing.bounds(list, "a", 10_000))
        assertEquals(CaptionEditing.Range(2000, 10_000), CaptionEditing.bounds(list, "b", 10_000))
    }
}
