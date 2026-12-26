package com.prernamittal.captiongenerator.features.editor

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.clip
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedFill
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import java.util.Locale

private const val STEP_MS = 100L

private fun timeLabel(ms: Long): String =
    String.format(Locale.US, "%02d:%02d.%d", ms / 60_000, ms / 1000 % 60, ms % 1000 / 100)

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
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = SurfaceCardBackground,
            title = { Text("Delete Caption?", color = TextAndIconWhite, fontWeight = FontWeight.Bold) },
            text = { Text("\"$initialText\" will be removed from the video.", color = TextAndIconWhite) },
            confirmButton = {
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Delete", color = TextAndIconWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", color = TextAndIconWhite.copy(alpha = 0.7f))
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardBackground,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextAndIconWhite
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Type the caption", color = TextAndIconWhite.copy(alpha = 0.4f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryButtonColor,
                        unfocusedBorderColor = GlobalBackground,
                        focusedTextColor = TextAndIconWhite,
                        unfocusedTextColor = TextAndIconWhite,
                        focusedContainerColor = GlobalBackground,
                        unfocusedContainerColor = GlobalBackground,
                        cursorColor = PrimaryButtonColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                TimeRow("Start", startMs, { setStart(startMs + it) }, { setStart(positionMs) })
                TimeRow("End", endMs, { setEnd(endMs + it) }, { setEnd(positionMs) })
                Text(
                    text = "\"Now\" uses the video position ${timeLabel(positionMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextAndIconWhite.copy(alpha = 0.5f)
                )

                if (onWordEmphasis != null && onWordTime != null && words.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ActionButton("Split", enabled = onSplit != null && text.trim().contains(' ')) {
                            save()
                            onSplit?.invoke()
                        }
                        ActionButton("Merge next", enabled = onMerge != null && text.isNotBlank()) {
                            save()
                            onMerge?.invoke()
                        }
                        ActionButton("Delete", enabled = onDelete != null, color = DangerRed) {
                            confirmDelete = true
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { save() },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryButtonColor,
                    contentColor = TextAndIconWhite
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextAndIconWhite.copy(alpha = 0.7f))
            }
        }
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
    Text(
        text = "Words",
        style = MaterialTheme.typography.labelLarge,
        color = TextAndIconWhite.copy(alpha = 0.7f)
    )
    Spacer(modifier = Modifier.height(6.dp))
    if (!enabled) {
        Text(
            text = "Save the new text first, then open the caption again to change single words.",
            style = MaterialTheme.typography.bodySmall,
            color = TextAndIconWhite.copy(alpha = 0.5f)
        )
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        words.forEachIndexed { index, word ->
            val isSelected = index == selected
            val shape = RoundedCornerShape(8.dp)
            Text(
                text = word.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (word.emphasized) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (word.emphasized) highlightColor else TextAndIconWhite,
                modifier = Modifier
                    .clip(shape)
                    .background(if (isSelected) PrimarySelectedFill else GlobalBackground)
                    .border(1.dp, if (isSelected) PrimarySelectedOutline else Color.Transparent, shape)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
    val word = words.getOrNull(selected)
    if (word == null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tap a word to make it stand out or to change when it lights up.",
            style = MaterialTheme.typography.bodySmall,
            color = TextAndIconWhite.copy(alpha = 0.5f)
        )
        return
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onEmphasis(selected, !word.emphasized) }
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = AppIcons.Highlighter,
            contentDescription = null,
            tint = if (word.emphasized) highlightColor else TextAndIconWhite.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text("Always highlight this word", color = TextAndIconWhite, modifier = Modifier.weight(1f))
        Switch(
            checked = word.emphasized,
            onCheckedChange = { onEmphasis(selected, it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextAndIconWhite,
                checkedTrackColor = PrimaryButtonColor,
                uncheckedThumbColor = TextAndIconWhite,
                uncheckedTrackColor = GlobalBackground
            )
        )
    }
    TimeRow("Start", word.startMs, { onTime(selected, word.startMs + it, word.endMs) }, { onTime(selected, positionMs, word.endMs) })
    TimeRow("End", word.endMs, { onTime(selected, word.startMs, word.endMs + it) }, { onTime(selected, word.startMs, positionMs) })
}

@Composable
private fun TimeRow(label: String, valueMs: Long, onStep: (Long) -> Unit, onNow: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextAndIconWhite.copy(alpha = 0.7f), modifier = Modifier.width(40.dp))
        ActionButton("−") { onStep(-STEP_MS) }
        Text(timeLabel(valueMs), color = TextAndIconWhite, fontWeight = FontWeight.Bold)
        ActionButton("+") { onStep(STEP_MS) }
        Spacer(modifier = Modifier.weight(1f))
        ActionButton("Now", onClick = onNow)
    }
}

@Composable
private fun ActionButton(
    label: String,
    enabled: Boolean = true,
    color: Color = PrimaryButtonColor,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
        contentPadding = ButtonDefaults.TextButtonWithIconContentPadding
    ) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}
