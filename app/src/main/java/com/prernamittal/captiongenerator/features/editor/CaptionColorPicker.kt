package com.prernamittal.captiongenerator.features.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextMuted
import java.util.Locale

/**
 * Caption colours, as opaque RGB. Two rows of seven: neutrals and warm tones
 * first, then cool tones, each row running in hue order.
 */
internal val CaptionSwatches: List<Pair<String, Long>> = listOf(
    "White" to 0xFFFFFFL,
    "Silver" to 0xC9CDD3L,
    "Black" to 0x121212L,
    "Yellow" to 0xFFD60AL,
    "Amber" to 0xFFA726L,
    "Orange" to 0xFF6B35L,
    "Red" to 0xFF453AL,
    "Pink" to 0xFF4F8BL,
    "Purple" to 0xBF5AF2L,
    "Indigo" to 0x6E7BFFL,
    "Blue" to 0x2F80EDL,
    "Cyan" to 0x32D4F5L,
    "Mint" to 0x3DDC97L,
    "Lime" to 0xB6F23CL
)

private const val SWATCHES_PER_ROW = 7

/**
 * Swatch grid plus a hue and brightness slider for any other colour.
 *
 * @param currentArgb the colour in use; its alpha is ignored
 * @param onColorPicked called with the chosen colour as 0xRRGGBB
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptionColorPicker(
    title: String,
    currentArgb: Long,
    onColorPicked: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRgb = currentArgb and 0xFFFFFFL
    val startHsv = remember { rgbToHsv(currentRgb) }
    var hue by remember { mutableFloatStateOf(startHsv[0]) }
    var saturation by remember { mutableFloatStateOf(startHsv[1]) }
    var brightness by remember { mutableFloatStateOf(startHsv[2]) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextAndIconWhite
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CaptionSwatches.chunked(SWATCHES_PER_ROW).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { (name, rgb) ->
                        Swatch(
                            name = name,
                            rgb = rgb,
                            selected = rgb == currentRgb,
                            onClick = {
                                val hsv = rgbToHsv(rgb)
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                                onColorPicked(rgb)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Custom",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF000000L or currentRgb))
                            .border(1.dp, OutlineSubtle, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(Locale.US, "#%06X", currentRgb),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextAndIconWhite
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                GradientSlider(
                    value = hue,
                    valueRange = 0f..360f,
                    onValueChange = { newHue ->
                        hue = newHue
                        // White, grey and black have no hue to shift, so moving
                        // this slider from one of them would otherwise do nothing.
                        if (saturation < MIN_VISIBLE_SATURATION) saturation = 1f
                        if (brightness < MIN_VISIBLE_BRIGHTNESS) brightness = 1f
                        onColorPicked(hsvToRgb(hue, saturation, brightness))
                    },
                    thumbColor = Color(0xFF000000L or hsvToRgb(hue, 1f, 1f)),
                    track = Brush.horizontalGradient(
                        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                    )
                )

                GradientSlider(
                    value = brightness,
                    valueRange = 0.1f..1f,
                    onValueChange = { newBrightness ->
                        brightness = newBrightness
                        onColorPicked(hsvToRgb(hue, saturation, brightness))
                    },
                    thumbColor = Color(0xFF000000L or hsvToRgb(hue, saturation, brightness)),
                    track = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF000000L or hsvToRgb(hue, saturation, 0.1f)),
                            Color(0xFF000000L or hsvToRgb(hue, saturation, 1f))
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun Swatch(name: String, rgb: Long, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (selected) TextAndIconWhite else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 28.dp else 32.dp)
                .clip(CircleShape)
                .background(Color(0xFF000000L or rgb))
                .border(1.dp, OutlineSubtle, CircleShape)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradientSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    thumbColor: Color,
    track: Brush
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        thumb = {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(TextAndIconWhite)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(SurfaceRaised)
                    .background(track)
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
    )
}

private const val MIN_VISIBLE_SATURATION = 0.15f
private const val MIN_VISIBLE_BRIGHTNESS = 0.25f

private fun rgbToHsv(rgb: Long): FloatArray {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV((0xFF000000L or rgb).toInt(), hsv)
    return hsv
}

private fun hsvToRgb(hue: Float, saturation: Float, brightness: Float): Long =
    android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness)).toLong() and 0xFFFFFFL
