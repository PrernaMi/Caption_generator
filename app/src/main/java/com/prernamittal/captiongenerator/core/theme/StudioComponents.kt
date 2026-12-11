package com.prernamittal.captiongenerator.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean, modern thin-track slider with a crisp circular thumb and no Material3 stop-indicator dot.
 * Passing [thumbLabel] replaces the circular thumb with a pill that shows that text.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    activeColor: Color = PrimaryButtonColor,
    inactiveColor: Color = Color.White.copy(alpha = 0.22f),
    thumbColor: Color = Color.White,
    trackHeight: Dp = 3.dp,
    thumbSize: Dp = 14.dp,
    thumbLabel: String? = null
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        colors = SliderDefaults.colors(
            thumbColor = thumbColor,
            activeTrackColor = activeColor,
            inactiveTrackColor = inactiveColor
        ),
        thumb = {
            if (thumbLabel != null) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                        .border(1.5.dp, thumbColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = thumbLabel,
                        color = thumbColor,
                        fontSize = 11.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(thumbColor)
                        .border(1.5.dp, activeColor, CircleShape)
                )
            }
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(trackHeight),
                colors = SliderDefaults.colors(
                    activeTrackColor = activeColor,
                    inactiveTrackColor = inactiveColor
                ),
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp
            )
        },
        modifier = modifier.fillMaxWidth()
    )
}

/** Read-only progress bar: outlined track, round knob and a percentage bubble pointing at it. */
@Composable
fun PercentProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color = PrimaryButtonColor,
    inactiveColor: Color = Color.Black.copy(alpha = 0.3f)
) {
    val fraction = progress.coerceIn(0f, 1f)
    val knobSize = 20.dp
    val bubbleWidth = 40.dp
    // The side padding leaves room for the bubble to overhang the knob at 0% and 100%
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = (bubbleWidth - knobSize) / 2)
            .height(48.dp)
    ) {
        val knobStart = (maxWidth - knobSize) * fraction
        val knobCenter = knobStart + knobSize / 2

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = knobCenter - bubbleWidth / 2).width(bubbleWidth)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(activeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(fraction * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 11.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Canvas(Modifier.width(10.dp).height(5.dp)) {
                val arrow = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2, size.height)
                    close()
                }
                drawPath(arrow, activeColor)
            }
        }

        Box(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().height(knobSize),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(inactiveColor)
                    .border(1.5.dp, activeColor, CircleShape)
            )
            Box(Modifier.width(knobCenter).height(10.dp).clip(CircleShape).background(activeColor))
            Box(
                Modifier
                    .offset(x = knobStart)
                    .size(knobSize)
                    .clip(CircleShape)
                    .background(activeColor)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}
