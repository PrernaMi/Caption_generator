package com.prernamittal.captiongenerator.media.rendering

import android.graphics.Path
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The shapes a caption box can have, and how the letters can be decorated. The keys are saved
 * with the project, so they must not change.
 */
object CaptionShapes {
    const val ROUNDED = "rounded"
    /** Saw teeth along the top and bottom edge. */
    const val ZIGZAG = "zigzag"
    /** Saw teeth on all four sides, like a comic burst. */
    const val BURST = "burst"
    const val SLANT = "slant"
    /** Pointed at both ends. */
    const val TAG = "tag"
    /** A banner with a notch cut into both ends. */
    const val RIBBON = "ribbon"
    const val BUBBLE = "bubble"
    const val TICKET = "ticket"
    const val CLOUD = "cloud"
    /** A highlighter bar behind each line of text instead of one box. */
    const val MARKER = "marker"
    /** The three below keep a plain box and add an accent in the border colour. */
    const val UNDERLINE = "underline"
    const val SQUIGGLE = "squiggle"
    const val BRACKET = "bracket"

    const val EFFECT_NONE = "none"
    const val EFFECT_OUTLINE = "outline"
    /** A hard copy of the letters, shifted down and right. */
    const val EFFECT_SHADOW = "shadow"
    /** Outline plus a hard shadow: the comic look. */
    const val EFFECT_POP = "pop"
    /** A stack of shifted copies that reads as thick 3D letters. */
    const val EFFECT_DEPTH = "depth"
    const val EFFECT_GLOW = "glow"

    /** Shapes whose border colour is drawn as an accent, not as a line around the box. */
    fun isAccent(shape: String): Boolean = shape == UNDERLINE || shape == SQUIGGLE || shape == BRACKET

    /** How much the corners of the outline are softened, in design units. 0 keeps them as built. */
    fun cornerSoftness(shape: String): Float = when (shape) {
        ZIGZAG, BURST -> 0.8f
        SLANT, TAG, RIBBON -> 2f
        else -> 0f
    }

    /** Puts the outline of [shape] around [box] into [path]. Teeth and tails reach outside the box. */
    fun outline(shape: String, box: RectF, radius: Float, path: Path) {
        path.rewind()
        val l = box.left
        val t = box.top
        val r = box.right
        val b = box.bottom
        val h = box.height()
        val cy = box.centerY()
        when (shape) {
            ZIGZAG -> {
                path.moveTo(l, t)
                teeth(path, l, t, r, t, TOOTH_DEPTH)
                path.lineTo(r, b)
                teeth(path, r, b, l, b, TOOTH_DEPTH)
                path.close()
            }
            BURST -> {
                path.moveTo(l, t)
                teeth(path, l, t, r, t, BURST_DEPTH)
                teeth(path, r, t, r, b, BURST_DEPTH)
                teeth(path, r, b, l, b, BURST_DEPTH)
                teeth(path, l, b, l, t, BURST_DEPTH)
                path.close()
            }
            SLANT -> {
                val lean = min(h * 0.22f, 10f)
                path.moveTo(l, t)
                path.lineTo(r + lean, t)
                path.lineTo(r, b)
                path.lineTo(l - lean, b)
                path.close()
            }
            TAG -> {
                val point = h * 0.38f
                path.moveTo(l, t)
                path.lineTo(r, t)
                path.lineTo(r + point, cy)
                path.lineTo(r, b)
                path.lineTo(l, b)
                path.lineTo(l - point, cy)
                path.close()
            }
            RIBBON -> {
                val tail = 9f
                val notch = min(h * 0.25f, 7f)
                path.moveTo(l - tail, t)
                path.lineTo(r + tail, t)
                path.lineTo(r + tail - notch, cy)
                path.lineTo(r + tail, b)
                path.lineTo(l - tail, b)
                path.lineTo(l - tail + notch, cy)
                path.close()
            }
            BUBBLE -> {
                val corner = max(radius, 10f).coerceAtMost(h / 2)
                path.addRoundRect(box, corner, corner, Path.Direction.CW)
                val tailX = l + box.width() * 0.22f
                val tail = Path().apply {
                    moveTo(tailX, b - 1f)
                    lineTo(tailX + 3f, b + 8f)
                    lineTo(tailX + 11f, b - 1f)
                    close()
                }
                path.op(tail, Path.Op.UNION)
            }
            TICKET -> {
                val corner = min(radius, 6f)
                path.addRoundRect(box, corner, corner, Path.Direction.CW)
                val bite = h * 0.17f
                val holes = Path().apply {
                    addCircle(l, cy, bite, Path.Direction.CW)
                    addCircle(r, cy, bite, Path.Direction.CW)
                }
                path.op(holes, Path.Op.DIFFERENCE)
            }
            CLOUD -> {
                path.moveTo(l, t)
                bumps(path, l, t, r, t)
                bumps(path, r, t, r, b)
                bumps(path, r, b, l, b)
                bumps(path, l, b, l, t)
                path.close()
            }
            else -> path.addRoundRect(box, radius, radius, Path.Direction.CW)
        }
    }

    /** A zigzag line from ([left], [y]) to ([right], [y]). */
    fun squiggle(left: Float, right: Float, y: Float, path: Path) {
        path.rewind()
        val count = max(4, ((right - left) / SQUIGGLE_STEP).roundToInt())
        val step = (right - left) / count
        path.moveTo(left, y + SQUIGGLE_HEIGHT)
        for (i in 1..count) {
            path.lineTo(left + i * step, if (i % 2 == 1) y - SQUIGGLE_HEIGHT else y + SQUIGGLE_HEIGHT)
        }
    }

    /** Four corner marks around [box]. */
    fun brackets(box: RectF, path: Path) {
        path.rewind()
        val arm = min(box.height() * 0.38f, 10f)
        val xs = floatArrayOf(box.left, box.right)
        val ys = floatArrayOf(box.top, box.bottom)
        for (xi in 0..1) for (yi in 0..1) {
            val x = xs[xi]
            val y = ys[yi]
            path.moveTo(x + if (xi == 0) arm else -arm, y)
            path.lineTo(x, y)
            path.lineTo(x, y + if (yi == 0) arm else -arm)
        }
    }

    /** Saw teeth along the straight edge from (x0, y0) to (x1, y1), pointing away from the box. */
    private fun teeth(path: Path, x0: Float, y0: Float, x1: Float, y1: Float, depth: Float) {
        edge(x0, y0, x1, y1, TOOTH_WIDTH) { fromX, fromY, toX, toY, outX, outY ->
            path.lineTo((fromX + toX) / 2 + outX * depth, (fromY + toY) / 2 + outY * depth)
            path.lineTo(toX, toY)
        }
    }

    /** Round bumps along the straight edge from (x0, y0) to (x1, y1), pointing away from the box. */
    private fun bumps(path: Path, x0: Float, y0: Float, x1: Float, y1: Float) {
        edge(x0, y0, x1, y1, BUMP_WIDTH) { fromX, fromY, toX, toY, outX, outY ->
            path.quadTo(
                (fromX + toX) / 2 + outX * BUMP_DEPTH, (fromY + toY) / 2 + outY * BUMP_DEPTH,
                toX, toY
            )
        }
    }

    /**
     * Cuts an edge of the box into equal pieces of about [size] and calls [piece] for each, with
     * the direction that points out of the box. The box is walked clockwise.
     */
    private inline fun edge(
        x0: Float, y0: Float, x1: Float, y1: Float, size: Float,
        piece: (fromX: Float, fromY: Float, toX: Float, toY: Float, outX: Float, outY: Float) -> Unit
    ) {
        val dx = x1 - x0
        val dy = y1 - y0
        val length = max(kotlin.math.abs(dx), kotlin.math.abs(dy))
        if (length <= 0f) return
        val count = max(2, (length / size).roundToInt())
        // Clockwise on screen: the outside is to the left of the direction of travel
        val outX = dy / length
        val outY = -dx / length
        for (i in 0 until count) {
            piece(
                x0 + dx * i / count, y0 + dy * i / count,
                x0 + dx * (i + 1) / count, y0 + dy * (i + 1) / count,
                outX, outY
            )
        }
    }

    private const val TOOTH_WIDTH = 7f
    private const val TOOTH_DEPTH = 3.5f
    private const val BURST_DEPTH = 4.5f
    private const val BUMP_WIDTH = 11f
    private const val BUMP_DEPTH = 5f
    private const val SQUIGGLE_STEP = 5f
    private const val SQUIGGLE_HEIGHT = 1.8f
}
