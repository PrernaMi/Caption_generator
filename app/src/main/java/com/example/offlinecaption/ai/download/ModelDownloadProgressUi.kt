package com.example.offlinecaption.ai.download

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinecaption.core.theme.GlobalBackground
import com.example.offlinecaption.core.theme.PrimaryButtonColor
import com.example.offlinecaption.core.theme.SurfaceCardBackground
import com.example.offlinecaption.core.theme.TextAndIconWhite

/**
 * Download Progress UI for AI Models (e.g. IndicConformer int8 ONNX)
 *
 * Strict Design System:
 * - Background: #17191d (GlobalBackground)
 * - Progress Bar: #2a5ed0 (PrimaryButtonColor) with track #313339 (SurfaceCardBackground)
 * - All Text and Icons: #ffffff (TextAndIconWhite)
 * - Cards: 0dp elevation, 0dp border/stroke
 */
@Composable
fun ModelDownloadProgressScreen(
    modelName: String = "IndicConformer int8 ONNX",
    downloadState: ModelDownloadState,
    onCancel: () -> Unit = {},
    onRetry: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(GlobalBackground),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (downloadState) {
                        is ModelDownloadState.Completed -> Icons.Outlined.CheckCircle
                        is ModelDownloadState.Error -> Icons.Outlined.ErrorOutline
                        is ModelDownloadState.Extracting -> Icons.Outlined.FolderZip
                        else -> Icons.Outlined.CloudDownload
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TextAndIconWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Model Title
                Text(
                    text = modelName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "On-Device Neural Speech Recognition",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextAndIconWhite.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Progress Bar (#2a5ed0 indicator, #313339 / GlobalBackground track)
                when (downloadState) {
                    is ModelDownloadState.Downloading -> {
                        val animatedProgress by animateFloatAsState(
                            targetValue = downloadState.progress,
                            label = "DownloadProgress"
                        )

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${(downloadState.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextAndIconWhite
                            )

                            val downloadedMb = downloadState.bytesDownloaded / (1024f * 1024f)
                            val totalMb = downloadState.totalBytes / (1024f * 1024f)
                            Text(
                                text = if (downloadState.totalBytes > 0) {
                                    String.format("%.1f MB / %.1f MB", downloadedMb, totalMb)
                                } else {
                                    String.format("%.1f MB", downloadedMb)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextAndIconWhite.copy(alpha = 0.8f)
                            )
                        }

                        if (downloadState.speedBytesPerSec > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val speedKb = downloadState.speedBytesPerSec / 1024f
                            val speedMb = speedKb / 1024f
                            Text(
                                text = if (speedMb >= 1f) {
                                    String.format("Speed: %.2f MB/s", speedMb)
                                } else {
                                    String.format("Speed: %.0f KB/s", speedKb)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextAndIconWhite.copy(alpha = 0.65f),
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }

                    is ModelDownloadState.Extracting -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Extracting Model Files...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextAndIconWhite
                        )
                        Text(
                            text = "Unpacking ${downloadState.currentEntry}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextAndIconWhite.copy(alpha = 0.65f),
                            maxLines = 1
                        )
                    }

                    is ModelDownloadState.Connecting -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = downloadState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextAndIconWhite.copy(alpha = 0.8f)
                        )
                    }

                    is ModelDownloadState.Completed -> {
                        LinearProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Model Ready For Offline Recognition",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite
                        )
                    }

                    is ModelDownloadState.Error -> {
                        Text(
                            text = "Download Failed",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = downloadState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextAndIconWhite.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center
                        )
                    }

                    ModelDownloadState.Idle -> {
                        Text(
                            text = "Ready to download offline model",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextAndIconWhite.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (downloadState) {
                        is ModelDownloadState.Completed -> {
                            Button(
                                onClick = onContinue,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryButtonColor,
                                    contentColor = TextAndIconWhite
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Continue",
                                    color = TextAndIconWhite,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        is ModelDownloadState.Error -> {
                            Button(
                                onClick = onRetry,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryButtonColor,
                                    contentColor = TextAndIconWhite
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Retry",
                                    color = TextAndIconWhite,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Button(
                                onClick = onCancel,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlobalBackground,
                                    contentColor = TextAndIconWhite
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Cancel",
                                    color = TextAndIconWhite,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        else -> {
                            Button(
                                onClick = onCancel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlobalBackground,
                                    contentColor = TextAndIconWhite
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Cancel",
                                    color = TextAndIconWhite,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
