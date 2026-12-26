package com.prernamittal.captiongenerator.ai.translate

import com.prernamittal.captiongenerator.ai.engine.WordTimestamp
import com.prernamittal.captiongenerator.domain.models.CaptionSegment

/**
 * Puts translated words onto the captions they belong to. The translation is recognized from the
 * same audio as the captions, so each translated word is given to the caption on screen when it
 * was spoken, or to the nearest caption when it falls in a gap.
 */
object TranslationAligner {

    fun assign(segments: List<CaptionSegment>, translated: List<WordTimestamp>): List<CaptionSegment> {
        if (segments.isEmpty()) return segments
        val sorted = segments.sortedBy { it.startMs }
        val texts = Array(sorted.size) { StringBuilder() }

        for (word in translated) {
            val text = word.word.trim()
            if (text.isEmpty()) continue
            val middle = (word.startMs + word.endMs) / 2
            val index = sorted.indices.minByOrNull { distance(sorted[it], middle) } ?: continue
            if (texts[index].isNotEmpty()) texts[index].append(' ')
            texts[index].append(text)
        }

        val byId = sorted.mapIndexed { index, segment ->
            segment.id to texts[index].toString().ifBlank { null }
        }.toMap()
        return segments.map { it.copy(translation = byId[it.id]) }
    }

    /** 0 inside the caption, otherwise how far outside it the moment is. */
    private fun distance(segment: CaptionSegment, timeMs: Long): Long = when {
        timeMs < segment.startMs -> segment.startMs - timeMs
        timeMs > segment.endMs -> timeMs - segment.endMs
        else -> 0L
    }
}
