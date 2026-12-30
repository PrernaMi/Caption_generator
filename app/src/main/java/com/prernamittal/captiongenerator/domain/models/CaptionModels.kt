package com.prernamittal.captiongenerator.domain.models

data class RecognizedWord(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val confidence: Float = 1.0f,
    /** Drawn in the highlight colour and bold for the whole caption, not only while spoken. */
    val emphasized: Boolean = false
)

data class CaptionSegment(
    val id: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val words: List<RecognizedWord> = emptyList(),
    val speakerTag: String? = null,
    /** The caption in English, when the captions were translated. */
    val translation: String? = null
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
    /** Fill of the caption box. 0 = no box: a new project starts with bare text. */
    val backgroundColorHex: Long = 0L,
    val cornerRadiusDp: Float = 8f,
    val boxBorderColorHex: Long = 0L,
    /** Shape of the box: one of the shape keys in CaptionShapes. */
    val boxShape: String = "rounded",
    /** Colour of a hard copy of the box drawn under it, shifted down and right. 0 = none. */
    val boxShadowColorHex: Long = 0L,
    /** How the letters are decorated: one of the effect keys in CaptionShapes. */
    val textEffect: String = "none",
    val textEffectColorHex: Long = 0xFF000000,
    /** Turns the whole caption, in degrees. */
    val tiltDegrees: Float = 0f,
    val verticalPositionBias: Float = 0.85f,
    /** Sideways drag from the aligned position, as a fraction of the video width. */
    val horizontalOffsetFraction: Float = 0f,
    val isUppercase: Boolean = false,
    val maxLines: Int = 2,
    val textAlign: String = "center"
)

enum class AnimationType {
    // 0: None / Static
    NONE,

    // 1-10: KARAOKE & WORD-BY-WORD
    KARAOKE_HIGHLIGHT,
    KARAOKE_POP,
    KARAOKE_GLOW,
    KARAOKE_BOUNCE,
    KARAOKE_BOX,
    KARAOKE_UNDERLINE,
    KARAOKE_COLOR_SHIFT,
    KARAOKE_ZOOM_IN,
    KARAOKE_FLASH,
    KARAOKE_WAVE,

    // 11-20: POP & SCALE
    POP_IN,
    POP_HEAVY,
    ZOOM_IN,
    ZOOM_OUT,
    PULSE,
    RUBBER_BAND,
    JELLO_POP,
    TADA_POP,
    SQUASH_STRETCH,
    POP_ROTATING,

    // 21-30: BOUNCE & JUMP
    BOUNCE,
    BOUNCE_DOUBLE,
    DROP_BOUNCE,
    TRAMPOLINE,
    SPRING_BOUNCE,
    FLOAT_BOUNCE,
    PENDULUM_SWING,
    HEAD_BOB,
    VERTICAL_LEAP,
    GROUND_SLAM,

    // 31-40: SLIDE & MOTION
    SLIDE_UP,
    SLIDE_DOWN,
    SLIDE_LEFT,
    SLIDE_RIGHT,
    WIPE_RIGHT,
    DIAGONAL_SLIDE,
    SWAP_TRACK,
    SPLIT_OPEN,
    ROLL_IN,
    DRIFT_CINEMATIC,

    // 41-50: GLOW & FADE
    FADE_IN,
    NEON_PULSE,
    FLASH_STROBE,
    SHIMMER_SWEEP,
    COLOR_CYCLE,
    BREATHE,
    FIRE_GLOW,
    CYAN_ELECTRIC,
    FADE_SCALE,
    SMOKE_DISSOLVE,

    // 51-60: GLITCH, TECH & 3D
    TYPEWRITER,
    CYBER_CURSOR,
    RGB_GLITCH,
    FLIP_3D_X,
    FLIP_3D_Y,
    SHAKE_EARTHQUAKE,
    MATRIX_REVEAL,
    LETTER_EXPAND,
    SWING_3D
}

data class CaptionAnimation(
    val type: AnimationType = AnimationType.KARAOKE_HIGHLIGHT,
    val durationPerWordMs: Long = 200L,
    val activeScaleMultiplier: Float = 1.15f
)
