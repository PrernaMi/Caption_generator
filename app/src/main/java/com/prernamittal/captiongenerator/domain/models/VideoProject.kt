package com.prernamittal.captiongenerator.domain.models

import java.util.UUID

enum class ProjectStatus {
    DRAFT,
    TRANSCRIBING,
    READY_FOR_EDITING,
    EXPORTING,
    COMPLETED,
    ERROR
}

/** Shape of the exported picture. [ORIGINAL] keeps the shape of the video. */
enum class CanvasRatio(val label: String, val width: Int, val height: Int) {
    ORIGINAL("Original", 0, 0),
    PORTRAIT_9_16("9:16", 9, 16),
    LANDSCAPE_16_9("16:9", 16, 9),
    SQUARE("1:1", 1, 1),
    PORTRAIT_4_5("4:5", 4, 5);

    /** Width divided by height, given the shape of the video itself. */
    fun aspect(videoAspect: Float): Float = if (this == ORIGINAL) videoAspect else width.toFloat() / height
}

/** Which text a caption shows once the captions have been translated. */
enum class CaptionLanguageMode(val label: String) {
    ORIGINAL("Original"),
    TRANSLATION("English"),
    BOTH("Both")
}

/** A sound file added to the project. [uri] points to the app's own copy of it. */
data class AudioTrack(
    val uri: String,
    val name: String,
    val volume: Float = 1f
)

data class ProjectAudio(
    /** Loudness of the video's own sound, 0 to 1. At 0 the sound is left out of the export. */
    val originalVolume: Float = 1f,
    /** Plays once from the start of the video. Captions are regenerated from it when present. */
    val voiceOver: AudioTrack? = null,
    /** Repeats for as long as the video lasts. */
    val music: AudioTrack? = null
)

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val sourceVideoUri: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val modifiedAtEpochMs: Long = System.currentTimeMillis(),
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val selectedLanguageCode: String = "en",
    val selectedModelId: String? = null,
    val segments: List<CaptionSegment> = emptyList(),
    val style: CaptionStyle = CaptionStyle(),
    val animation: CaptionAnimation = CaptionAnimation(),
    val status: ProjectStatus = ProjectStatus.DRAFT,
    val canvasRatio: CanvasRatio = CanvasRatio.ORIGINAL,
    /** When the canvas is another shape than the video: fill it and crop, or fit with bars. */
    val fillCanvas: Boolean = false,
    val trimStartMs: Long = 0L,
    /** 0 means the video plays to its end. */
    val trimEndMs: Long = 0L,
    val audio: ProjectAudio = ProjectAudio(),
    val captionLanguageMode: CaptionLanguageMode = CaptionLanguageMode.ORIGINAL
) {
    val isTrimmed: Boolean get() = trimStartMs > 0L || trimEndMs > 0L

    /** End of the kept part, for a video that is [fullDurationMs] long. */
    fun trimEndOr(fullDurationMs: Long): Long =
        if (trimEndMs in 1 until fullDurationMs) trimEndMs else fullDurationMs

    val hasTranslation: Boolean get() = segments.any { !it.translation.isNullOrBlank() }
}
