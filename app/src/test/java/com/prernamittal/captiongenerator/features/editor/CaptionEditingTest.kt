package com.prernamittal.captiongenerator.features.editor

import org.junit.Assert.assertTrue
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

    private fun wordy() = CaptionSegment(
        id = "w",
        text = "one two three",
        startMs = 1_000,
        endMs = 4_000,
        words = listOf(
            RecognizedWord("w0", "one", 1_000, 2_000),
            RecognizedWord("w1", "two", 2_000, 3_000),
            RecognizedWord("w2", "three", 3_000, 4_000)
        )
    )

    @Test
    fun setWordEmphasis_marksOnlyThatWord() {
        val result = CaptionEditing.setWordEmphasis(listOf(wordy()), "w", 1, true).single()
        assertEquals(listOf(false, true, false), result.words.map { it.emphasized })
    }

    @Test
    fun setWordEmphasis_survivesATextEditWithTheSameWordCount() {
        val marked = CaptionEditing.setWordEmphasis(listOf(wordy()), "w", 2, true)
        val edited = CaptionEditing.update(marked, "w", "one two tree", 1_000, 4_000).single()
        assertEquals(listOf(false, false, true), edited.words.map { it.emphasized })
        assertEquals("tree", edited.words[2].text)
    }

    @Test
    fun retimeWord_movingStartEarlierShortensThePreviousWord() {
        val result = CaptionEditing.retimeWord(listOf(wordy()), "w", 1, 1_600, 3_000).single()
        assertEquals(1_600L, result.words[0].endMs)
        assertEquals(1_600L, result.words[1].startMs)
        assertEquals(3_000L, result.words[2].startMs)
    }

    @Test
    fun retimeWord_movingEndLaterPushesTheNextWord() {
        val result = CaptionEditing.retimeWord(listOf(wordy()), "w", 1, 2_000, 3_500).single()
        assertEquals(3_500L, result.words[1].endMs)
        assertEquals(3_500L, result.words[2].startMs)
        assertEquals(4_000L, result.words[2].endMs)
    }

    @Test
    fun retimeWord_staysInsideTheCaptionAndLeavesRoomForOtherWords() {
        val result = CaptionEditing.retimeWord(listOf(wordy()), "w", 1, 0, 99_000).single()
        val min = CaptionEditing.MIN_WORD_MS
        assertEquals(1_000 + min, result.words[1].startMs)
        assertEquals(4_000 - min, result.words[1].endMs)
        result.words.forEach { assertTrue(it.endMs - it.startMs >= min) }
        assertEquals(1_000L, result.words.first().startMs)
        assertEquals(4_000L, result.words.last().endMs)
        result.words.zipWithNext { a, b -> assertTrue(a.endMs <= b.startMs) }
    }

    @Test
    fun split_keepsTheTranslationOnTheFirstHalfOnly() {
        val translated = wordy().copy(translation = "one two three in English")
        val parts = CaptionEditing.split(listOf(translated), "w", 2_500, "new")
        assertEquals("one two three in English", parts[0].translation)
        assertEquals(null, parts[1].translation)
    }

    @Test
    fun merge_joinsBothTranslations() {
        val first = wordy().copy(translation = "first")
        val second = wordy().copy(id = "x", startMs = 4_000, endMs = 5_000, words = emptyList(), text = "four", translation = "second")
        val merged = CaptionEditing.mergeWithNext(listOf(first, second), "w").single()
        assertEquals("first second", merged.translation)
    }
}
