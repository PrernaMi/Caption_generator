package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.RecognizedWord

/**
 * Caption list edits. Captions stay sorted by start time and never overlap each other because of
 * an edit made here.
 */
object CaptionEditing {
    const val MIN_DURATION_MS = 200L
    const val NEW_CAPTION_MS = 2000L

    data class Range(val startMs: Long, val endMs: Long)

    /** Keeps each word's timing when the word count is unchanged, otherwise shares out the time. */
    fun retimedWords(segment: CaptionSegment, newText: String): List<RecognizedWord> {
        val texts = tokens(newText)
        if (texts.size == segment.words.size) {
            return segment.words.zip(texts) { word, text -> word.copy(text = text) }
        }
        return evenWords(segment.id, texts, segment.startMs, segment.endMs)
    }

    /** The times a caption may occupy without running into its neighbours or past the video. */
    fun bounds(segments: List<CaptionSegment>, id: String, videoDurationMs: Long): Range {
        val sorted = segments.sortedBy { it.startMs }
        val index = sorted.indexOfFirst { it.id == id }
        if (index < 0) return Range(0, videoDurationMs)
        val current = sorted[index]
        // Never tighter than where the caption already is
        val low = minOf(sorted.getOrNull(index - 1)?.endMs ?: 0L, current.startMs)
        val high = maxOf(sorted.getOrNull(index + 1)?.startMs ?: videoDurationMs, current.endMs)
        return Range(low, high)
    }

    fun update(
        segments: List<CaptionSegment>,
        id: String,
        text: String,
        startMs: Long,
        endMs: Long
    ): List<CaptionSegment> = segments.map { segment ->
        if (segment.id != id) return@map segment
        val edited = if (text == segment.text) segment else {
            segment.copy(text = text, words = retimedWords(segment, text))
        }
        retime(edited, startMs, endMs)
    }.sortedBy { it.startMs }

    fun delete(segments: List<CaptionSegment>, id: String): List<CaptionSegment> =
        segments.filterNot { it.id == id }

    /** Where a new caption starting at [positionMs] would go, or null when that spot is taken. */
    fun freeSlot(segments: List<CaptionSegment>, positionMs: Long, videoDurationMs: Long): Range? {
        val covering = segments.filter { positionMs >= it.startMs && positionMs < it.endMs }
        val start = covering.maxOfOrNull { it.endMs } ?: positionMs.coerceAtLeast(0)
        val nextStart = segments.filter { it.startMs >= start }.minOfOrNull { it.startMs }
        val limit = minOf(nextStart ?: videoDurationMs, videoDurationMs)
        if (limit - start < MIN_DURATION_MS) return null
        return Range(start, minOf(start + NEW_CAPTION_MS, limit))
    }

    fun add(segments: List<CaptionSegment>, id: String, text: String, range: Range): List<CaptionSegment> {
        val added = CaptionSegment(
            id = id,
            text = text,
            startMs = range.startMs,
            endMs = range.endMs,
            words = evenWords(id, tokens(text), range.startMs, range.endMs)
        )
        return (segments + added).sortedBy { it.startMs }
    }

    /**
     * Cuts one caption in two, at the word being spoken at [positionMs] when that falls inside the
     * caption and at the middle word otherwise. Captions with a single word cannot be split.
     */
    fun split(segments: List<CaptionSegment>, id: String, positionMs: Long, newId: String): List<CaptionSegment> {
        val segment = segments.firstOrNull { it.id == id } ?: return segments
        val words = alignedWords(segment)
        if (words.size < 2) return segments

        val atPosition = if (positionMs > segment.startMs && positionMs < segment.endMs) {
            words.count { (it.startMs + it.endMs) / 2 < positionMs }
        } else {
            words.size / 2
        }
        val cut = atPosition.coerceIn(1, words.size - 1)
        val left = words.take(cut)
        val right = words.drop(cut)
        val cutMs = right.first().startMs.coerceIn(segment.startMs + 1, segment.endMs - 1)

        val first = segment.copy(text = left.joinToString(" ") { it.text }, words = left, endMs = cutMs)
        val second = segment.copy(
            id = newId,
            text = right.joinToString(" ") { it.text },
            words = right,
            startMs = cutMs
        )
        return segments.flatMap { if (it.id == id) listOf(first, second) else listOf(it) }
    }

    /** Joins a caption with the one after it. */
    fun mergeWithNext(segments: List<CaptionSegment>, id: String): List<CaptionSegment> {
        val sorted = segments.sortedBy { it.startMs }
        val index = sorted.indexOfFirst { it.id == id }
        if (index < 0 || index == sorted.lastIndex) return segments
        val first = sorted[index]
        val second = sorted[index + 1]
        val merged = first.copy(
            text = "${first.text} ${second.text}".trim(),
            words = alignedWords(first) + alignedWords(second),
            endMs = maxOf(first.endMs, second.endMs)
        )
        return sorted.filterNot { it.id == second.id }.map { if (it.id == first.id) merged else it }
    }

    /** Moves the words along with the caption, keeping their relative timing. */
    private fun retime(segment: CaptionSegment, startMs: Long, endMs: Long): CaptionSegment {
        if (startMs == segment.startMs && endMs == segment.endMs) return segment
        val oldLength = (segment.endMs - segment.startMs).coerceAtLeast(1)
        val newLength = endMs - startMs
        fun moved(time: Long) = (startMs + (time - segment.startMs) * newLength / oldLength).coerceIn(startMs, endMs)
        return segment.copy(
            startMs = startMs,
            endMs = endMs,
            words = segment.words.map { it.copy(startMs = moved(it.startMs), endMs = moved(it.endMs)) }
        )
    }

    private fun alignedWords(segment: CaptionSegment): List<RecognizedWord> {
        val texts = tokens(segment.text)
        return if (segment.words.size == texts.size) segment.words
        else evenWords(segment.id, texts, segment.startMs, segment.endMs)
    }

    private fun tokens(text: String) = text.split(Regex("\\s+")).filter { it.isNotBlank() }

    private fun evenWords(id: String, texts: List<String>, startMs: Long, endMs: Long): List<RecognizedWord> {
        if (texts.isEmpty()) return emptyList()
        val perWord = (endMs - startMs).coerceAtLeast(1) / texts.size
        return texts.mapIndexed { index, text ->
            val start = startMs + index * perWord
            val end = if (index == texts.lastIndex) endMs else start + perWord
            RecognizedWord(id = "${id}_$index", text = text, startMs = start, endMs = end)
        }
    }
}
