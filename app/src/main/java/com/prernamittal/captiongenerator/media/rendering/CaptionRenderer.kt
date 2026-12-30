package com.prernamittal.captiongenerator.media.rendering

import android.content.Context
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.text.style.MetricAffectingSpan
import androidx.core.content.res.ResourcesCompat
import com.prernamittal.captiongenerator.domain.models.AnimationType
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.CaptionLanguageMode
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.features.editor.FontItem
import com.prernamittal.captiongenerator.features.editor.fontsList
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws the caption for a moment of the video. The editor preview and the video export both call
 * this, so what is shown while editing is what gets saved.
 *
 * Everything is laid out in design units, where the shorter side of the video is [DESIGN_SHORT_SIDE]
 * wide, and then scaled to the target. That keeps captions the same relative size on any surface.
 */
class CaptionRenderer(private val context: Context) {

    private val typefaces = HashMap<Int, Typeface>()
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val boxPath = Path()

    /** While set, every letter is drawn in this colour: used for the outline and shadow copies. */
    private var colorOverride: Int? = null

    private class Prepared(
        val segment: CaptionSegment,
        val layout: StaticLayout,
        /** Box position in design units, before any animation. */
        val box: RectF
    )

    /** Where the caption box currently is, in target pixels. Used to hit-test dragging. */
    fun bounds(project: VideoProject, positionMs: Long, width: Float, height: Float): RectF? {
        val scale = min(width, height) / DESIGN_SHORT_SIDE
        val box = prepare(project, positionMs, width / scale, height / scale)?.box ?: return null
        return RectF(box.left * scale, box.top * scale, box.right * scale, box.bottom * scale)
    }

    fun draw(
        canvas: Canvas,
        width: Float,
        height: Float,
        project: VideoProject,
        positionMs: Long,
        dragging: Boolean = false
    ) {
        if (width <= 0f || height <= 0f) return
        val scale = min(width, height) / DESIGN_SHORT_SIDE
        val prepared = prepare(project, positionMs, width / scale, height / scale) ?: return
        canvas.save()
        canvas.scale(scale, scale)
        drawPrepared(canvas, prepared, project, positionMs, dragging)
        canvas.restore()
    }

    /**
     * Draws one caption in [style] in the middle of a [width] by [height] area, as large as fits.
     * Used for the style tiles in the editor, so a tile shows exactly what the style does.
     */
    fun drawSample(canvas: Canvas, width: Float, height: Float, style: CaptionStyle, text: String) {
        if (width <= 0f || height <= 0f) return
        val project = VideoProject(
            name = "",
            sourceVideoUri = "",
            segments = listOf(CaptionSegment(id = "sample", text = text, startMs = 0L, endMs = 1000L)),
            style = style.copy(horizontalOffsetFraction = 0f, textAlign = "center", fontSizeSp = 22f),
            animation = CaptionAnimation(type = AnimationType.NONE)
        )
        val prepared = prepare(project, 0L, DESIGN_SHORT_SIDE, DESIGN_SHORT_SIDE) ?: return
        val box = prepared.box
        val fit = min(width * SAMPLE_WIDTH / box.width(), height * SAMPLE_HEIGHT / box.height())
        canvas.save()
        canvas.translate(width / 2, height / 2)
        canvas.scale(fit, fit)
        canvas.translate(-box.centerX(), -box.centerY())
        drawPrepared(canvas, prepared, project, 0L, dragging = false)
        canvas.restore()
    }

    /** Draws [prepared] on a canvas that is already in design units. */
    private fun drawPrepared(canvas: Canvas, prepared: Prepared, project: VideoProject, positionMs: Long, dragging: Boolean) {
        val style = project.style
        val box = prepared.box
        canvas.save()

        // Phrase animations move the whole box; karaoke styles animate single words instead
        val animation = project.animation.type
        val motion = if (animation.isKaraoke) Motion() else motionFor(animation, progressIn(prepared.segment, positionMs))
        applyMotion(canvas, motion, box)
        if (style.tiltDegrees != 0f) canvas.rotate(style.tiltDegrees, box.centerX(), box.centerY())
        val layer = if (motion.alpha < 1f) {
            canvas.saveLayerAlpha(
                box.left - LAYER_BLEED, box.top - LAYER_BLEED, box.right + LAYER_BLEED, box.bottom + LAYER_BLEED,
                (motion.alpha * 255).toInt().coerceIn(0, 255)
            )
        } else {
            null
        }

        drawBox(canvas, style, box, prepared.layout, dragging)

        // Outlines, shadows and glows reach a little outside the box
        canvas.clipRect(box.left - EFFECT_BLEED, box.top - EFFECT_BLEED, box.right + EFFECT_BLEED, box.bottom + EFFECT_BLEED)
        canvas.translate(box.left + BOX_PADDING_X, box.top + BOX_PADDING_Y)
        drawText(canvas, prepared.layout, style)

        if (layer != null) canvas.restoreToCount(layer)
        canvas.restore()
    }

    private fun drawBox(canvas: Canvas, style: CaptionStyle, box: RectF, layout: StaticLayout, dragging: Boolean) {
        val shape = style.boxShape
        val radius = style.cornerRadiusDp
        val hasFill = style.backgroundColorHex and ALPHA_MASK != 0L
        val hasBorder = style.boxBorderColorHex and ALPHA_MASK != 0L
        val hasShadow = style.boxShadowColorHex and ALPHA_MASK != 0L
        val accent = CaptionShapes.isAccent(shape)

        if (shape == CaptionShapes.MARKER) {
            markerBars(box, layout, boxPath)
        } else {
            CaptionShapes.outline(if (accent) CaptionShapes.ROUNDED else shape, box, radius, boxPath)
        }
        val softness = CaptionShapes.cornerSoftness(shape)
        shapePaint.pathEffect = if (softness > 0f) CornerPathEffect(softness) else null
        shapePaint.strokeJoin = Paint.Join.ROUND
        shapePaint.strokeCap = Paint.Cap.ROUND
        val outlined = hasBorder && !accent && shape != CaptionShapes.MARKER

        if (hasShadow && (hasFill || outlined)) {
            shapePaint.style = Paint.Style.FILL
            shapePaint.color = style.boxShadowColorHex.toInt()
            canvas.save()
            canvas.translate(BOX_SHADOW_OFFSET, BOX_SHADOW_OFFSET)
            canvas.drawPath(boxPath, shapePaint)
            canvas.restore()
        }
        if (hasFill) {
            shapePaint.style = Paint.Style.FILL
            shapePaint.color = style.backgroundColorHex.toInt()
            canvas.drawPath(boxPath, shapePaint)
        }
        if (outlined) {
            shapePaint.style = Paint.Style.STROKE
            shapePaint.strokeWidth = BORDER_WIDTH
            shapePaint.color = style.boxBorderColorHex.toInt()
            if (shape == CaptionShapes.ROUNDED) {
                // Kept inside the box, so a plain box is exactly as large as before
                val inset = BORDER_WIDTH / 2
                canvas.drawRoundRect(
                    RectF(box.left + inset, box.top + inset, box.right - inset, box.bottom - inset),
                    radius, radius, shapePaint
                )
            } else {
                canvas.drawPath(boxPath, shapePaint)
            }
        }
        shapePaint.pathEffect = null

        if (accent) {
            shapePaint.color = if (hasBorder) style.boxBorderColorHex.toInt() else style.highlightColorHex.toInt()
            val left = box.left + BOX_PADDING_X
            val right = box.right - BOX_PADDING_X
            when (shape) {
                CaptionShapes.UNDERLINE -> {
                    shapePaint.style = Paint.Style.FILL
                    canvas.drawRoundRect(left, box.bottom - 4.6f, right, box.bottom - 1.6f, 1.5f, 1.5f, shapePaint)
                }
                CaptionShapes.SQUIGGLE -> {
                    shapePaint.style = Paint.Style.STROKE
                    shapePaint.strokeWidth = 1.9f
                    CaptionShapes.squiggle(left, right, box.bottom - 3f, boxPath)
                    canvas.drawPath(boxPath, shapePaint)
                }
                else -> {
                    shapePaint.style = Paint.Style.STROKE
                    shapePaint.strokeWidth = 2.2f
                    CaptionShapes.brackets(box, boxPath)
                    canvas.drawPath(boxPath, shapePaint)
                }
            }
        }

        if (dragging) {
            shapePaint.style = Paint.Style.STROKE
            shapePaint.strokeWidth = BORDER_WIDTH
            shapePaint.color = DRAG_COLOR
            val inset = BORDER_WIDTH / 2
            canvas.drawRoundRect(
                RectF(box.left + inset, box.top + inset, box.right - inset, box.bottom - inset),
                radius, radius, shapePaint
            )
        }
    }

    /** A leaning highlighter bar behind each line of [layout]. */
    private fun markerBars(box: RectF, layout: StaticLayout, path: Path) {
        path.rewind()
        val originX = box.left + BOX_PADDING_X
        val originY = box.top + BOX_PADDING_Y
        for (line in 0 until layout.lineCount) {
            if (layout.getLineEnd(line) <= layout.getLineStart(line)) continue
            val left = originX + layout.getLineLeft(line) - MARKER_PAD_X
            val right = originX + layout.getLineRight(line) + MARKER_PAD_X
            val baseline = originY + layout.getLineBaseline(line)
            val top = baseline + layout.getLineAscent(line) - MARKER_PAD_Y
            // The line's own descent also holds the space between lines
            val bottom = baseline + min(layout.getLineDescent(line).toFloat(), layout.paint.descent()) + MARKER_PAD_Y
            path.moveTo(left + MARKER_LEAN, top)
            path.lineTo(right + MARKER_LEAN, top)
            path.lineTo(right - MARKER_LEAN, bottom)
            path.lineTo(left - MARKER_LEAN, bottom)
            path.close()
        }
    }

    /** Draws the text, first the copies that make up the outline, shadow or glow, then the letters. */
    private fun drawText(canvas: Canvas, layout: StaticLayout, style: CaptionStyle) {
        val paint = layout.paint
        val effectColor = style.textEffectColorHex.toInt()

        fun copy(dx: Float, dy: Float, stroke: Float) {
            colorOverride = effectColor
            val color = paint.color
            paint.color = effectColor
            if (stroke > 0f) {
                paint.style = Paint.Style.FILL_AND_STROKE
                paint.strokeWidth = stroke
                paint.strokeJoin = Paint.Join.ROUND
            }
            canvas.save()
            canvas.translate(dx, dy)
            layout.draw(canvas)
            canvas.restore()
            paint.style = Paint.Style.FILL
            paint.strokeWidth = 0f
            paint.color = color
            colorOverride = null
        }

        when (style.textEffect) {
            CaptionShapes.EFFECT_OUTLINE -> copy(0f, 0f, OUTLINE_WIDTH)
            CaptionShapes.EFFECT_SHADOW -> copy(TEXT_SHADOW_OFFSET, TEXT_SHADOW_OFFSET, 0f)
            CaptionShapes.EFFECT_POP -> {
                copy(POP_OFFSET, POP_OFFSET, OUTLINE_WIDTH)
                copy(0f, 0f, OUTLINE_WIDTH)
            }
            CaptionShapes.EFFECT_DEPTH -> for (step in DEPTH_STEPS downTo 1) copy(step * DEPTH_STEP, step * DEPTH_STEP, 0f)
            CaptionShapes.EFFECT_GLOW -> {
                paint.setShadowLayer(GLOW_RADIUS, 0f, 0f, effectColor)
                layout.draw(canvas)
            }
        }
        layout.draw(canvas)
        paint.clearShadowLayer()
    }

    /** The caption on screen at [positionMs], if any: it leaves shortly after its speech ends. */
    private fun segmentAt(project: VideoProject, positionMs: Long): CaptionSegment? =
        project.segments.lastOrNull { it.startMs <= positionMs }
            ?.takeIf { positionMs <= it.endMs + HOLD_MS }

    private fun progressIn(segment: CaptionSegment, positionMs: Long): Float {
        val duration = (segment.endMs - segment.startMs).coerceAtLeast(1)
        return ((positionMs - segment.startMs).toFloat() / duration).coerceIn(0f, 1f)
    }

    private fun prepare(project: VideoProject, positionMs: Long, width: Float, height: Float): Prepared? {
        val spoken = segmentAt(project, positionMs) ?: return null
        val translation = spoken.translation?.takeIf { it.isNotBlank() }
        val mode = if (translation == null) CaptionLanguageMode.ORIGINAL else project.captionLanguageMode
        // The translation has no word timings of its own: its words share the caption's time evenly
        val segment = if (mode == CaptionLanguageMode.TRANSLATION && translation != null) {
            spoken.copy(text = translation, words = emptyList())
        } else {
            spoken
        }
        val style = project.style
        val font = fontsList.firstOrNull { it.key.equals(style.fontName, ignoreCase = true) } ?: fontsList.first()
        val animation = project.animation.type
        val words = wordsOf(segment)
        val progress = progressIn(segment, positionMs)

        textPaint.reset()
        textPaint.flags = Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG
        textPaint.typeface = typefaceOf(font)
        textPaint.textSize = style.fontSizeSp

        val text: CharSequence
        if (animation.isKaraoke && words.isNotEmpty()) {
            textPaint.color = style.primaryColorHex.toInt()
            text = karaokeText(project, words, positionMs)
        } else {
            textPaint.color = phraseColor(animation, progress, style.primaryColorHex.toInt())
            textPaint.letterSpacing = letterSpacing(animation, progress) / style.fontSizeSp
            val base = if (style.isUppercase) segment.text.uppercase() else segment.text
            text = emphasized(phraseText(animation, progress, base), words, style.highlightColorHex.toInt())
        }
        val shown: CharSequence = if (mode == CaptionLanguageMode.BOTH && translation != null) {
            SpannableStringBuilder(text).apply {
                append('\n')
                val start = length
                append(if (style.isUppercase) translation.uppercase() else translation)
                setSpan(SecondLine(style.primaryColorHex.toInt()), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        } else {
            text
        }

        val maxTextWidth = (width - 2 * (SIDE_MARGIN + BOX_PADDING_X)).toInt().coerceAtLeast(1)
        val textWidth = ceil(Layout.getDesiredWidth(shown, textPaint)).toInt().coerceIn(1, maxTextWidth)
        val alignment = when (style.textAlign.lowercase()) {
            "left" -> Layout.Alignment.ALIGN_NORMAL
            "right" -> Layout.Alignment.ALIGN_OPPOSITE
            else -> Layout.Alignment.ALIGN_CENTER
        }
        val metrics = textPaint.fontMetrics
        val extraLine = (style.fontSizeSp * LINE_HEIGHT - (metrics.descent - metrics.ascent)).coerceAtLeast(0f)
        val layout = StaticLayout.Builder.obtain(shown, 0, shown.length, TextPaint(textPaint), textWidth)
            .setAlignment(alignment)
            .setLineSpacing(extraLine, 1f)
            // Font headroom above the first line made the text sit low in its box
            .setIncludePad(false)
            .build()

        val boxWidth = textWidth + 2 * BOX_PADDING_X
        // The extra line spacing is also added under the last line, which pushed the text up
        val trailingSpace = (extraLine + 0.5f).toInt()
        val boxHeight = layout.height - trailingSpace + 2 * BOX_PADDING_Y
        val anchoredLeft = when (style.textAlign.lowercase()) {
            "left" -> SIDE_MARGIN
            "right" -> width - SIDE_MARGIN - boxWidth
            else -> (width - boxWidth) / 2
        }
        val left = anchoredLeft + style.horizontalOffsetFraction * width
        val bottom = height - BOTTOM_MARGIN + (style.verticalPositionBias - DEFAULT_BIAS) * height
        return Prepared(segment, layout, RectF(left, bottom - boxHeight, left + boxWidth, bottom))
    }

    private fun typefaceOf(font: FontItem): Typeface = typefaces.getOrPut(font.fontRes) {
        ResourcesCompat.getFont(context, font.fontRes) ?: Typeface.DEFAULT
    }

    private fun wordsOf(segment: CaptionSegment): List<RecognizedWord> {
        if (segment.words.isNotEmpty()) return segment.words
        val split = segment.text.split(WHITESPACE).filter { it.isNotBlank() }
        if (split.isEmpty()) return emptyList()
        val perWord = (segment.endMs - segment.startMs).coerceAtLeast(1) / split.size
        return split.mapIndexed { index, word ->
            val start = segment.startMs + index * perWord
            val end = if (index == split.lastIndex) segment.endMs else start + perWord
            RecognizedWord(id = "${segment.id}_$index", text = word, startMs = start, endMs = end)
        }
    }

    // ---------------------------------------------------------------- karaoke (per word)

    private inner class WordStyle(
        private val color: Int,
        private val background: Int,
        private val underline: Boolean,
        private val shadowColor: Int,
        private val shadowRadius: Float
    ) : CharacterStyle() {
        override fun updateDrawState(paint: TextPaint) {
            paint.isUnderlineText = underline
            val override = colorOverride
            if (override != null) {
                paint.color = override
                return
            }
            paint.color = color
            paint.bgColor = background
            if (shadowRadius > 0f) paint.setShadowLayer(shadowRadius, 0f, 0f, shadowColor)
        }
    }

    private class WordShape(
        private val sizeScale: Float,
        private val bold: Boolean,
        private val baselineShift: Float
    ) : MetricAffectingSpan() {
        override fun updateDrawState(paint: TextPaint) = apply(paint)
        override fun updateMeasureState(paint: TextPaint) = apply(paint)

        private fun apply(paint: TextPaint) {
            paint.textSize = paint.textSize * sizeScale
            paint.isFakeBoldText = bold
            paint.baselineShift += ceil(paint.ascent() * baselineShift).toInt()
        }
    }

    /** The smaller second line of a caption that shows both languages. */
    private inner class SecondLine(private val color: Int) : MetricAffectingSpan() {
        override fun updateDrawState(paint: TextPaint) = apply(paint)
        override fun updateMeasureState(paint: TextPaint) = apply(paint)

        private fun apply(paint: TextPaint) {
            paint.textSize = paint.textSize * SECOND_LINE_SCALE
            paint.color = colorOverride ?: color
            paint.letterSpacing = 0f
        }
    }

    /**
     * Colours the emphasized words of a caption that is not animated word by word. [text] may be
     * only the start of the caption while it is being revealed, so words are matched by position.
     */
    private fun emphasized(text: CharSequence, words: List<RecognizedWord>, highlight: Int): CharSequence {
        if (words.none { it.emphasized }) return text
        val result = SpannableStringBuilder(text)
        var index = 0
        var position = 0
        while (position < text.length && index < words.size) {
            while (position < text.length && text[position].isWhitespace()) position++
            val start = position
            while (position < text.length && !text[position].isWhitespace()) position++
            if (position > start && words[index].emphasized) {
                result.setSpan(WordStyle(highlight, Color.TRANSPARENT, false, 0, 0f), start, position, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                result.setSpan(WordShape(1f, true, 0f), start, position, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            index++
        }
        return result
    }

    private fun karaokeText(project: VideoProject, words: List<RecognizedWord>, positionMs: Long): CharSequence {
        val style = project.style
        val type = project.animation.type
        val primary = style.primaryColorHex.toInt()
        val highlight = style.highlightColorHex.toInt()
        val result = SpannableStringBuilder()

        words.forEachIndexed { index, word ->
            val active = positionMs in word.startMs..word.endMs
            val color = when {
                !active -> if (word.emphasized) highlight else primary
                type == AnimationType.KARAOKE_COLOR_SHIFT ->
                    Color.HSVToColor(floatArrayOf((positionMs / 5L) % 360f, 1f, 1f))
                type == AnimationType.KARAOKE_FLASH -> Color.WHITE
                type == AnimationType.KARAOKE_GLOW -> GLOW_YELLOW
                else -> highlight
            }
            val sizeScale = when {
                !active -> 1.0f
                type == AnimationType.KARAOKE_POP -> 1.18f
                type == AnimationType.KARAOKE_ZOOM_IN -> 1.24f
                type == AnimationType.KARAOKE_GLOW -> 1.10f
                else -> 1.05f
            }
            val background = if (active && type == AnimationType.KARAOKE_BOX) {
                (highlight and 0x00FFFFFF) or (0x59 shl 24)
            } else {
                Color.TRANSPARENT
            }
            val shift = when {
                active && type == AnimationType.KARAOKE_BOUNCE -> 0.22f
                type == AnimationType.KARAOKE_WAVE -> sin(positionMs / 180f + index * 0.9f) * 0.16f
                else -> 0f
            }
            val glowColor = if (type == AnimationType.KARAOKE_FLASH) Color.WHITE else GLOW_YELLOW
            val glowRadius = when {
                active && type == AnimationType.KARAOKE_GLOW -> 6f
                active && type == AnimationType.KARAOKE_FLASH -> 7f
                else -> 0f
            }

            val start = result.length
            result.append(if (style.isUppercase) word.text.uppercase() else word.text)
            val flags = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            result.setSpan(
                WordStyle(color, background, active && type == AnimationType.KARAOKE_UNDERLINE, glowColor, glowRadius),
                start, result.length, flags
            )
            result.setSpan(WordShape(sizeScale, active || word.emphasized, shift), start, result.length, flags)
            if (index < words.lastIndex) result.append(' ')
        }
        return result
    }

    // ---------------------------------------------------------------- phrase animations

    private class Motion(
        var scaleX: Float = 1f,
        var scaleY: Float = 1f,
        var translationX: Float = 0f,
        var translationY: Float = 0f,
        var rotationX: Float = 0f,
        var rotationY: Float = 0f,
        var rotationZ: Float = 0f,
        var alpha: Float = 1f
    )

    private fun applyMotion(canvas: Canvas, motion: Motion, box: RectF) {
        val x = box.centerX()
        val y = box.centerY()
        canvas.translate(x + motion.translationX, y + motion.translationY)
        canvas.rotate(motion.rotationZ)
        if (motion.rotationX != 0f || motion.rotationY != 0f) {
            val camera = Camera()
            camera.rotateX(motion.rotationX)
            camera.rotateY(motion.rotationY)
            val matrix = Matrix()
            camera.getMatrix(matrix)
            canvas.concat(matrix)
        }
        canvas.scale(motion.scaleX, motion.scaleY)
        canvas.translate(-x, -y)
    }

    private fun motionFor(type: AnimationType, progress: Float): Motion {
        val m = Motion()
        val pi = PI.toFloat()
        // Distances were tuned in screen pixels; convert them to design units
        fun distance(pixels: Float) = pixels / PIXELS_PER_UNIT
        fun uniform(value: Float) {
            m.scaleX = value
            m.scaleY = value
        }
        fun phase(end: Float) = (progress / end).coerceIn(0f, 1f)

        when (type) {
            AnimationType.POP_IN -> uniform(if (progress < 0.25f) 0.75f + (progress / 0.25f) * 0.30f else 1f)
            AnimationType.POP_HEAVY -> uniform(if (progress < 0.25f) 0.70f + (progress / 0.25f) * 0.42f else 1f)
            AnimationType.ZOOM_IN -> uniform(0.88f + 0.24f * progress)
            AnimationType.ZOOM_OUT -> uniform(1.20f - 0.22f * progress)
            AnimationType.PULSE -> uniform(1f + 0.10f * sin(progress * 4f * pi))
            AnimationType.RUBBER_BAND -> {
                m.scaleX = 1f + 0.20f * sin(progress * 3f * pi)
                m.scaleY = 1f - 0.14f * sin(progress * 3f * pi)
            }
            AnimationType.JELLO_POP -> {
                m.rotationZ = sin(progress * 4f * pi) * 6f
                m.scaleX = 1f + 0.10f * cos(progress * 4f * pi)
                m.scaleY = 1f - 0.06f * cos(progress * 4f * pi)
            }
            AnimationType.TADA_POP -> {
                uniform(1f + 0.12f * abs(sin(progress * 2f * pi)))
                m.rotationZ = sin(progress * 6f * pi) * 6f
            }
            AnimationType.SQUASH_STRETCH -> {
                val wave = sin(progress * 3f * pi)
                m.scaleX = 1f - 0.14f * wave
                m.scaleY = 1f + 0.18f * wave
            }
            AnimationType.POP_ROTATING -> {
                val t = phase(0.35f)
                uniform(0.75f + 0.25f * t)
                m.rotationZ = (1f - t) * -12f
            }
            AnimationType.BOUNCE, AnimationType.TRAMPOLINE, AnimationType.VERTICAL_LEAP ->
                m.translationY = distance(-abs(sin(progress * 3f * pi)) * 16f)
            AnimationType.BOUNCE_DOUBLE -> m.translationY = distance(-abs(sin(progress * 5f * pi)) * 12f)
            AnimationType.DROP_BOUNCE -> {
                val fall = (progress * 2.5f).coerceAtMost(1f)
                m.translationY = distance((1f - fall) * -28f - abs(sin(fall * pi)) * 6f)
            }
            AnimationType.SPRING_BOUNCE -> {
                val decay = (1f - progress).coerceAtLeast(0.15f)
                m.translationY = distance(-abs(sin(progress * 6f * pi)) * 18f * decay)
            }
            AnimationType.FLOAT_BOUNCE -> m.translationY = distance(sin(progress * 2f * pi) * 8f)
            AnimationType.PENDULUM_SWING -> m.rotationZ = sin(progress * 2f * pi) * 10f
            AnimationType.HEAD_BOB -> {
                m.translationY = distance(sin(progress * 4f * pi) * 7f)
                m.rotationZ = sin(progress * 2f * pi) * 3f
            }
            AnimationType.GROUND_SLAM -> {
                val impact = (progress * 3f).coerceAtMost(1f)
                if (impact < 0.4f) {
                    uniform(1.35f - (impact / 0.4f) * 0.35f)
                } else if (impact < 0.7f) {
                    m.translationX = distance(sin(progress * 40f * pi) * 5f)
                }
            }
            AnimationType.SLIDE_UP -> {
                val t = phase(0.28f)
                m.translationY = distance((1f - t) * 28f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_DOWN -> {
                val t = phase(0.28f)
                m.translationY = distance(-(1f - t) * 28f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_LEFT -> {
                val t = phase(0.28f)
                m.translationX = distance((1f - t) * 40f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_RIGHT -> {
                val t = phase(0.28f)
                m.translationX = distance(-(1f - t) * 40f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.WIPE_RIGHT -> {
                val t = phase(0.35f)
                m.scaleX = 0.2f + 0.8f * t
                m.alpha = 0.3f + 0.7f * t
            }
            AnimationType.DIAGONAL_SLIDE -> {
                val t = phase(0.30f)
                m.translationX = distance(-(1f - t) * 32f)
                m.translationY = distance((1f - t) * 20f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.SWAP_TRACK -> m.translationX = distance(sin(progress * 2f * pi) * 18f)
            AnimationType.SPLIT_OPEN -> {
                val t = phase(0.35f)
                m.scaleX = 0.65f + 0.35f * t
                m.alpha = 0.3f + 0.7f * t
            }
            AnimationType.ROLL_IN -> {
                val t = phase(0.35f)
                m.rotationZ = (1f - t) * -90f
                m.translationX = distance((1f - t) * -36f)
                m.alpha = 0.25f + 0.75f * t
            }
            AnimationType.DRIFT_CINEMATIC -> m.translationX = distance((progress - 0.5f) * 20f)
            AnimationType.FADE_IN, AnimationType.SMOKE_DISSOLVE -> m.alpha = 0.25f + 0.75f * phase(0.30f)
            AnimationType.FADE_SCALE -> {
                val t = phase(0.35f)
                m.alpha = 0.25f + 0.75f * t
                uniform(0.85f + 0.15f * t)
            }
            AnimationType.FLASH_STROBE -> m.alpha = if ((progress * 10f).toInt() % 2 == 0) 1f else 0.35f
            AnimationType.BREATHE -> {
                val wave = abs(sin(progress * 2f * pi))
                m.alpha = 0.55f + 0.45f * wave
                uniform(0.96f + 0.06f * wave)
            }
            AnimationType.RGB_GLITCH, AnimationType.SHAKE_EARTHQUAKE -> {
                if ((progress * 14f).toInt() % 3 == 0) {
                    m.translationX = distance(sin(progress * 35f * pi) * 7f)
                    m.translationY = distance(cos(progress * 25f * pi) * 3f)
                }
            }
            AnimationType.FLIP_3D_X -> m.rotationX = sin(progress * 2f * pi) * 50f
            AnimationType.FLIP_3D_Y -> m.rotationY = sin(progress * 2f * pi) * 50f
            AnimationType.SWING_3D -> {
                m.rotationY = sin(progress * 2f * pi) * 40f
                m.rotationZ = cos(progress * 2f * pi) * 4f
            }
            else -> Unit
        }
        return m
    }

    private fun phraseColor(type: AnimationType, progress: Float, base: Int): Int {
        fun blink(rate: Float) = (progress * rate).toInt() % 2 == 0
        return when (type) {
            AnimationType.NEON_PULSE -> if (blink(4f)) NEON_BLUE else 0xFFFF007F.toInt()
            AnimationType.COLOR_CYCLE -> Color.HSVToColor(floatArrayOf((progress * 360f) % 360f, 0.85f, 1f))
            AnimationType.SHIMMER_SWEEP -> if (blink(5f)) 0xFFFFD700.toInt() else base
            AnimationType.FIRE_GLOW -> if (blink(6f)) 0xFFFF6D00.toInt() else 0xFFFFAB00.toInt()
            AnimationType.CYAN_ELECTRIC -> if (blink(6f)) 0xFF00E5FF.toInt() else Color.WHITE
            AnimationType.CYBER_CURSOR -> 0xFF00FF66.toInt()
            AnimationType.TADA_POP -> 0xFFFFD700.toInt()
            AnimationType.RGB_GLITCH -> if ((progress * 14f).toInt() % 3 == 0) 0xFFFF0055.toInt() else base
            else -> base
        }
    }

    /** Extra space between letters, in design units. */
    private fun letterSpacing(type: AnimationType, progress: Float): Float = when (type) {
        AnimationType.LETTER_EXPAND -> 0.5f + 3.5f * abs(sin(progress * PI.toFloat()))
        AnimationType.SPLIT_OPEN -> 0.5f + 2.5f * (progress / 0.35f).coerceIn(0f, 1f)
        else -> 0f
    }

    private fun phraseText(type: AnimationType, progress: Float, base: String): String {
        if (base.isEmpty()) return base
        val revealed = (progress * (base.length + 2)).toInt().coerceIn(1, base.length)
        val cursorOn = (progress * 8f).toInt() % 2 == 0
        return when (type) {
            AnimationType.TYPEWRITER -> base.take(revealed) + if (cursorOn) "_" else ""
            AnimationType.CYBER_CURSOR -> base.take(revealed) + if (cursorOn) "█" else ""
            AnimationType.MATRIX_REVEAL ->
                if (revealed >= base.length) base
                else base.take(revealed) + "#".repeat((base.length - revealed).coerceAtMost(3))
            else -> base
        }
    }

    private val AnimationType.isKaraoke: Boolean get() = name.startsWith("KARAOKE")

    private companion object {
        /** Width of the editor preview this design was tuned on. */
        const val DESIGN_SHORT_SIDE = 322f
        const val PIXELS_PER_UNIT = 2.8125f
        const val HOLD_MS = 600L
        const val SIDE_MARGIN = 16f
        const val BOTTOM_MARGIN = 36f
        const val DEFAULT_BIAS = 0.85f
        const val BOX_PADDING_X = 12f
        const val BOX_PADDING_Y = 6f
        const val BORDER_WIDTH = 1.5f
        const val LINE_HEIGHT = 1.35f
        const val SECOND_LINE_SCALE = 0.78f
        const val LAYER_BLEED = 48f
        const val EFFECT_BLEED = 12f
        const val BOX_SHADOW_OFFSET = 3f
        const val OUTLINE_WIDTH = 2.6f
        const val TEXT_SHADOW_OFFSET = 1.6f
        const val POP_OFFSET = 2.2f
        const val DEPTH_STEPS = 6
        const val DEPTH_STEP = 0.55f
        const val GLOW_RADIUS = 7f
        const val MARKER_PAD_X = 6f
        const val MARKER_PAD_Y = 1.5f
        const val MARKER_LEAN = 2.5f
        const val SAMPLE_WIDTH = 0.74f
        const val SAMPLE_HEIGHT = 0.46f
        const val ALPHA_MASK = 0xFF000000L
        /** Frame around the caption while it is dragged: the brand colour. */
        val DRAG_COLOR = 0xFFDE5A3E.toInt()
        val NEON_BLUE = 0xFF2A5ED0.toInt()
        val GLOW_YELLOW = 0xFFFFE600.toInt()
        val WHITESPACE = Regex("\\s+")
    }
}
