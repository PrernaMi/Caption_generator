package com.prernamittal.captiongenerator.ai.download

import androidx.compose.animation.core.animateFloatAsState
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.ButtonFill
import com.prernamittal.captiongenerator.core.theme.DangerSoft
import com.prernamittal.captiongenerator.core.theme.PercentProgressBar
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.StudioConfirmDialog
import com.prernamittal.captiongenerator.core.theme.StudioDialog
import com.prernamittal.captiongenerator.core.theme.SuccessGreen
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextMuted
import java.util.Locale

/** Asks before a language pack is downloaded, and says how large it is. */
@Composable
fun ModelDownloadConfirmDialog(
    languageDisplayName: String,
    modelSizeDisplay: String,
    onConfirmDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    StudioConfirmDialog(
        title = "Download $languageDisplayName?",
        message = "$modelSizeDisplay, downloaded once. After that, captions for this language work without internet.",
        confirmLabel = "Download",
        icon = AppIcons.Download,
        onConfirm = onConfirmDownload,
        onDismiss = onDismiss
    )
}

/** Shows a language pack download as it runs, then its result. Back does not close a running download. */
@Composable
fun ModelDownloadProgressDialog(
    state: ModelDownloadState,
    languageDisplayName: String = "Hindi",
    onDismissRequest: () -> Unit = {},
    onCancel: () -> Unit = onDismissRequest
) {
    if (state is ModelDownloadState.Idle) return

    StudioDialog(
        onDismiss = onDismissRequest,
        dismissOnBack = state !is ModelDownloadState.Downloading,
        dismissOnOutside = false
    ) {
        val accent = when (state) {
            is ModelDownloadState.Completed -> SuccessGreen
            is ModelDownloadState.Error -> DangerSoft
            else -> AccentOnDark
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = when (state) {
                        is ModelDownloadState.Completed -> AppIcons.Check
                        is ModelDownloadState.Error -> AppIcons.CircleAlert
                        else -> AppIcons.Download
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (state) {
                        is ModelDownloadState.Completed -> "Download complete"
                        is ModelDownloadState.Error -> "Download failed"
                        else -> "Downloading $languageDisplayName"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextAndIconWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (state) {
                        is ModelDownloadState.Connecting -> state.message
                        is ModelDownloadState.Downloading -> "Step ${state.currentStep} of ${state.totalSteps}"
                        is ModelDownloadState.Completed -> "$languageDisplayName captions now work without internet."
                        is ModelDownloadState.Error -> state.message
                        else -> "Preparing download"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        when (state) {
            is ModelDownloadState.Connecting -> {
                Spacer(modifier = Modifier.height(20.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = AccentOnDark,
                    trackColor = SurfaceRaised
                )
            }

            is ModelDownloadState.Downloading -> {
                val animatedProgress by animateFloatAsState(
                    targetValue = state.progress,
                    animationSpec = tween(150),
                    label = "DownloadProgress"
                )
                Spacer(modifier = Modifier.height(14.dp))
                PercentProgressBar(progress = animatedProgress, activeColor = AccentOnDark)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    val mbDownloaded = state.bytesDownloaded / (1024f * 1024f)
                    val mbTotal = state.totalBytes / (1024f * 1024f)
                    Text(
                        text = if (state.totalBytes > 0) {
                            String.format(Locale.US, "%.1f of %.1f MB", mbDownloaded, mbTotal)
                        } else {
                            String.format(Locale.US, "%.1f MB", mbDownloaded)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.speedBytesPerSec > 0) {
                        val speedKb = state.speedBytesPerSec / 1024f
                        Text(
                            text = if (speedKb >= 1024) {
                                String.format(Locale.US, "%.1f MB/s", speedKb / 1024f)
                            } else {
                                String.format(Locale.US, "%.0f KB/s", speedKb)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            else -> {}
        }

        Spacer(modifier = Modifier.height(20.dp))
        when (state) {
            is ModelDownloadState.Completed ->
                PrimaryButton("Done", onClick = onDismissRequest, modifier = Modifier.fillMaxWidth())

            is ModelDownloadState.Error ->
                SecondaryButton("Close", onClick = onDismissRequest, modifier = Modifier.fillMaxWidth())

            else ->
                SecondaryButton("Cancel download", onClick = onCancel, modifier = Modifier.fillMaxWidth())
        }
    }
}
