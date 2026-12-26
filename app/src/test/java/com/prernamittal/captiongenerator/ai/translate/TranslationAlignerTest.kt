package com.prernamittal.captiongenerator.ai.translate

import com.prernamittal.captiongenerator.ai.engine.WordTimestamp
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TranslationAlignerTest {

    private val captions = listOf(
        CaptionSegment(id = "a", text = "namaste dosto", startMs = 0, endMs = 1_000),
        CaptionSegment(id = "b", text = "kaise ho", startMs = 1_500, endMs = 2_500),
        CaptionSegment(id = "c", text = "chalo", startMs = 6_000, endMs = 7_000)
    )

    @Test
    fun wordsGoToTheCaptionOnScreenWhenTheyAreSpoken() {
        val words = listOf(
            WordTimestamp("Hello", 0, 400),
            WordTimestamp("friends", 400, 900),
            WordTimestamp("how", 1_600, 1_900),
            WordTimestamp("are", 1_900, 2_100),
            WordTimestamp("you", 2_100, 2_400)
        )
        val result = TranslationAligner.assign(captions, words)
        assertEquals("Hello friends", result[0].translation)
        assertEquals("how are you", result[1].translation)
        assertNull(result[2].translation)
    }

    @Test
    fun wordInAGapGoesToTheNearestCaption() {
        val result = TranslationAligner.assign(
            captions,
            listOf(WordTimestamp("late", 1_100, 1_200), WordTimestamp("early", 5_000, 5_400))
        )
        assertEquals("late", result[0].translation)
        assertEquals("early", result[2].translation)
    }

    @Test
    fun captionOrderAndTextAreKept() {
        val shuffled = listOf(captions[2], captions[0], captions[1])
        val result = TranslationAligner.assign(shuffled, listOf(WordTimestamp("go", 6_100, 6_300)))
        assertEquals(listOf("c", "a", "b"), result.map { it.id })
        assertEquals("chalo", result[0].text)
        assertEquals("go", result[0].translation)
    }

    @Test
    fun anOlderTranslationIsReplaced() {
        val old = captions.map { it.copy(translation = "old") }
        val result = TranslationAligner.assign(old, listOf(WordTimestamp("new", 100, 200)))
        assertEquals("new", result[0].translation)
        assertNull(result[1].translation)
    }

    @Test
    fun blankWordsAreSkipped() {
        val result = TranslationAligner.assign(captions, listOf(WordTimestamp("  ", 0, 100)))
        assertNull(result[0].translation)
    }
}
