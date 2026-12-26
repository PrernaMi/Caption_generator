package com.prernamittal.captiongenerator.media.rendering

import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleFormatsTest {

    private val captions = listOf(
        CaptionSegment(id = "a", text = "Hello there", startMs = 1_200, endMs = 2_750, translation = "Namaste"),
        CaptionSegment(id = "b", text = "Second line", startMs = 3_661_005, endMs = 3_662_000)
    )

    private fun ids(): () -> String {
        var next = 0
        return { "id${next++}" }
    }

    @Test
    fun srt_writesNumbersAndCommaTimes() {
        val srt = SubtitleFormats.write(SubtitleFormat.SRT, captions)
        assertEquals(
            "1\r\n00:00:01,200 --> 00:00:02,750\r\nHello there\r\n\r\n" +
                "2\r\n01:01:01,005 --> 01:01:02,000\r\nSecond line\r\n",
            srt
        )
    }

    @Test
    fun vtt_startsWithHeaderAndUsesDots() {
        val vtt = SubtitleFormats.write(SubtitleFormat.VTT, captions)
        assertTrue(vtt.startsWith("WEBVTT\n\n00:00:01.200 --> 00:00:02.750\nHello there\n"))
    }

    @Test
    fun txt_isOneCaptionPerLine() {
        assertEquals("Hello there\nSecond line\n", SubtitleFormats.write(SubtitleFormat.TXT, captions))
    }

    @Test
    fun offset_movesTimesBackAndNeverBelowZero() {
        val srt = SubtitleFormats.write(SubtitleFormat.SRT, captions.take(1), offsetMs = 2_000)
        assertTrue(srt.contains("00:00:00,000 --> 00:00:00,750"))
    }

    @Test
    fun useTranslation_fallsBackToOriginalText() {
        val txt = SubtitleFormats.write(SubtitleFormat.TXT, captions, useTranslation = true)
        assertEquals("Namaste\nSecond line\n", txt)
    }

    @Test
    fun parse_readsBackWhatSrtWrote() {
        val parsed = SubtitleFormats.parse(SubtitleFormats.write(SubtitleFormat.SRT, captions), ids())
        assertEquals(listOf("Hello there", "Second line"), parsed.map { it.text })
        assertEquals(listOf(1_200L, 3_661_005L), parsed.map { it.startMs })
        assertEquals(listOf(2_750L, 3_662_000L), parsed.map { it.endMs })
    }

    @Test
    fun parse_readsVttWithShortTimesTagsAndSettings() {
        val vtt = "\uFEFFWEBVTT\n\nNOTE made by hand\n\ncue-1\n00:01.500 --> 00:03.000 align:start\n<v Sam>Hi <b>all</b>\nsecond row\n\n" +
            "00:05.000 --> 00:04.000\nbackwards\n\n00:06.000 --> 00:07.000\n\n"
        val parsed = SubtitleFormats.parse(vtt, ids())
        assertEquals(1, parsed.size)
        assertEquals("Hi all second row", parsed[0].text)
        assertEquals(1_500L, parsed[0].startMs)
        assertEquals(3_000L, parsed[0].endMs)
    }

    @Test
    fun parse_returnsNothingForOtherText() {
        assertTrue(SubtitleFormats.parse("just some notes\nwith two lines", ids()).isEmpty())
    }

    @Test
    fun parse_sortsByStartTime() {
        val srt = "1\n00:00:05,000 --> 00:00:06,000\nlater\n\n2\n00:00:01,000 --> 00:00:02,000\nearlier\n"
        assertEquals(listOf("earlier", "later"), SubtitleFormats.parse(srt, ids()).map { it.text })
    }
}
