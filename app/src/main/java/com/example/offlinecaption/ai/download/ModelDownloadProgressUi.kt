package com.example.offlinecaption.ai.download

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Locale

// STRICT 4-COLOR PALETTE ENFORCEMENT
private val GlobalBackground = Color(0xFF17191D)
private val SurfaceCardBackground = Color(0xFF313339)
private val PrimaryButtonColor = Color(0xFF2A5ED0)
private val TextAndIconWhite = Color(0xFFFFFFFF)

/**
 * Screen 2 / Phase 3: Model Download Confirmation Dialog.
 *
 * Displays:
 * - Selected Language & Model Variant
 * - Actual download size ("190 MB — one-time download")
 * - Clear explanation: "This model will be stored on your device. After the download finishes, transcription can run offline without downloading the model again."
 * - Cancel and Download buttons.
 *
 * Strict UI Rules:
 * - Background: #17191d
 * - Card: #313339 (0dp elevation, 0dp stroke/border)
 * - Progress Bar: #2a5ed0
 * - Text: #ffffff
 */
@Composable
fun ModelDownloadConfirmDialog(
    languageDisplayName: String,
    modelName: String,
    modelSizeDisplay: String,
    onConfirmDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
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
                    Icon(
                        imageVector = Icons.Outlined.CloudDownload,
                        contentDescription = null,
                        tint = PrimaryButtonColor,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = "Download $languageDisplayName?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Badge: Size & One-time note
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlobalBackground)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Storage,
                            contentDescription = null,
                            tint = PrimaryButtonColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$modelSizeDisplay — one-time download",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextAndIconWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Model name
                Text(
                    text = modelName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = TextAndIconWhite.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Explanation
                Text(
                    text = "This model will be stored on your device. After the download finishes, transcription can run offline without downloading the model again.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextAndIconWhite.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons (Cancel and Download)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            color = TextAndIconWhite.copy(alpha = 0.75f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onConfirmDownload,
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
                            text = "Download",
                            color = TextAndIconWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Production-ready Composable Dialog displaying real-time model download percentage,
 * byte sizes, and download speed.
 *
 * Strict UI Rules:
 * - Background: #17191d
 * - Card: #313339 (0dp elevation, 0dp stroke/border)
 * - Progress Bar: #2a5ed0
 * - Text: #ffffff
 */
@Composable
fun ModelDownloadProgressDialog(
    state: ModelDownloadState,
    languageDisplayName: String = "Hindi",
    onDismissRequest: () -> Unit = {},
    onCancel: () -> Unit = onDismissRequest
) {
    if (state is ModelDownloadState.Idle) return

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = state !is ModelDownloadState.Downloading,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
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
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(GlobalBackground),
                    contentAlignment = Alignment.Center
                ) {
                    when (state) {
                        is ModelDownloadState.Completed -> {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        is ModelDownloadState.Error -> {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                tint = PrimaryButtonColor,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = when (state) {
                        is ModelDownloadState.Completed -> "Model Downloaded!"
                        is ModelDownloadState.Error -> "Download Failed"
                        else -> "Downloading $languageDisplayName AI Model"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle / Description
                Text(
                    text = when (state) {
                        is ModelDownloadState.Connecting -> state.message
                        is ModelDownloadState.Downloading -> "Step ${state.currentStep} of ${state.totalSteps}: ${state.currentFileName}"
                        is ModelDownloadState.Completed -> "AI Speech Model ($languageDisplayName) is ready for 100% offline transcription."
                        is ModelDownloadState.Error -> state.message
                        else -> "Preparing download…"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextAndIconWhite.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Progress Indicator
                when (state) {
                    is ModelDownloadState.Connecting -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PrimaryButtonColor,
                            trackColor = GlobalBackground
                        )
                    }

                    is ModelDownloadState.Downloading -> {
                        val animatedProgress by animateFloatAsState(
                            targetValue = state.progress,
                            animationSpec = tween(150),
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

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stats Row: Percentage and Downloaded MB
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${(state.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryButtonColor
                            )

                            val mbDownloaded = state.bytesDownloaded / (1024f * 1024f)
                            val mbTotal = state.totalBytes / (1024f * 1024f)
                            val sizeText = if (state.totalBytes > 0) {
                                String.format(Locale.US, "%.1f / %.1f MB", mbDownloaded, mbTotal)
                            } else {
                                String.format(Locale.US, "%.1f MB", mbDownloaded)
                            }

                            Text(
                                text = sizeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextAndIconWhite.copy(alpha = 0.8f)
                            )
                        }

                        // Speed indicator
                        if (state.speedBytesPerSec > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val speedKb = state.speedBytesPerSec / 1024f
                            val speedText = if (speedKb >= 1024) {
                                String.format(Locale.US, "Speed: %.1f MB/s", speedKb / 1024f)
                            } else {
                                String.format(Locale.US, "Speed: %.0f KB/s", speedKb)
                            }
                            Text(
                                text = speedText,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextAndIconWhite.copy(alpha = 0.6f)
                            )
                        }
                    }

                    is ModelDownloadState.Completed -> {
                        LinearProgressIndicator(
                            progress = { 1.0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF00E676),
                            trackColor = GlobalBackground
                        )
                    }

                    is ModelDownloadState.Error -> {
                        LinearProgressIndicator(
                            progress = { 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFFFF5252),
                            trackColor = GlobalBackground
                        )
                    }

                    else -> {}
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                when (state) {
                    is ModelDownloadState.Completed -> {
                        Button(
                            onClick = onDismissRequest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryButtonColor,
                                contentColor = TextAndIconWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold, color = TextAndIconWhite)
                        }
                    }

                    is ModelDownloadState.Error -> {
                        Button(
                            onClick = onDismissRequest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryButtonColor,
                                contentColor = TextAndIconWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Close", fontWeight = FontWeight.Bold, color = TextAndIconWhite)
                        }
                    }

                    else -> {
                        TextButton(
                            onClick = onCancel,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Cancel Download",
                                color = TextAndIconWhite.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
