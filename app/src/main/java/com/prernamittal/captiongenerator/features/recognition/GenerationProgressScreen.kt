package com.prernamittal.captiongenerator.features.recognition

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.prernamittal.captiongenerator.R
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerationProgressScreen(
    projectId: String,
    viewModel: CaptionGenerationViewModel,
    onBack: () -> Unit,
    onNavigateToEditor: (projectId: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Kick off generation as soon as this screen is shown
    LaunchedEffect(projectId) {
        viewModel.startGeneration()
    }

    // Navigate to editor automatically when generation completes
    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            val doneId = uiState.completedProjectId ?: projectId
            onNavigateToEditor(doneId)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.overallProgress,
        animationSpec = tween(durationMillis = 400),
        label = "progress_anim"
    )

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GlobalBackground),
                title = {
                    Text(
                        text = if (uiState.isComplete) "Captions Ready!" else "Generating Captions",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.cancelGeneration()
                            onBack()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextAndIconWhite
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Main Progress Card ──────────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(72.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    uiState.isComplete -> Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = PrimaryButtonColor,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    uiState.isError -> Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFE57373),
                                        modifier = Modifier.size(44.dp)
                                    )
                                    else -> {
                                        val composition by rememberLottieComposition(
                                            LottieCompositionSpec.RawRes(R.raw.loading)
                                        )
                                        LottieAnimation(
                                            composition = composition,
                                            iterations = LottieConstants.IterateForever,
                                            modifier = Modifier.size(72.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = when {
                                    uiState.isComplete -> "${uiState.segmentsCreated} captions generated!"
                                    uiState.isError -> "Generation Failed"
                                    else -> uiState.stageMessage
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    uiState.isError -> Color(0xFFE57373)
                                    else -> TextAndIconWhite
                                },
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = when {
                                    uiState.isError -> uiState.errorMessage ?: "Please try again."
                                    uiState.isComplete -> "${uiState.wordsFound} words • ${uiState.audioDurationMs / 1000}s audio • Offline"
                                    else -> "Transcribing on your device • Zero data leaves your phone"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextAndIconWhite.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )

                            if (!uiState.isError && !uiState.isComplete) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "The longer the video, the longer it takes. Please wait…",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextAndIconWhite,
                                    textAlign = TextAlign.Center
                                )
                            }

                            if (!uiState.isError) {
                                Spacer(modifier = Modifier.height(18.dp))
                                val percentInt = (animatedProgress * 100).toInt().coerceIn(0, 100)
                                val shimmerTransition = rememberInfiniteTransition(label = "progressShimmer")
                                val shimmerAlpha by shimmerTransition.animateFloat(
                                    initialValue = 0.78f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(durationMillis = 900, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "shimmerAlpha"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (uiState.isComplete) "Completed" else "Overall Progress",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = TextAndIconWhite.copy(alpha = 0.65f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(PrimaryButtonColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$percentInt%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF7FB2FF)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(GlobalBackground)
                                        .border(
                                            width = 0.5.dp,
                                            color = TextAndIconWhite.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                ) {
                                    val fraction = animatedProgress.coerceIn(0.02f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(
                                                brush = Brush.horizontalGradient(
                                                    colors = if (uiState.isComplete) {
                                                        listOf(PrimaryButtonColor, Color(0xFF00E676))
                                                    } else {
                                                        listOf(
                                                            PrimaryButtonColor.copy(alpha = shimmerAlpha),
                                                            Color(0xFF4F8BFF),
                                                            Color(0xFF00E5FF)
                                                        )
                                                    }
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Pipeline Stages Status ──────────────────────────────────
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Offline Pipeline",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextAndIconWhite
                            )

                            PipelineStageRow(
                                title = "1. Audio Extraction",
                                subtitle = "16kHz mono WAV via FFmpeg",
                                icon = Icons.Outlined.Audiotrack,
                                isComplete = uiState.isAudioExtracted,
                                isInProgress = uiState.stage == PipelineStage.EXTRACTING_AUDIO
                            )
                            PipelineStageRow(
                                title = "2. Language Setup",
                                subtitle = "Language pack loaded from your device",
                                icon = Icons.Outlined.Memory,
                                isComplete = uiState.isModelLoaded,
                                isInProgress = uiState.stage == PipelineStage.LOADING_MODEL
                            )
                            PipelineStageRow(
                                title = "3. AI Transcription",
                                subtitle = "Word-by-word timestamps extraction",
                                icon = Icons.Outlined.RecordVoiceOver,
                                isComplete = uiState.isInferenceComplete,
                                isInProgress = uiState.isInferenceRunning
                            )
                            PipelineStageRow(
                                title = "4. Segment Construction",
                                subtitle = "Grouping words into readable subtitle lines",
                                icon = Icons.Outlined.Timeline,
                                isComplete = uiState.isSegmentsComplete,
                                isInProgress = uiState.isSegmentsBuilding
                            )
                        }
                    }
                }

                // ── Stats Card (visible when complete) ─────────────────────
                if (uiState.isComplete) {
                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(animationSpec = tween(400)),
                            exit = fadeOut()
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    StatChip(
                                        label = "Segments",
                                        value = "${uiState.segmentsCreated}",
                                        icon = Icons.Outlined.AutoAwesome
                                    )
                                    StatChip(
                                        label = "Words",
                                        value = "${uiState.wordsFound}",
                                        icon = Icons.Outlined.RecordVoiceOver
                                    )
                                    StatChip(
                                        label = "Duration",
                                        value = "${uiState.audioDurationMs / 1000}s",
                                        icon = Icons.Outlined.Timeline
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Bottom Action Buttons ───────────────────────────────────────
            when {
                uiState.isError -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.cancelGeneration(); onBack() },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Close, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Go Back", color = TextAndIconWhite)
                        }
                        Button(
                            onClick = { viewModel.startGeneration() },
                            modifier = Modifier.weight(1.5f).height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextAndIconWhite
                            )
                        }
                    }
                }

                uiState.isComplete -> {
                    Button(
                        onClick = { onNavigateToEditor(uiState.completedProjectId ?: projectId) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonColor),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = TextAndIconWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Open Caption Editor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite
                        )
                    }
                }

                else -> {
                    OutlinedButton(
                        onClick = { viewModel.cancelGeneration(); onBack() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Close, null, modifier = Modifier.size(18.dp), tint = TextAndIconWhite)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel", color = TextAndIconWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStageRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isComplete: Boolean,
    isInProgress: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isComplete -> Color.Transparent
                        isInProgress -> PrimaryButtonColor.copy(alpha = 0.12f)
                        else -> SurfaceCardBackground
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isInProgress -> CircularProgressIndicator(
                    color = PrimaryButtonColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                isComplete -> Image(
                    painter = painterResource(id = R.drawable.check_mark),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    contentScale = ContentScale.Fit
                )
                else -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextAndIconWhite.copy(alpha = 0.35f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isInProgress) FontWeight.Bold else FontWeight.Medium
                ),
                color = when {
                    isInProgress -> PrimaryButtonColor
                    isComplete -> TextAndIconWhite
                    else -> TextAndIconWhite.copy(alpha = 0.45f)
                }
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextAndIconWhite.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(PrimaryButtonColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryButtonColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextAndIconWhite
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextAndIconWhite.copy(alpha = 0.6f)
        )
    }
}
