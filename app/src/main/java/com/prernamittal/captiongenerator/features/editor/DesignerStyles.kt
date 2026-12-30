package com.prernamittal.captiongenerator.features.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.media.rendering.CaptionRenderer
import com.prernamittal.captiongenerator.media.rendering.CaptionShapes

/**
 * A ready-made caption look: box shape, colours and letter effect together. It leaves the font,
 * size and position of the caption alone.
 */
class DesignerStyle(val id: String, val title: String, private val look: CaptionStyle.() -> CaptionStyle) {
    fun applyTo(style: CaptionStyle): CaptionStyle = style.plainBox().look()
}

/** The style with every box and letter decoration removed. */
fun CaptionStyle.plainBox(): CaptionStyle = copy(
    backgroundColorHex = 0L,
    cornerRadiusDp = 8f,
    boxBorderColorHex = 0L,
    boxShape = CaptionShapes.ROUNDED,
    boxShadowColorHex = 0L,
    textEffect = CaptionShapes.EFFECT_NONE,
    tiltDegrees = 0f,
    isUppercase = false,
    primaryColorHex = WHITE
)

private const val WHITE = 0xFFFFFFFFL
/** Dark text. The plain box presets turn exactly this colour back to white. */
private const val INK = 0xFF121212L
private const val BLACK = 0xFF000000L
private const val YELLOW = 0xFFFFD60AL

val designerStyles: List<DesignerStyle> = listOf(
    DesignerStyle("comic_pop", "Comic Pop") {
        copy(textEffect = CaptionShapes.EFFECT_POP, textEffectColorHex = BLACK, isUppercase = true)
    },
    DesignerStyle("zigzag", "Zigzag") {
        copy(boxShape = CaptionShapes.ZIGZAG, backgroundColorHex = YELLOW, primaryColorHex = INK, isUppercase = true)
    },
    DesignerStyle("sticker", "Sticker") {
        copy(
            backgroundColorHex = WHITE, cornerRadiusDp = 10f, boxBorderColorHex = BLACK,
            boxShadowColorHex = BLACK, primaryColorHex = INK, tiltDegrees = -3f
        )
    },
    DesignerStyle("neon", "Neon") {
        copy(textEffect = CaptionShapes.EFFECT_GLOW, textEffectColorHex = 0xFFFF2D95L)
    },
    DesignerStyle("ribbon", "Ribbon") {
        copy(boxShape = CaptionShapes.RIBBON, backgroundColorHex = 0xFFE53935L, isUppercase = true)
    },
    DesignerStyle("burst", "Burst") {
        copy(
            boxShape = CaptionShapes.BURST, backgroundColorHex = 0xFFFF5A1FL, boxBorderColorHex = BLACK,
            boxShadowColorHex = BLACK, isUppercase = true, tiltDegrees = -2f
        )
    },
    DesignerStyle("marker", "Marker") {
        copy(boxShape = CaptionShapes.MARKER, backgroundColorHex = 0xFFC6FF3DL, primaryColorHex = INK)
    },
    DesignerStyle("block_3d", "3D Block") {
        copy(
            textEffect = CaptionShapes.EFFECT_DEPTH, textEffectColorHex = 0xFFD6006EL,
            primaryColorHex = YELLOW, isUppercase = true
        )
    },
    DesignerStyle("bubble", "Bubble") {
        copy(boxShape = CaptionShapes.BUBBLE, backgroundColorHex = WHITE, cornerRadiusDp = 14f, primaryColorHex = INK)
    },
    DesignerStyle("ticket", "Ticket") {
        copy(
            boxShape = CaptionShapes.TICKET, backgroundColorHex = 0xFF15171AL, boxBorderColorHex = 0xFFE9B84AL,
            primaryColorHex = 0xFFF3CF7AL
        )
    },
    DesignerStyle("slant", "Slant") {
        copy(
            boxShape = CaptionShapes.SLANT, backgroundColorHex = 0xFF2F6BFFL, boxShadowColorHex = BLACK,
            isUppercase = true
        )
    },
    DesignerStyle("arrow_tag", "Arrow Tag") {
        copy(boxShape = CaptionShapes.TAG, backgroundColorHex = 0xFF111418L, boxBorderColorHex = WHITE)
    },
    DesignerStyle("cloud", "Cloud") {
        copy(boxShape = CaptionShapes.CLOUD, backgroundColorHex = WHITE, primaryColorHex = INK)
    },
    DesignerStyle("squiggle", "Squiggle") {
        copy(
            boxShape = CaptionShapes.SQUIGGLE, boxBorderColorHex = YELLOW,
            textEffect = CaptionShapes.EFFECT_SHADOW, textEffectColorHex = BLACK
        )
    },
    DesignerStyle("underline", "Underline") {
        copy(
            boxShape = CaptionShapes.UNDERLINE, boxBorderColorHex = 0xFFFF3B6BL,
            textEffect = CaptionShapes.EFFECT_SHADOW, textEffectColorHex = BLACK
        )
    },
    DesignerStyle("brackets", "Brackets") {
        copy(boxShape = CaptionShapes.BRACKET, boxBorderColorHex = WHITE, isUppercase = true)
    },
    DesignerStyle("bold_outline", "Outline") {
        copy(textEffect = CaptionShapes.EFFECT_OUTLINE, textEffectColorHex = BLACK)
    },
    DesignerStyle("retro", "Retro") {
        copy(
            textEffect = CaptionShapes.EFFECT_SHADOW, textEffectColorHex = 0xFFFF5A5FL,
            primaryColorHex = 0xFFFFF1D0L, isUppercase = true
        )
    },
    DesignerStyle("brutal", "Brutal") {
        copy(
            backgroundColorHex = 0xFFFF8AD8L, cornerRadiusDp = 0f, boxBorderColorHex = BLACK,
            boxShadowColorHex = BLACK, primaryColorHex = INK, isUppercase = true
        )
    },
    DesignerStyle("cyber", "Cyber") {
        copy(
            boxShape = CaptionShapes.SLANT, backgroundColorHex = 0x3300E5FFL, boxBorderColorHex = 0xFF00E5FFL,
            primaryColorHex = 0xFF9FF6FFL, textEffect = CaptionShapes.EFFECT_GLOW, textEffectColorHex = 0xFF00E5FFL,
            isUppercase = true
        )
    },
    DesignerStyle("zigzag_dark", "Stamp") {
        copy(
            boxShape = CaptionShapes.ZIGZAG, backgroundColorHex = 0xFF111418L, boxBorderColorHex = 0xFFFF5A5FL,
            primaryColorHex = 0xFFFF8A8DL, isUppercase = true, tiltDegrees = -2f
        )
    }
)

/** One designer style as a tile. The preview is drawn by the same code that draws the video. */
@Composable
fun DesignerStyleTile(
    style: CaptionStyle,
    title: String,
    selected: Boolean,
    renderer: CaptionRenderer,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.65f)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(TileTop, TileBottom)))
                .then(if (selected) Modifier.border(1.5.dp, PrimarySelectedOutline, shape) else Modifier)
        ) {
            drawIntoCanvas { renderer.drawSample(it.nativeCanvas, size.width, size.height, style, "Captions") }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) Color.White else Color.White.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
