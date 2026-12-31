package com.prernamittal.captiongenerator.features.recognition

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.ButtonFill
import com.prernamittal.captiongenerator.core.theme.DangerRed
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.OnButtonFill
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.SecondaryButton
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.TextMuted

/**
 * Shown while captions are made from a video: a progress ring, the step that is running, and the
 * list of steps. It opens the editor by itself when the captions are ready.
 */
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
    val leave = {
        viewModel.cancelGeneration()
        onBack()
    }

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GlobalBackground),
                title = {
                    Text(
                        text = if (uiState.isComplete) "Captions ready" else "Generating captions",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextAndIconWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = leave, modifier = Modifier.size(48.dp)) {
                        Icon(imageVector = AppIcons.ArrowLeft, contentDescription = "Back", tint = TextAndIconWhite)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(20.dp))
                ProgressRing(progress = animatedProgress, isComplete = uiState.isComplete, isError = uiState.isError)
                Spacer(Modifier.height(22.dp))

                Text(
                    text = headline(uiState),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextAndIconWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        uiState.isError -> uiState.errorMessage ?: "Please try again."
                        uiState.isComplete -> "${uiState.segmentsCreated} captions, ${uiState.wordsFound} words"
                        else -> "Longer videos take longer. Keep the app open."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                if (!uiState.isError) {
                    Spacer(Modifier.height(14.dp))
                    OfflineNote()
                }

                Spacer(Modifier.height(26.dp))
                StepsCard(uiState)
                Spacer(Modifier.height(12.dp))
            }

            when {
                uiState.isError -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    SecondaryButton(text = "Go back", onClick = leave, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Try again",
                        onClick = { viewModel.startGeneration() },
                        modifier = Modifier.weight(1f),
                        icon = AppIcons.RefreshCw
                    )
                }
                uiState.isComplete -> PrimaryButton(
                    text = "Open editor",
                    onClick = { onNavigateToEditor(uiState.completedProjectId ?: projectId) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = AppIcons.Pencil
                )
                else -> SecondaryButton(text = "Cancel", onClick = leave, modifier = Modifier.fillMaxWidth(), icon = AppIcons.X)
            }
        }
    }
}

private fun headline(state: GenerationUiState): String = when (state.stage) {
    PipelineStage.ERROR -> "Captions could not be made"
    PipelineStage.COMPLETE -> "Captions ready"
    PipelineStage.EXTRACTING_AUDIO -> "Reading the audio"
    PipelineStage.LOADING_MODEL -> "Loading the language"
    PipelineStage.RUNNING_INFERENCE -> "Writing the captions"
    PipelineStage.BUILDING_SEGMENTS -> "Splitting into lines"
    PipelineStage.IDLE -> "Getting ready"
}

/** The big ring: how far the whole job is, with the percent in the middle. */
@Composable
private fun ProgressRing(progress: Float, isComplete: Boolean, isError: Boolean) {
    val ringColor = if (isError) DangerRed else AccentOnDark
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(156.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = SurfaceRaised,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke)
            )
            val shown = if (isError) 1f else progress.coerceIn(0f, 1f)
            if (shown > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * shown,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        when {
            isError -> Icon(AppIcons.CircleAlert, contentDescription = null, tint = DangerRed, modifier = Modifier.size(44.dp))
            isComplete -> Icon(AppIcons.Check, contentDescription = null, tint = AccentOnDark, modifier = Modifier.size(52.dp))
            else -> Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${(progress * 100).toInt().coerceIn(0, 100)}",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 44.sp),
                    color = TextAndIconWhite
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 2.dp, bottom = 7.dp)
                )
            }
        }
    }
}

/** Tells the user that the video stays on the phone. */
@Composable
private fun OfflineNote() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SurfaceCardBackground)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(AppIcons.Cpu, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Made on your phone. Your video is not uploaded.",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted
        )
    }
}

@Composable
private fun StepsCard(state: GenerationUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCardBackground)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        StepRow(
            title = "Read the audio",
            subtitle = "Take the sound out of your video",
            icon = AppIcons.Volume2,
            done = state.isAudioExtracted,
            running = state.stage == PipelineStage.EXTRACTING_AUDIO
        )
        StepRow(
            title = "Load the language",
            subtitle = "Open the language pack saved on your phone",
            icon = AppIcons.Globe,
            done = state.isModelLoaded,
            running = state.stage == PipelineStage.LOADING_MODEL
        )
        StepRow(
            title = "Write the captions",
            subtitle = "Turn speech into words, each with its time",
            icon = AppIcons.WandSparkles,
            done = state.isInferenceComplete,
            running = state.isInferenceRunning
        )
        StepRow(
            title = "Split into lines",
            subtitle = "Group the words into short caption lines",
            icon = AppIcons.Scissors,
            done = state.isSegmentsComplete,
            running = state.isSegmentsBuilding,
            last = true
        )
    }
}

/** One step of the list: a round marker joined to the next step by a line, then the text. */
@Composable
private fun StepRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    done: Boolean,
    running: Boolean,
    last: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (done) ButtonFill else Color.Transparent)
                    .then(if (done || running) Modifier else Modifier.border(1.dp, OutlineSubtle, CircleShape))
            ) {
                if (running) {
                    CircularProgressIndicator(
                        color = AccentOnDark,
                        trackColor = SurfaceRaised,
                        strokeWidth = 2.dp,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Icon(
                    imageVector = if (done) AppIcons.Check else icon,
                    contentDescription = null,
                    tint = when {
                        done -> OnButtonFill
                        running -> AccentOnDark
                        else -> TextFaint
                    },
                    modifier = Modifier.size(16.dp)
                )
            }
            if (!last) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(if (done) ButtonFill else OutlineSubtle, RoundedCornerShape(1.dp))
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f).padding(top = 4.dp, bottom = if (last) 0.dp else 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (running) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (done || running) TextAndIconWhite else TextFaint,
                    modifier = Modifier.weight(1f)
                )
                if (done || running) {
                    Text(
                        text = if (done) "Done" else "Now",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (done) TextFaint else AccentOnDark
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (done || running) TextMuted else TextFaint
            )
        }
    }
}
