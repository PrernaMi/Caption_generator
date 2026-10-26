package com.example.offlinecaption.domain.models

data class RecognizedWord(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val confidence: Float = 1.0f
)

data class CaptionSegment(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val words: List<RecognizedWord> = emptyList(),
    val speakerTag: String? = null
)

data class CaptionStyle(
    val fontName: String = "Inter",
    val fontSizeSp: Float = 22f,
    val primaryColorHex: Long = 0xFFFFFFFF,
    val highlightColorHex: Long = 0xFF00E5FF,
    val strokeColorHex: Long = 0xFF000000,
    val strokeWidthDp: Float = 2.5f,
    val shadowColorHex: Long = 0xAA000000,
    val shadowRadiusDp: Float = 4f,
    val backgroundColorHex: Long = 0x66000000,
    val cornerRadiusDp: Float = 8f,
    val verticalPositionBias: Float = 0.85f,
    val isUppercase: Boolean = false,
    val maxLines: Int = 2
)

enum class AnimationType {
    NONE,
    KARAOKE_HIGHLIGHT,
    POP_IN,
    FADE_IN,
    TYPEWRITER,
    BOUNCE
}

data class CaptionAnimation(
    val type: AnimationType = AnimationType.KARAOKE_HIGHLIGHT,
    val durationPerWordMs: Long = 200L,
    val activeScaleMultiplier: Float = 1.15f
)
