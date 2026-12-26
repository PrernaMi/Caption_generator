package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.core.theme.OnButtonFill
import com.prernamittal.captiongenerator.core.theme.ButtonFill
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.prernamittal.captiongenerator.ai.translate.CaptionTranslator
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedFill
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.StudioChip
import com.prernamittal.captiongenerator.core.theme.StudioSlider
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.TextMuted
import com.prernamittal.captiongenerator.data.local.StyleTemplate
import com.prernamittal.captiongenerator.domain.models.AudioTrack
import com.prernamittal.captiongenerator.domain.models.CanvasRatio
import com.prernamittal.captiongenerator.domain.models.CaptionLanguageMode
import com.prernamittal.captiongenerator.domain.models.ProjectAudio
import com.prernamittal.captiongenerator.media.rendering.SubtitleFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Minutes, seconds and tenths, for places where a tenth of a second matters. */
internal fun preciseTime(ms: Long): String =
    String.format(Locale.US, "%d:%02d.%d", ms / 60_000, ms / 1000 % 60, ms % 1000 / 100)

@Composable
private fun PanelTitle(title: String, detail: String? = null) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = TextAndIconWhite
    )
    if (detail != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = detail, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

// ------------------------------------------------------------------ captions: add, import, export

/** The actions above the caption list. */
@Composable
fun CaptionActionsRow(
    hasCaptions: Boolean,
    onAdd: () -> Unit,
    onImport: () -> Unit,
    onExport: (SubtitleFormat) -> Unit
) {
    var exportMenuOpen by remember { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PanelAction("Add", AppIcons.Plus, Modifier.weight(1f), accent = true, onClick = onAdd)
        PanelAction("Import", AppIcons.FileUp, Modifier.weight(1f), onClick = onImport)
        Box(modifier = Modifier.weight(1f)) {
            PanelAction("Save as", AppIcons.FileDown, Modifier.fillMaxWidth(), enabled = hasCaptions) {
                exportMenuOpen = true
            }
            DropdownMenu(
                expanded = exportMenuOpen,
                onDismissRequest = { exportMenuOpen = false },
                containerColor = SurfaceRaised
            ) {
                SubtitleFormat.entries.forEach { format ->
                    DropdownMenuItem(
                        text = { Text(format.label, color = TextAndIconWhite) },
                        onClick = {
                            exportMenuOpen = false
                            onExport(format)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PanelAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    // The main action uses the same fill as the Export button, the others stay quiet.
    val content = when {
        !enabled -> TextFaint
        accent -> OnButtonFill
        else -> TextAndIconWhite
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (accent) ButtonFill else SurfaceCardBackground)
            .border(1.dp, if (accent) ButtonFill else OutlineSubtle, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
    }
}

// ------------------------------------------------------------------ translate

sealed interface TranslateState {
    data object Idle : TranslateState
    data class Downloading(val progress: Float) : TranslateState
    data class Translating(val progress: Float) : TranslateState
    data class Failed(val message: String) : TranslateState
}

@Composable
fun TranslatePanel(
    hasCaptions: Boolean,
    hasTranslation: Boolean,
    spokenInEnglish: Boolean,
    languagePackReady: Boolean,
    mode: CaptionLanguageMode,
    state: TranslateState,
    onModeChange: (CaptionLanguageMode) -> Unit,
    onTranslate: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PanelTitle(
            "Translate to English",
            "Listens to the video again and writes every caption in English. It runs on your phone, nothing is uploaded."
        )
        Spacer(modifier = Modifier.height(14.dp))

        when {
            state is TranslateState.Downloading ->
                ProgressCard("Downloading the language pack", state.progress, onCancel)

            state is TranslateState.Translating ->
                ProgressCard("Translating captions", state.progress, onCancel)

            !hasCaptions -> Note("Add captions first, then come back to translate them.")

            spokenInEnglish && !hasTranslation -> Note("These captions are already in English.")

            else -> {
                if (hasTranslation) {
                    Text("Show on the video", style = MaterialTheme.typography.labelLarge, color = TextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CaptionLanguageMode.entries.forEach { option ->
                            StudioChip(text = option.label, selected = mode == option, onClick = { onModeChange(option) })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SecondaryButton("Translate again", onTranslate, Modifier.weight(1f), icon = AppIcons.RefreshCw)
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(shape = RoundedCornerShape(6.dp), onClick = onRemove) { Text("Remove", color = DangerRed) }
                    }
                } else {
                    if (!languagePackReady) {
                        StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(AppIcons.HardDrive, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "Needs the Global language pack, ${CaptionTranslator.LANGUAGE_PACK_SIZE}, downloaded once.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    PrimaryButton(
                        text = if (languagePackReady) "Translate captions" else "Download and translate",
                        onClick = onTranslate,
                        modifier = Modifier.fillMaxWidth(),
                        icon = if (languagePackReady) AppIcons.Languages else AppIcons.CloudDownload
                    )
                }
                if (state is TranslateState.Failed) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                }
            }
        }
    }
}

@Composable
private fun Note(text: String) {
    StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.Info, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

@Composable
private fun ProgressCard(label: String, progress: Float, onCancel: () -> Unit) {
    StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = TextAndIconWhite, modifier = Modifier.weight(1f))
                Text(
                    "${(progress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextAndIconWhite
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = PrimaryButtonColor,
                trackColor = SurfaceRaised,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("Keep this screen open until it finishes.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    SecondaryButton("Cancel", onCancel, Modifier.fillMaxWidth())
}

// ------------------------------------------------------------------ canvas ratio

@Composable
fun CanvasPanel(
    ratio: CanvasRatio,
    fill: Boolean,
    videoAspect: Float,
    onRatioChange: (CanvasRatio) -> Unit,
    onFillChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCardBackground)
            .padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CanvasRatio.entries.forEach { option ->
                RatioTile(option, option == ratio, videoAspect, Modifier.weight(1f)) { onRatioChange(option) }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val shapeChanges = ratio != CanvasRatio.ORIGINAL
            Text(
                text = if (shapeChanges) "Video" else "The video keeps its own shape.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            if (shapeChanges) {
                Spacer(modifier = Modifier.width(12.dp))
                StudioChip(text = "Fit", selected = !fill, onClick = { onFillChange(false) })
                Spacer(modifier = Modifier.width(8.dp))
                StudioChip(text = "Fill", selected = fill, onClick = { onFillChange(true) })
            }
        }
    }
}

@Composable
private fun RatioTile(
    option: CanvasRatio,
    selected: Boolean,
    videoAspect: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(shape)
            .background(if (selected) PrimarySelectedFill else GlobalBackground)
            .border(1.dp, if (selected) PrimarySelectedOutline else OutlineSubtle, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
            val aspect = option.aspect(videoAspect).coerceIn(0.4f, 2.5f)
            Box(
                modifier = Modifier
                    .aspectRatio(aspect, matchHeightConstraintsFirst = aspect < 1f)
                    .border(1.8.dp, if (selected) TextAndIconWhite else TextMuted, RoundedCornerShape(3.dp))
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            option.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TextAndIconWhite else TextMuted,
            maxLines = 1
        )
    }
}

// ------------------------------------------------------------------ trim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrimPanel(
    durationMs: Long,
    startMs: Long,
    endMs: Long,
    positionMs: Long,
    onChange: (startMs: Long, endMs: Long) -> Unit,
    onReset: () -> Unit
) {
    val total = durationMs.coerceAtLeast(1L).toFloat()
    val minGap = MIN_TRIM_MS.coerceAtMost(durationMs)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCardBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(preciseTime(startMs), style = MaterialTheme.typography.bodyMedium, color = TextAndIconWhite)
            Text(
                text = "Keeps ${preciseTime(endMs - startMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(preciseTime(endMs), style = MaterialTheme.typography.bodyMedium, color = TextAndIconWhite)
        }
        RangeSlider(
            value = startMs / total..endMs / total,
            onValueChange = { range ->
                var newStart = (range.start * total).toLong()
                var newEnd = (range.endInclusive * total).toLong()
                // Whichever handle is moving stops short of the other one
                if (newEnd - newStart < minGap) {
                    if (newStart != startMs) newStart = (newEnd - minGap).coerceAtLeast(0L)
                    else newEnd = (newStart + minGap).coerceAtMost(durationMs)
                }
                onChange(newStart, newEnd)
            },
            startThumb = { TrimHandle() },
            endThumb = { TrimHandle() },
            track = { state ->
                val from = state.activeRangeStart
                val to = state.activeRangeEnd
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                ) {
                    val y = size.height / 2
                    drawLine(Color(0xFF4A4C51), Offset(0f, y), Offset(size.width, y), size.height, StrokeCap.Round)
                    drawLine(PrimaryButtonColor, Offset(size.width * from, y), Offset(size.width * to, y), size.height, StrokeCap.Round)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val canStartHere = positionMs + minGap <= endMs
            val canEndHere = positionMs - minGap >= startMs
            StudioChip(text = "Start here", selected = false, enabled = canStartHere, onClick = { onChange(positionMs, endMs) })
            StudioChip(text = "End here", selected = false, enabled = canEndHere, onClick = { onChange(startMs, positionMs) })
            Spacer(modifier = Modifier.weight(1f))
            TextButton(shape = RoundedCornerShape(6.dp), onClick = onReset, enabled = startMs > 0L || endMs < durationMs) {
                Text("Reset", color = if (startMs > 0L || endMs < durationMs) PrimaryButtonColor else TextFaint)
            }
        }
    }
}

@Composable
private fun TrimHandle() {
    Box(
        modifier = Modifier
            .size(width = 14.dp, height = 26.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(TextAndIconWhite)
    )
}

private const val MIN_TRIM_MS = 1000L

// ------------------------------------------------------------------ audio

@Composable
fun AudioPanel(
    audio: ProjectAudio,
    busy: Boolean,
    onOriginalVolume: (Float) -> Unit,
    onPickVoiceOver: () -> Unit,
    onVoiceOverVolume: (Float) -> Unit,
    onRemoveVoiceOver: () -> Unit,
    onPickMusic: () -> Unit,
    onMusicVolume: (Float) -> Unit,
    onRemoveMusic: () -> Unit,
    onRegenerateCaptions: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                TrackHeader(
                    icon = if (audio.originalVolume > 0f) AppIcons.Volume2 else AppIcons.VolumeX,
                    title = "Video sound",
                    detail = if (audio.originalVolume > 0f) "The sound recorded with the video" else "Muted, left out of the export"
                )
                VolumeRow(audio.originalVolume, onOriginalVolume)
            }
        }
        TrackCard(
            icon = AppIcons.Mic,
            title = "Voice-over",
            emptyDetail = "Add narration, or mute the video sound to replace it",
            track = audio.voiceOver,
            busy = busy,
            onPick = onPickVoiceOver,
            onVolume = onVoiceOverVolume,
            onRemove = onRemoveVoiceOver
        )
        TrackCard(
            icon = AppIcons.Music,
            title = "Music",
            emptyDetail = "Plays behind the video and repeats until it ends",
            track = audio.music,
            busy = busy,
            onPick = onPickMusic,
            onVolume = onMusicVolume,
            onRemove = onRemoveMusic
        )
        SecondaryButton(
            text = "Regenerate captions",
            onClick = onRegenerateCaptions,
            modifier = Modifier.fillMaxWidth(),
            icon = AppIcons.RefreshCw
        )
        Text(
            text = if (audio.voiceOver != null) "Makes new captions from the voice-over." else "Makes new captions from the video sound.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun TrackHeader(icon: ImageVector, title: String, detail: String, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SurfaceRaised),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = TextAndIconWhite, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = TextAndIconWhite)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        trailing()
    }
}

@Composable
private fun VolumeRow(volume: Float, onVolume: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        StudioSlider(value = volume, onValueChange = onVolume, modifier = Modifier.weight(1f))
        Text(
            text = "${(volume * 100).roundToInt()}%",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextAndIconWhite,
            modifier = Modifier.width(44.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun TrackCard(
    icon: ImageVector,
    title: String,
    emptyDetail: String,
    track: AudioTrack?,
    busy: Boolean,
    onPick: () -> Unit,
    onVolume: (Float) -> Unit,
    onRemove: () -> Unit
) {
    StudioCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            TrackHeader(icon = icon, title = title, detail = track?.name ?: emptyDetail) {
                if (track == null) {
                    TextButton(shape = RoundedCornerShape(6.dp), onClick = onPick, enabled = !busy) {
                        Text(if (busy) "Adding" else "Add", color = if (busy) TextFaint else PrimaryButtonColor)
                    }
                } else {
                    IconButton(onClick = onPick, enabled = !busy) {
                        Icon(AppIcons.RefreshCw, contentDescription = "Choose another file", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onRemove) {
                        Icon(AppIcons.Trash2, contentDescription = "Remove $title", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (track != null) VolumeRow(track.volume, onVolume)
        }
    }
}

// ------------------------------------------------------------------ saved style templates

@Composable
fun TemplatesRow(
    templates: List<StyleTemplate>,
    onSaveCurrent: () -> Unit,
    onApply: (StyleTemplate) -> Unit,
    onDelete: (StyleTemplate) -> Unit
) {
    Column {
        Text("My templates", style = MaterialTheme.typography.labelLarge, color = TextMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioChip(text = "Save this look", selected = false, onClick = onSaveCurrent, icon = AppIcons.BookmarkPlus)
            templates.forEach { template ->
                val shape = RoundedCornerShape(10.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(shape)
                        .background(SurfaceRaised)
                        .clickable { onApply(template) }
                        .padding(start = 12.dp)
                ) {
                    Text(template.name, style = MaterialTheme.typography.labelLarge, color = TextAndIconWhite, maxLines = 1)
                    IconButton(onClick = { onDelete(template) }, modifier = Modifier.size(34.dp)) {
                        Icon(AppIcons.X, contentDescription = "Delete ${template.name}", tint = TextMuted, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
