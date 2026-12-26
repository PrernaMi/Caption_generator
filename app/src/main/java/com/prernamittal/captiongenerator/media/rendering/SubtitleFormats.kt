package com.prernamittal.captiongenerator.media.rendering

import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import java.util.Locale

/** A file type captions can be saved as. */
enum class SubtitleFormat(val label: String, val extension: String, val mimeType: String) {
    SRT("SRT subtitles (.srt)", "srt", "application/x-subrip"),
    VTT("WebVTT subtitles (.vtt)", "vtt", "text/vtt"),
    TXT("Plain text (.txt)", "txt", "text/plain")
}

/** Writes captions as subtitle files and reads SubRip (.srt) and WebVTT (.vtt) files back. */
object SubtitleFormats {

    /**
     * @param offsetMs taken off every time, for a video whose start was trimmed away
     * @param useTranslation write the English translation where a caption has one
     */
    fun write(
        format: SubtitleFormat,
        segments: List<CaptionSegment>,
        offsetMs: Long = 0L,
        useTranslation: Boolean = false
    ): String {
        fun text(segment: CaptionSegment) =
            if (useTranslation) segment.translation?.takeIf { it.isNotBlank() } ?: segment.text else segment.text
        fun start(segment: CaptionSegment) = (segment.startMs - offsetMs).coerceAtLeast(0L)
        fun end(segment: CaptionSegment) = (segment.endMs - offsetMs).coerceAtLeast(0L)

        return when (format) {
            // SubRip: number, "start --> end", text and a blank line for every caption
            SubtitleFormat.SRT -> segments.mapIndexed { index, segment ->
                "${index + 1}\r\n${time(start(segment), ',')} --> ${time(end(segment), ',')}\r\n${text(segment)}\r\n"
            }.joinToString("\r\n")

            SubtitleFormat.VTT -> "WEBVTT\n\n" + segments.joinToString("\n") { segment ->
                "${time(start(segment), '.')} --> ${time(end(segment), '.')}\n${text(segment)}\n"
            }

            SubtitleFormat.TXT -> segments.joinToString("\n") { text(it) } + "\n"
        }
    }

    private fun time(ms: Long, separator: Char): String {
        val seconds = ms / 1000
        return String.format(
            Locale.US, "%02d:%02d:%02d%c%03d",
            seconds / 3600, (seconds % 3600) / 60, seconds % 60, separator, ms % 1000
        )
    }

    /**
     * Reads the captions of an .srt or .vtt file. Formatting tags are removed, and cues that
     * are empty or end before they start are left out. Returns an empty list for any other text.
     */
    fun parse(content: String, newId: () -> String): List<CaptionSegment> {
        val lines = content.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val result = ArrayList<CaptionSegment>()
        var index = 0
        while (index < lines.size) {
            val timing = TIMING.find(lines[index])
            index++
            if (timing == null) continue

            val text = StringBuilder()
            while (index < lines.size && lines[index].isNotBlank()) {
                if (text.isNotEmpty()) text.append(' ')
                text.append(lines[index].trim())
                index++
            }
            val startMs = toMs(timing.groupValues[1])
            val endMs = toMs(timing.groupValues[2])
            val clean = text.toString().replace(TAG, "").replace(WHITESPACE, " ").trim()
            if (clean.isNotEmpty() && endMs > startMs) {
                result += CaptionSegment(id = newId(), text = clean, startMs = startMs, endMs = endMs)
            }
        }
        return result.sortedBy { it.startMs }
    }

    /** "01:02:03,450", "02:03.450" and "02:03" style times, in milliseconds. */
    private fun toMs(time: String): Long {
        val parts = time.trim().replace(',', '.').split(':')
        val seconds = parts.last().toDoubleOrNull() ?: 0.0
        val minutes = parts.getOrNull(parts.size - 2)?.toLongOrNull() ?: 0L
        val hours = parts.getOrNull(parts.size - 3)?.toLongOrNull() ?: 0L
        return hours * 3_600_000 + minutes * 60_000 + Math.round(seconds * 1000)
    }

    private val TIMING = Regex("""((?:\d+:)?\d+:\d+(?:[.,]\d+)?)\s*-->\s*((?:\d+:)?\d+:\d+(?:[.,]\d+)?)""")
    private val TAG = Regex("<[^>]*>|\\{\\\\[^}]*\\}")
    private val WHITESPACE = Regex("\\s+")
}
