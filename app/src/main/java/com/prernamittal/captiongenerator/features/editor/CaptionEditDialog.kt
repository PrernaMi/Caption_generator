package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.core.theme.DangerSoft
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.ButtonFill
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.OnButtonFill
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.StudioConfirmDialog
import com.prernamittal.captiongenerator.core.theme.StudioDialog
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.TextMuted
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import java.util.Locale

private const val STEP_MS = 100L

private fun timeLabel(ms: Long): String =
    String.format(Locale.US, "%02d:%02d.%d", ms / 60_000, ms / 1000 % 60, ms % 1000 / 100)

private val FieldShape = RoundedCornerShape(10.dp)

/**
 * Edits one caption: its text and its start and end times. For a new caption leave [onSplit],
 * [onMerge] and [onDelete] null. Split, merge and delete save the text and times first.
 */
@Composable
fun CaptionEditDialog(
    title: String,
    initialText: String,
    initialRange: CaptionEditing.Range,
    limits: CaptionEditing.Range,
    positionMs: Long,
    onDismiss: () -> Unit,
    onSave: (text: String, startMs: Long, endMs: Long) -> Unit,
    onSplit: (() -> Unit)? = null,
    onMerge: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    /** The caption's words as saved. Word changes are applied at once, not on Save. */
    words: List<RecognizedWord> = emptyList(),
    highlightColor: Color = PrimaryButtonColor,
    onWordEmphasis: ((index: Int, emphasized: Boolean) -> Unit)? = null,
    onWordTime: ((index: Int, startMs: Long, endMs: Long) -> Unit)? = null
) {
    var text by remember { mutableStateOf(initialText) }
    var selectedWord by remember { mutableIntStateOf(-1) }
    var startMs by remember { mutableLongStateOf(initialRange.startMs) }
    var endMs by remember { mutableLongStateOf(initialRange.endMs) }
    var confirmDelete by remember { mutableStateOf(false) }

    fun setStart(value: Long) {
        val latest = (endMs - CaptionEditing.MIN_DURATION_MS).coerceAtLeast(limits.startMs)
        startMs = value.coerceIn(limits.startMs, latest)
    }

    fun setEnd(value: Long) {
        val earliest = (startMs + CaptionEditing.MIN_DURATION_MS).coerceAtMost(limits.endMs)
        endMs = value.coerceIn(earliest, limits.endMs)
    }

    fun save() = onSave(text.trim(), startMs, endMs)

    if (confirmDelete && onDelete != null) {
        StudioConfirmDialog(
            title = "Delete this caption?",
            message = "\"$initialText\" will be removed from the video. You can undo this.",
            confirmLabel = "Delete",
            icon = AppIcons.Trash2,
            onConfirm = onDelete,
            onDismiss = { confirmDelete = false },
            destructive = true
        )
        return
    }

    StudioDialog(onDismiss = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextAndIconWhite,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
            ) {
                Icon(AppIcons.X, contentDescription = "Close", tint = TextMuted, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = { Text("Type the caption", color = TextFaint) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentOnDark,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = TextAndIconWhite,
                    unfocusedTextColor = TextAndIconWhite,
                    focusedContainerColor = GlobalBackground,
                    unfocusedContainerColor = GlobalBackground,
                    cursorColor = AccentOnDark
                ),
                shape = FieldShape
            )

            SectionLabel("Timing")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FieldShape)
                    .background(GlobalBackground)
                    .border(1.dp, OutlineSubtle, FieldShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                TimeRow("Start", startMs, { setStart(startMs + it) }, { setStart(positionMs) })
                TimeRow("End", endMs, { setEnd(endMs + it) }, { setEnd(positionMs) })
            }
            Hint("\"Now\" sets the time to the video position, ${timeLabel(positionMs)}")

            if (onWordEmphasis != null && onWordTime != null && words.isNotEmpty()) {
                SectionLabel("Words")
                WordsSection(
                    words = words,
                    // The words shown are the saved ones; they no longer match an edited text
                    enabled = text.trim() == initialText.trim(),
                    selected = selectedWord,
                    highlightColor = highlightColor,
                    positionMs = positionMs,
                    onSelect = { selectedWord = if (selectedWord == it) -1 else it },
                    onEmphasis = onWordEmphasis,
                    onTime = onWordTime
                )
            }

            if (onSplit != null || onMerge != null || onDelete != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolTile("Split", AppIcons.Scissors, enabled = onSplit != null && text.trim().contains(' ')) {
                        save()
                        onSplit?.invoke()
                    }
                    ToolTile("Merge next", AppIcons.Merge, enabled = onMerge != null && text.isNotBlank()) {
                        save()
                        onMerge?.invoke()
                    }
                    ToolTile("Delete", AppIcons.Trash2, enabled = onDelete != null, color = DangerSoft) {
                        confirmDelete = true
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
            PrimaryButton("Save", onClick = { save() }, modifier = Modifier.weight(1f), enabled = text.isNotBlank())
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = TextFaint,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordsSection(
    words: List<RecognizedWord>,
    enabled: Boolean,
    selected: Int,
    highlightColor: Color,
    positionMs: Long,
    onSelect: (Int) -> Unit,
    onEmphasis: (Int, Boolean) -> Unit,
    onTime: (Int, Long, Long) -> Unit
) {
    if (!enabled) {
        Text(
            text = "Save the new text first, then open the caption again to change single words.",
            style = MaterialTheme.typography.bodySmall,
            color = TextFaint
        )
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        words.forEachIndexed { index, word ->
            val isSelected = index == selected
            val shape = RoundedCornerShape(6.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(shape)
                    .background(GlobalBackground)
                    .border(1.dp, if (isSelected) PrimarySelectedOutline else OutlineSubtle, shape)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                if (word.emphasized) {
                    // A dot in the caption's highlight colour marks a word that always stands out
                    Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(highlightColor))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = word.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (word.emphasized || isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = TextAndIconWhite
                )
            }
        }
    }
    val word = words.getOrNull(selected)
    if (word == null) {
        Hint("Tap a word to make it stand out or to change when it lights up.")
        return
    }
    Spacer(modifier = Modifier.height(10.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FieldShape)
            .background(GlobalBackground)
            .border(1.dp, OutlineSubtle, FieldShape)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEmphasis(selected, !word.emphasized) }
        ) {
            Icon(AppIcons.Highlighter, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Always highlight",
                style = MaterialTheme.typography.bodyMedium,
                color = TextAndIconWhite,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = word.emphasized,
                onCheckedChange = { onEmphasis(selected, it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnButtonFill,
                    checkedTrackColor = ButtonFill,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceRaised,
                    uncheckedBorderColor = OutlineSubtle
                )
            )
        }
        TimeRow("Start", word.startMs, { onTime(selected, word.startMs + it, word.endMs) }, { onTime(selected, positionMs, word.endMs) })
        TimeRow("End", word.endMs, { onTime(selected, word.startMs, word.endMs + it) }, { onTime(selected, word.startMs, positionMs) })
    }
}

/** One time with a minus and a plus step, and "Now" to take the video position. */
@Composable
private fun TimeRow(label: String, valueMs: Long, onStep: (Long) -> Unit, onNow: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        StepButton(AppIcons.Minus, "Earlier") { onStep(-STEP_MS) }
        Text(
            text = timeLabel(valueMs),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextAndIconWhite,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        StepButton(AppIcons.Plus, "Later") { onStep(STEP_MS) }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Now",
            style = MaterialTheme.typography.labelLarge,
            color = AccentOnDark,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, OutlineSubtle, RoundedCornerShape(6.dp))
                .clickable(onClick = onNow)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(SurfaceRaised)
            .clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = description, tint = TextAndIconWhite, modifier = Modifier.size(16.dp))
    }
}

/** An equal-width action with its icon above the label: split, merge and delete. */
@Composable
private fun androidx.compose.foundation.layout.RowScope.ToolTile(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    color: Color = TextAndIconWhite,
    onClick: () -> Unit
) {
    val tint = if (enabled) color else TextFaint
    val shape = RoundedCornerShape(6.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clip(shape)
            .background(GlobalBackground)
            .border(1.dp, OutlineSubtle, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
