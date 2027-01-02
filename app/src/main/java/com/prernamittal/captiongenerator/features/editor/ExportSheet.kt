package com.prernamittal.captiongenerator.features.editor

import androidx.compose.foundation.background
import com.prernamittal.captiongenerator.core.theme.BrandPrimaryLight
import com.prernamittal.captiongenerator.core.theme.BrandPrimary
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Canvas
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.StudioChip
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.TextMuted
import com.prernamittal.captiongenerator.domain.models.ExportCodec
import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.ExportQuality
import com.prernamittal.captiongenerator.domain.models.ExportResolution
import com.prernamittal.captiongenerator.media.rendering.ExportSupport
import android.net.Uri
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.domain.models.FrameSize
import com.prernamittal.captiongenerator.features.importvideo.VideoThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private val FRAME_RATES = listOf(30, 60)

/** What the export sheet shows. */
sealed interface ExportPhase {
    data object Settings : ExportPhase
    data class Exporting(val progress: Float) : ExportPhase
    data class Done(val videoUri: String) : ExportPhase
}

/**
 * Bottom sheet for the whole export. It first lets the user pick size, frame rate, quality and codec
 * (sizes and codecs this phone cannot encode are greyed out), then shows the progress, then the
 * finished video. It cannot be closed while the export runs, only cancelled.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    projectId: String,
    sourceWidth: Int,
    sourceHeight: Int,
    durationMs: Long,
    phase: ExportPhase,
    onDismiss: () -> Unit,
    onExport: (ExportConfiguration) -> Unit,
    onCancelExport: () -> Unit,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onMakeAnother: () -> Unit
) {
    var resolution by rememberSaveable { mutableStateOf(ExportResolution.FHD_1080P) }
    var frameRate by rememberSaveable { mutableStateOf(30) }
    var quality by rememberSaveable { mutableStateOf(ExportQuality.HIGH) }
    var codec by rememberSaveable { mutableStateOf(ExportCodec.H264) }

    val availableCodecs = remember { ExportCodec.entries.filter { ExportSupport.hasEncoder(it) } }
    val availableSizes = remember(codec, sourceWidth, sourceHeight) {
        ExportResolution.entries.filter {
            ExportSupport.canEncode(codec, it.frameFor(sourceWidth, sourceHeight))
        }
    }
    // After a codec change the chosen size may no longer be possible: fall back to the largest that is
    val shownResolution = when {
        resolution in availableSizes || availableSizes.isEmpty() -> resolution
        else -> availableSizes.lastOrNull { it.height <= resolution.height } ?: availableSizes.first()
    }

    val config = ExportConfiguration(
        projectId = projectId,
        resolution = shownResolution,
        frameRate = frameRate,
        quality = quality,
        codec = codec
    )
    val frame = shownResolution.frameFor(sourceWidth, sourceHeight)

    val exporting by rememberUpdatedState(phase is ExportPhase.Exporting)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !exporting }
    )

    ModalBottomSheet(
        onDismissRequest = { if (!exporting) onDismiss() },
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !exporting),
        containerColor = GlobalBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(TextFaint)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            when (phase) {
                is ExportPhase.Exporting -> ExportingContent(phase.progress, onCancelExport)
                is ExportPhase.Done -> DoneContent(
                    videoUri = phase.videoUri,
                    frame = frame,
                    onPlay = onPlay,
                    onShare = onShare,
                    onMakeAnother = onMakeAnother
                )
                ExportPhase.Settings -> {
                    Text(
                        text = "Export video",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    StudioCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OptionRow(label = "Size") {
                                ExportResolution.entries.forEach { option ->
                                    StudioChip(
                                        text = option.shortLabel,
                                        selected = option == shownResolution,
                                        enabled = availableSizes.isEmpty() || option in availableSizes,
                                        onClick = { resolution = option }
                                    )
                                }
                            }
                            OptionRow(label = "FPS") {
                                FRAME_RATES.forEach { option ->
                                    StudioChip(
                                        text = option.toString(),
                                        selected = option == frameRate,
                                        onClick = { frameRate = option }
                                    )
                                }
                            }
                            Text(
                                text = "The video keeps its own frame rate if that is lower.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            OptionRow(label = "Quality") {
                                ExportQuality.entries.forEach { option ->
                                    StudioChip(
                                        text = option.label,
                                        selected = option == quality,
                                        onClick = { quality = option }
                                    )
                                }
                            }
                            OptionRow(label = "Codec") {
                                ExportCodec.entries.forEach { option ->
                                    StudioChip(
                                        text = option.label,
                                        selected = option == codec,
                                        enabled = availableCodecs.isEmpty() || option in availableCodecs,
                                        onClick = { codec = option }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${frame.width} × ${frame.height}, ${formatDuration(durationMs)}, " +
                            "up to ${formatMegabytes(config.estimatedMaxBytes(frame, durationMs))}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextAndIconWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryButton(
                        text = "Export to gallery",
                        onClick = { onExport(config) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportingContent(progress: Float, onCancel: () -> Unit) {
    val shown = progress.coerceIn(0f, 1f)
    Text(
        text = "Exporting",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = TextAndIconWhite
    )
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = "${(shown * 100).toInt()}%",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color = TextAndIconWhite
    )
    Spacer(modifier = Modifier.height(10.dp))
    LinearProgressIndicator(
        progress = { shown },
        modifier = Modifier.fillMaxWidth(),
        color = AccentOnDark,
        trackColor = SurfaceRaised
    )
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = "Keep the app open until the export finishes. Longer videos take longer.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextAndIconWhite
    )
    Spacer(modifier = Modifier.height(14.dp))
    SecondaryButton(text = "Cancel export", onClick = onCancel, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun DoneContent(
    videoUri: String,
    frame: FrameSize,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onMakeAnother: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val fileBytes by produceState(initialValue = 0L, videoUri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openFileDescriptor(Uri.parse(videoUri), "r")?.use { it.statSize }
            }.getOrNull() ?: 0L
        }
    }
    val aspect = frame.width.toFloat() / frame.height
    val pictureShape = RoundedCornerShape(16.dp)

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // The finished video: a tap plays it. The tick sits half over its bottom edge
        Box(contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .padding(bottom = 22.dp)
                    .then(
                        if (aspect < 1f) Modifier.height(200.dp).aspectRatio(aspect, matchHeightConstraintsFirst = true)
                        else Modifier.width(240.dp).aspectRatio(aspect)
                    )
                    .clip(pictureShape)
                    .background(SurfaceRaised)
                    .border(1.dp, OutlineSubtle, pictureShape)
                    .clickable(onClickLabel = "Play the video", onClick = onPlay),
                contentAlignment = Alignment.Center
            ) {
                VideoThumbnail(videoUri = videoUri)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Play,
                        contentDescription = null,
                        tint = TextAndIconWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            DoneTick()
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Your video is ready",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextAndIconWhite
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = buildString {
                append("Saved to gallery  ·  ${frame.width} × ${frame.height}")
                if (fileBytes > 0) append("  ·  ${formatMegabytes(fileBytes)}")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(text = "Play", icon = AppIcons.Play, onClick = onPlay, modifier = Modifier.weight(1f))
            PrimaryButton(text = "Share", icon = AppIcons.Share, onClick = onShare, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        SecondaryButton(
            text = "Make another",
            icon = AppIcons.RefreshCw,
            onClick = onMakeAnother,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Success mark: a bold tick on a brand-coloured disc, ringed in the sheet colour so it reads as cut into the picture. */
@Composable
private fun DoneTick() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(GlobalBackground)
            .padding(4.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(BrandPrimaryLight, BrandPrimary))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val tick = Path().apply {
                moveTo(size.width * 0.10f, size.height * 0.54f)
                lineTo(size.width * 0.39f, size.height * 0.82f)
                lineTo(size.width * 0.92f, size.height * 0.22f)
            }
            drawPath(
                path = tick,
                color = Color.White,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/** A setting's name on the left and its choices on the right. */
@Composable
private fun OptionRow(label: String, choices: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 1,
            softWrap = false
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End)
        ) { choices() }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    return String.format(Locale.US, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}

private fun formatMegabytes(bytes: Long): String =
    String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
