package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedFill
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.domain.models.AnimationType

/** Three-column animation picker shown in the editor's Animation tab; every tile plays its effect. */
@Composable
fun AnimationPickerGrid(
    selected: AnimationType?,
    onSelect: (AnimationType) -> Unit,
    modifier: Modifier = Modifier
) {
    var category by remember { mutableStateOf(AnimationCategory.ALL) }
    val animations = remember(category) {
        if (category == AnimationCategory.ALL) animationStylesList
        else animationStylesList.filter { it.category == category }
    }

    // One shared clock keeps all tiles in step
    val clock = rememberInfiniteTransition(label = "animationClock").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animLoop"
    )

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            items(AnimationCategory.entries) { cat ->
                val isSelected = category == cat
                Text(
                    text = cat.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) PrimarySelectedFill else ChipBackground)
                        .border(
                            1.dp,
                            if (isSelected) PrimarySelectedOutline else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { category = cat }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(animations, key = { it.type.name }) { item ->
                AnimationTile(
                    item = item,
                    clock = clock,
                    selected = item.type == selected,
                    onClick = { onSelect(item.type) }
                )
            }
        }
    }
}

@Composable
private fun AnimationTile(
    item: AnimationStyleItem,
    clock: State<Float>,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.65f)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(TileTop, TileBottom)))
                .then(if (selected) Modifier.border(2.dp, Color.White, shape) else Modifier)
        ) {
            LiveAnimationCardPreview(
                animType = item.type,
                progress = clock.value,
                sampleText = "Auto Captions",
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            // Titles are "English • Hindi"; the tile has room for the English half only
            text = item.title.substringBefore(" •"),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) Accent else Color.White.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
