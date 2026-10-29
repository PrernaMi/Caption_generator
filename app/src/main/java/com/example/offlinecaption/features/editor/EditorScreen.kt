package com.example.offlinecaption.features.editor

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.offlinecaption.core.theme.GlobalBackground
import com.example.offlinecaption.core.theme.PrimaryButtonColor
import com.example.offlinecaption.core.theme.SurfaceCardBackground
import com.example.offlinecaption.core.theme.TextAndIconWhite
import com.example.offlinecaption.domain.models.AnimationType
import com.example.offlinecaption.domain.models.CaptionAnimation
import com.example.offlinecaption.domain.models.CaptionSegment
import com.example.offlinecaption.domain.models.ExportConfiguration
import com.example.offlinecaption.domain.models.ExportResolution
import com.example.offlinecaption.media.rendering.FfmpegVideoExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Screen 4: Main Advanced Editor
 *
 * Core Feature:
 * Top Half: Video player running with generated captions live render (Animated preview).
 * Bottom Half (Tabs):
 *   Tab 1 (Captions): Scrollable list with exact timestamps (00:01 - 00:03) & editable text.
 *   Tab 2 (Style): Font Style, Text Color (including #760501), Animation Style (Karaoke/Highlight).
 *
 * Screen 5: Final Export:
 *   Top-right 'Export' button triggers FFmpeg Hardsubbing burn-in to phone gallery MP4 and
 *   shows a "Success" dialog.
 *
 * Strict Theme Palette:
 * - Background: #17191d
 * - Surface Cards: #313339
 * - Primary Buttons / Accents: #2a5ed0
 * - Text & Icons: #ffffff
 */
@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit = {},
    onNavigateToStyles: (projectId: String) -> Unit = {},
    onNavigateToFontSelection: (projectId: String) -> Unit = onNavigateToStyles,
    onNavigateToColorSelection: (projectId: String) -> Unit = onNavigateToStyles,
    onNavigateToAnimations: (projectId: String) -> Unit = {},
    onNavigateToExport: (projectId: String) -> Unit = {},
    onGenerateCaptions: (projectId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val project = uiState.project

    // Tab state: 0 = Captions, 1 = Style & Animation
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    // Sub-tab state for Style & Animation: 0 = Font Family, 1 = Color, 2 = Active Word Color, 3 = Animation Style
    var selectedStyleSubTab by remember { mutableIntStateOf(0) }

    // Finger draggable caption position offset state
    var captionOffsetX by remember { mutableFloatStateOf(0f) }
    var captionOffsetY by remember { mutableFloatStateOf(0f) }
    var isDraggingCaption by remember { mutableStateOf(false) }

    // Caption editing dialog state
    var editingSegment by remember { mutableStateOf<CaptionSegment?>(null) }
    var editedTextValue by remember { mutableStateOf("") }

    // Export state
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var exportedVideoUri by remember { mutableStateOf<String?>(null) }
    var showExportSuccessDialog by remember { mutableStateOf(false) }
    var exportErrorMessage by remember { mutableStateOf<String?>(null) }

    // Media3 ExoPlayer Instance
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            playWhenReady = false
        }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var videoDurationMs by remember { mutableLongStateOf(10000L) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    // Load video URI into ExoPlayer
    LaunchedEffect(project?.sourceVideoUri) {
        val uriString = project?.sourceVideoUri
        if (!uriString.isNullOrBlank()) {
            try {
                val mediaItem = MediaItem.fromUri(Uri.parse(uriString))
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
            } catch (_: Exception) {
            }
        }
    }

    // Player state listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val duration = exoPlayer.duration
                    if (duration > 0) {
                        videoDurationMs = duration
                    }
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Track playback position
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            val current = exoPlayer.currentPosition
            val total = if (exoPlayer.duration > 0) exoPlayer.duration else videoDurationMs
            currentPositionMs = current
            if (total > 0) {
                playbackProgress = (current.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            }
            delay(50)
        }
    }

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GlobalBackground,
                    titleContentColor = TextAndIconWhite,
                    navigationIconContentColor = TextAndIconWhite,
                    actionIconContentColor = TextAndIconWhite
                ),
                title = {
                    Text(
                        text = project?.name ?: "Advanced Video Editor",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextAndIconWhite,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextAndIconWhite
                        )
                    }
                },
                actions = {
                    // Export Button (FFmpeg Hardsubbing)
                    Button(
                        onClick = {
                            if (project != null && !isExporting) {
                                isExporting = true
                                exportErrorMessage = null
                                coroutineScope.launch {
                                    val exporter = FfmpegVideoExporter(context)
                                    val result = exporter.exportVideoWithSubtitles(
                                        config = ExportConfiguration(
                                            projectId = project.id,
                                            resolution = ExportResolution.FHD_1080P
                                        ),
                                        project = project,
                                        onProgress = { p -> exportProgress = p }
                                    )
                                    isExporting = false
                                    if (result.isSuccess) {
                                        exportedVideoUri = result.getOrNull()
                                        showExportSuccessDialog = true
                                    } else {
                                        exportErrorMessage = result.exceptionOrNull()?.message ?: "Export failed"
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryButtonColor,
                            contentColor = TextAndIconWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = TextAndIconWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.IosShare,
                                contentDescription = "Export",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isExporting) "${(exportProgress * 100).toInt()}%" else "Export",
                            fontWeight = FontWeight.Bold,
                            color = TextAndIconWhite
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
                .background(GlobalBackground)
        ) {
            // ====================================================
            // TOP HALF: CENTERED 9:16 VERTICAL VIDEO PLAYER
            // ====================================================
            Box(
                modifier = Modifier
                    .weight(0.50f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        val density = LocalDensity.current
                        val containerHeightPx = with(density) { maxHeight.toPx() }
                        val maxDragX = with(density) { (maxWidth / 2 - 20.dp).toPx() }
                        val maxDragUpY = with(density) { (maxHeight - 110.dp).toPx() }
                        val maxDragDownY = with(density) { 24.dp.toPx() }

                        // ExoPlayer View
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = false
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Live Rendered Captions Overlay (Draggable anywhere on the video)
                        val activeSegment = project?.segments?.firstOrNull { seg ->
                            currentPositionMs in seg.startMs..seg.endMs
                        } ?: project?.segments?.firstOrNull()

                        val style = project?.style
                        val anim = project?.animation
                        val fontFam = when (style?.fontName?.lowercase()) {
                            "serif", "hindi-serif" -> FontFamily.Serif
                            "monospace" -> FontFamily.Monospace
                            "cursive" -> FontFamily.Cursive
                            else -> FontFamily.SansSerif
                        }
                        val fontStyleWeight = when (style?.fontName?.lowercase()) {
                            "bold-impact", "sans-serif-black" -> FontWeight.Black
                            "hindi-bold" -> FontWeight.ExtraBold
                            "sans-serif", "condensed-bold", "serif-bold" -> FontWeight.Bold
                            "hindi-serif" -> FontWeight.Bold
                            "hindi-subtitle" -> FontWeight.Medium
                            "minimal-light" -> FontWeight.Light
                            "cursive" -> FontWeight.Normal
                            else -> FontWeight.Bold
                        }
                        val fontStyleAngle = when (style?.fontName?.lowercase()) {
                            "serif-italic" -> FontStyle.Italic
                            else -> FontStyle.Normal
                        }
                        val fontColor = Color(style?.primaryColorHex ?: 0xFFFFFFFF)
                        val highlightColor = Color(style?.highlightColorHex ?: 0xFF00E5FF)
                        val bgPillColor = Color(style?.backgroundColorHex ?: 0x9917191D)
                        val fontSize = (style?.fontSizeSp ?: 20f).sp

                        if (activeSegment != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset { IntOffset(captionOffsetX.roundToInt(), captionOffsetY.roundToInt()) }
                                    .padding(bottom = 36.dp, start = 16.dp, end = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgPillColor)
                                    .border(
                                        width = if (isDraggingCaption) 1.5.dp else 0.dp,
                                        color = if (isDraggingCaption) PrimaryButtonColor else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { isDraggingCaption = true },
                                            onDragEnd = {
                                                isDraggingCaption = false
                                                project?.let { p ->
                                                    // Map vertical drag offset to verticalPositionBias (0.12f top to 0.92f bottom)
                                                    val bias = (0.85f + (captionOffsetY / containerHeightPx)).coerceIn(0.12f, 0.92f)
                                                    viewModel.updateCaptionStyle(p.style.copy(verticalPositionBias = bias))
                                                }
                                            },
                                            onDragCancel = { isDraggingCaption = false }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            captionOffsetX = (captionOffsetX + dragAmount.x).coerceIn(-maxDragX, maxDragX)
                                            captionOffsetY = (captionOffsetY + dragAmount.y).coerceIn(-maxDragUpY, maxDragDownY)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (anim?.type == AnimationType.KARAOKE_HIGHLIGHT && activeSegment.words.isNotEmpty()) {
                                    // Karaoke Word-by-Word Highlight using unified AnnotatedString
                                    // Entire words shift to next line naturally without breaking individual characters
                                    val annotatedString = buildAnnotatedString {
                                        activeSegment.words.forEachIndexed { index, word ->
                                            val isWordActive = currentPositionMs in word.startMs..word.endMs
                                            withStyle(
                                                style = SpanStyle(
                                                    color = if (isWordActive) highlightColor else fontColor,
                                                    fontWeight = if (isWordActive) FontWeight.Black else fontStyleWeight,
                                                    fontSize = if (isWordActive) (fontSize.value * 1.05f).sp else fontSize,
                                                    fontFamily = fontFam,
                                                    fontStyle = fontStyleAngle
                                                )
                                            ) {
                                                append(word.text)
                                            }
                                            if (index < activeSegment.words.size - 1) {
                                                append(" ")
                                            }
                                        }
                                    }

                                    Text(
                                        text = annotatedString,
                                        fontSize = fontSize,
                                        fontFamily = fontFam,
                                        textAlign = TextAlign.Center,
                                        softWrap = true,
                                        lineHeight = (fontSize.value * 1.35f).sp
                                    )
                                } else {
                                    // Clean / Pop-in Segment Text
                                    Text(
                                        text = activeSegment.text,
                                        color = fontColor,
                                        fontSize = fontSize,
                                        fontFamily = fontFam,
                                        fontWeight = fontStyleWeight,
                                        fontStyle = fontStyleAngle,
                                        textAlign = TextAlign.Center,
                                        softWrap = true,
                                        lineHeight = (fontSize.value * 1.35f).sp
                                    )
                                }
                            }
                        }

                        // Play/Pause Center Button
                        IconButton(
                            onClick = {
                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryButtonColor.copy(alpha = 0.9f))
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        // Compact Timeline Scrubber
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        ) {
                            Slider(
                                value = playbackProgress,
                                onValueChange = { progress ->
                                    playbackProgress = progress
                                    val targetMs = (progress * videoDurationMs).toLong()
                                    currentPositionMs = targetMs
                                    exoPlayer.seekTo(targetMs)
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = TextAndIconWhite,
                                    activeTrackColor = PrimaryButtonColor,
                                    inactiveTrackColor = SurfaceCardBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                            )
                        }
                    }
                }
            }

            // Export Progress banner if active
            if (isExporting) {
                LinearProgressIndicator(
                    progress = { exportProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = PrimaryButtonColor,
                    trackColor = GlobalBackground
                )
            }

            // ====================================================
            // BOTTOM HALF: TABS (Captions vs Style & Animation)
            // ====================================================
            Column(
                modifier = Modifier
                    .weight(0.50f)
                    .fillMaxWidth()
                    .background(GlobalBackground)
            ) {
                // Tab Navigation Row
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = SurfaceCardBackground,
                    contentColor = TextAndIconWhite,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = PrimaryButtonColor
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.ClosedCaption,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (selectedTabIndex == 0) TextAndIconWhite else TextAndIconWhite.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Captions (${project?.segments?.size ?: 0})",
                                    color = if (selectedTabIndex == 0) TextAndIconWhite else TextAndIconWhite.copy(alpha = 0.6f),
                                    fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (selectedTabIndex == 1) TextAndIconWhite else TextAndIconWhite.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Style & Animation",
                                    color = if (selectedTabIndex == 1) TextAndIconWhite else TextAndIconWhite.copy(alpha = 0.6f),
                                    fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                }

                // Tab Content
                when (selectedTabIndex) {
                    0 -> {
                        // TAB 1: CAPTIONS LIST WITH EXACT TIMESTAMPS & EDITABLE TEXT
                        val segments = project?.segments ?: emptyList()
                        if (segments.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "No captions generated yet",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextAndIconWhite.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { project?.let { onGenerateCaptions(it.id) } },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonColor),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Generate Captions", color = TextAndIconWhite)
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(segments, key = { it.id }) { seg ->
                                    val isCurrent = currentPositionMs in seg.startMs..seg.endMs
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isCurrent) PrimaryButtonColor.copy(alpha = 0.25f) else SurfaceCardBackground
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Clickable Timestamp Badge (Seeks player to startMs)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isCurrent) PrimaryButtonColor else GlobalBackground)
                                                    .clickable {
                                                        currentPositionMs = seg.startMs
                                                        exoPlayer.seekTo(seg.startMs)
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${formatMs(seg.startMs)} - ${formatMs(seg.endMs)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = TextAndIconWhite
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            // Caption Text (Clickable to edit)
                                            Text(
                                                text = seg.text,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = TextAndIconWhite,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        editingSegment = seg
                                                        editedTextValue = seg.text
                                                    }
                                            )

                                            // Edit Icon Button
                                            IconButton(
                                                onClick = {
                                                    editingSegment = seg
                                                    editedTextValue = seg.text
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Edit,
                                                    contentDescription = "Edit Text",
                                                    tint = TextAndIconWhite.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: STYLE & ANIMATION SELECTOR WITH DEDICATED SUB-TABS
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(GlobalBackground)
                        ) {
                            // Sub-tabs row: Font Family | Color | Active Word Color | Animation Style
                            ScrollableTabRow(
                                selectedTabIndex = selectedStyleSubTab,
                                containerColor = SurfaceCardBackground,
                                contentColor = TextAndIconWhite,
                                edgePadding = 12.dp,
                                indicator = { tabPositions ->
                                    if (selectedStyleSubTab < tabPositions.size) {
                                        TabRowDefaults.SecondaryIndicator(
                                            Modifier.tabIndicatorOffset(tabPositions[selectedStyleSubTab]),
                                            color = PrimaryButtonColor
                                        )
                                    }
                                },
                                divider = {}
                            ) {
                                val subTabs = listOf(
                                    "Font Family" to Icons.Outlined.TextFields,
                                    "Color" to Icons.Outlined.Palette,
                                    "Active Word Color" to Icons.Outlined.AutoAwesome,
                                    "Animation Style" to Icons.Outlined.Animation
                                )
                                subTabs.forEachIndexed { index, (title, icon) ->
                                    val isSubSelected = selectedStyleSubTab == index
                                    Tab(
                                        selected = isSubSelected,
                                        onClick = { selectedStyleSubTab = index },
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (isSubSelected) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.6f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = title,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (isSubSelected) TextAndIconWhite else TextAndIconWhite.copy(alpha = 0.6f),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    )
                                }
                            }

                            // Sub-Tab Content
                            when (selectedStyleSubTab) {
                                0 -> {
                                    // SUB-TAB 0: FONT SIZE (TOP) & FONT FAMILY (BOTTOM)
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        // 1. UPAR: Caption Font Size Slider & Presets
                                        item {
                                            Text(
                                                text = "Caption Font Size (${project?.style?.fontSizeSp?.toInt() ?: 24} sp)",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val currentSize = project?.style?.fontSizeSp ?: 24f
                                            Slider(
                                                value = currentSize,
                                                onValueChange = { newSize ->
                                                    project?.let { p ->
                                                        viewModel.updateCaptionStyle(p.style.copy(fontSizeSp = newSize))
                                                    }
                                                },
                                                valueRange = 10f..44f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = TextAndIconWhite,
                                                    activeTrackColor = PrimaryButtonColor,
                                                    inactiveTrackColor = SurfaceCardBackground
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            // Quick Size Presets
                                            LazyRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                val presets = listOf(
                                                    "Min (10sp)" to 10f,
                                                    "Small (16sp)" to 16f,
                                                    "Medium (22sp)" to 22f,
                                                    "Large (30sp)" to 30f,
                                                    "Extra (38sp)" to 38f
                                                )
                                                items(presets) { (label, sizeVal) ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (currentSize.toInt() == sizeVal.toInt()) PrimaryButtonColor else SurfaceCardBackground)
                                                            .clickable {
                                                                project?.let { p ->
                                                                    viewModel.updateCaptionStyle(p.style.copy(fontSizeSp = sizeVal))
                                                                }
                                                            }
                                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // 2. Select Typography (Comprehensive Font Families with Hindi & Actual Styles)
                                        item {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Select Typography / फॉन्ट स्टाइल",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = TextAndIconWhite
                                                )
                                                Text(
                                                    text = "Live Preview",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PrimaryButtonColor
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))

                                            data class FontItem(
                                                val key: String,
                                                val badge: String,
                                                val previewText: String,
                                                val family: FontFamily,
                                                val weight: FontWeight,
                                                val style: FontStyle = FontStyle.Normal
                                            )

                                            val fontsList = listOf(
                                                FontItem("bold-impact", "Bold Impact • वायरल रील", "TRENDING REELS • सुपरहिट वायरल कैप्शन", FontFamily.SansSerif, FontWeight.Black),
                                                FontItem("hindi-bold", "Hindi Bold • मुख्य हेडलाइन", "नमस्ते दुनिया • आज का सबसे बड़ा ट्रेंडिंग विषय", FontFamily.SansSerif, FontWeight.ExtraBold),
                                                FontItem("sans-serif", "Modern Clean • आधुनिक सरल", "Modern Clean • साफ़, सुंदर और स्पष्ट सबटाइटल", FontFamily.SansSerif, FontWeight.SemiBold),
                                                FontItem("hindi-serif", "Hindi Classic Serif • सुविचार", "सच्ची बातें • सुंदर विचार और अनमोल वचन", FontFamily.Serif, FontWeight.Bold),
                                                FontItem("hindi-subtitle", "Hindi Subtitle • संवाद", "सिनेमा डायलॉग • जब दिल से निकलती है सच्ची बात", FontFamily.SansSerif, FontWeight.Medium),
                                                FontItem("serif", "Classic Editorial • क्लासिक सेरिफ", "Vintage Editorial • क्लासिक, गरिमामयी और प्रभावशाली", FontFamily.Serif, FontWeight.Normal),
                                                FontItem("condensed-bold", "Tall Condensed • तेज़ रफ़्तार", "FAST REELS • तेज़ और प्रभावशाली शॉर्ट्स वीडियो", FontFamily.SansSerif, FontWeight.Bold),
                                                FontItem("monospace", "Tech Monospace • डिजिटल", "CODE 0101 • टेक, कोडिंग और डिजिटल रील्स", FontFamily.Monospace, FontWeight.Bold),
                                                FontItem("cursive", "Aesthetic Script • शायरी व कविता", "Poetry & Love • खूबसूरत शायरी, कविता और एहसास", FontFamily.Cursive, FontWeight.Normal),
                                                FontItem("minimal-light", "Minimal Light • सूक्ष्म सौम्य", "Aesthetic Minimal • शांत, सौम्य और आकर्षक आवाज़", FontFamily.SansSerif, FontWeight.Light)
                                            )

                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                fontsList.forEach { item ->
                                                    val isSelected = project?.style?.fontName?.equals(item.key, ignoreCase = true) == true
                                                    Card(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable {
                                                                project?.let { p ->
                                                                    viewModel.updateCaptionStyle(p.style.copy(fontName = item.key))
                                                                }
                                                            },
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = if (isSelected) PrimaryButtonColor.copy(alpha = 0.22f) else SurfaceCardBackground
                                                        ),
                                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryButtonColor) else null,
                                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = item.badge,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                                    color = if (isSelected) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.65f)
                                                                )
                                                                Spacer(modifier = Modifier.height(4.dp))
                                                                Text(
                                                                    text = item.previewText,
                                                                    fontFamily = item.family,
                                                                    fontWeight = item.weight,
                                                                    fontStyle = item.style,
                                                                    fontSize = 15.sp,
                                                                    color = TextAndIconWhite,
                                                                    lineHeight = 20.sp
                                                                )
                                                            }
                                                            if (isSelected) {
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Icon(
                                                                    imageVector = Icons.Outlined.CheckCircle,
                                                                    contentDescription = "Selected",
                                                                    tint = PrimaryButtonColor,
                                                                    modifier = Modifier.size(22.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                1 -> {
                                    // SUB-TAB 1: PRIMARY TEXT COLOR WITH OPACITY SLIDER & COMPACT CIRCLES
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        item {
                                            Text(
                                                text = "Primary Subtitle Color / मुख्य रंग",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Select base color for captions with fine-tuned opacity.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextAndIconWhite.copy(alpha = 0.65f)
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))

                                            val standardColors = listOf(
                                                "White" to 0xFFFFFFFFL,
                                                "Yellow" to 0xFFFFEE00L,
                                                "Gold" to 0xFFFFB300L,
                                                "Green" to 0xFF00FF66L,
                                                "Cyan" to 0xFF00F0FFL,
                                                "Blue" to 0xFF2979FFL,
                                                "Hot Pink" to 0xFFFF1493L,
                                                "Orange" to 0xFFFF5722L,
                                                "Red" to 0xFFFF1744L,
                                                "Purple" to 0xFF9D00FFL,
                                                "Lavender" to 0xFFE1BEE7L,
                                                "Black" to 0xFF121212L
                                            )

                                            val currentPrimaryHex = project?.style?.primaryColorHex ?: 0xFFFFFFFFL
                                            val rawPrimaryAlpha = ((currentPrimaryHex shr 24) and 0xFFL).toInt()
                                            val primaryAlphaInt = if (rawPrimaryAlpha == 0) 255 else rawPrimaryAlpha

                                            // Compact Swatches (32.dp circles, 6 per row)
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                standardColors.chunked(6).forEach { rowColors ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        rowColors.forEach { (label, colorHex) ->
                                                            val isColorSelected = (currentPrimaryHex and 0x00FFFFFFL) == (colorHex and 0x00FFFFFFL)
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                modifier = Modifier.clickable {
                                                                    project?.let { p ->
                                                                        val safeAlpha = if (primaryAlphaInt == 0) 255L else primaryAlphaInt.toLong()
                                                                        val newColorHex = ((safeAlpha and 0xFFL) shl 24) or (colorHex and 0x00FFFFFFL)
                                                                        viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = newColorHex))
                                                                    }
                                                                }
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(32.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color(colorHex))
                                                                        .border(
                                                                            width = if (isColorSelected) 2.5.dp else 1.dp,
                                                                            color = if (isColorSelected) PrimaryButtonColor else SurfaceCardBackground.copy(alpha = 0.6f),
                                                                            shape = CircleShape
                                                                        ),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    if (isColorSelected) {
                                                                        Icon(
                                                                            imageVector = Icons.Outlined.Check,
                                                                            contentDescription = null,
                                                                            tint = if (colorHex == 0xFFFFFFFFL || colorHex == 0xFFFFEE00L || colorHex == 0xFFFFB300L || colorHex == 0xFF00FF66L || colorHex == 0xFF00F0FFL) Color.Black else Color.White,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Spacer(modifier = Modifier.height(4.dp))
                                                                Text(
                                                                    text = label,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                                    color = TextAndIconWhite.copy(alpha = 0.8f),
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // OPACITY CONTROLS (Slider + Quick Preset Chips)
                                        item {
                                            val currentPrimaryHex = project?.style?.primaryColorHex ?: 0xFFFFFFFFL
                                            val rawPrimaryAlpha = ((currentPrimaryHex shr 24) and 0xFFL).toInt()
                                            val primaryAlphaInt = if (rawPrimaryAlpha == 0) 255 else rawPrimaryAlpha
                                            val primaryAlphaFloat = primaryAlphaInt / 255f

                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Opacity / पारदर्शिता",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                        Text(
                                                            text = "${(primaryAlphaFloat * 100).roundToInt()}%",
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = PrimaryButtonColor
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Slider(
                                                        value = primaryAlphaFloat,
                                                        onValueChange = { newAlpha ->
                                                            project?.let { p ->
                                                                val alphaByte = (newAlpha * 255).roundToInt().coerceIn(25, 255)
                                                                val updatedHex = ((alphaByte.toLong() and 0xFFL) shl 24) or (p.style.primaryColorHex and 0x00FFFFFFL)
                                                                viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = updatedHex))
                                                            }
                                                        },
                                                        valueRange = 0.1f..1.0f,
                                                        colors = SliderDefaults.colors(
                                                            thumbColor = PrimaryButtonColor,
                                                            activeTrackColor = PrimaryButtonColor,
                                                            inactiveTrackColor = GlobalBackground
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    // Quick Presets: 100%, 80%, 60%, 40%
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        listOf(1.0f, 0.8f, 0.6f, 0.4f).forEach { presetAlpha ->
                                                            val isSelectedPreset = kotlin.math.abs(primaryAlphaFloat - presetAlpha) < 0.06f
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(if (isSelectedPreset) PrimaryButtonColor else GlobalBackground)
                                                                    .clickable {
                                                                        project?.let { p ->
                                                                            val alphaByte = (presetAlpha * 255).roundToInt().coerceIn(25, 255)
                                                                            val updatedHex = ((alphaByte.toLong() and 0xFFL) shl 24) or (p.style.primaryColorHex and 0x00FFFFFFL)
                                                                            viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = updatedHex))
                                                                        }
                                                                    }
                                                                    .padding(vertical = 8.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = "${(presetAlpha * 100).toInt()}%",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = if (isSelectedPreset) Color.White else TextAndIconWhite.copy(alpha = 0.8f)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Preview Card
                                        item {
                                            val currentPrimaryHex = project?.style?.primaryColorHex ?: 0xFFFFFFFFL
                                            val rawPrimaryAlpha = ((currentPrimaryHex shr 24) and 0xFFL).toInt()
                                            val primaryAlphaInt = if (rawPrimaryAlpha == 0) 255 else rawPrimaryAlpha
                                            val primaryAlphaFloat = primaryAlphaInt / 255f

                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "Live Subtitle Color Preview",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite.copy(alpha = 0.6f)
                                                        )
                                                        Text(
                                                            text = "Alpha ${(primaryAlphaFloat * 100).roundToInt()}%",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = PrimaryButtonColor
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(GlobalBackground)
                                                            .padding(vertical = 12.dp, horizontal = 16.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "वायरल रील • शानदार और सटीक कैप्शन स्टाइल",
                                                            color = Color(project?.style?.primaryColorHex ?: 0xFFFFFFFFL),
                                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                2 -> {
                                    // SUB-TAB 2: ACTIVE WORD COLOR (KARAOKE HIGHLIGHT) WITH OPACITY & COMPACT CIRCLES
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        item {
                                            Text(
                                                text = "Karaoke Active Word Color / एक्टिव वर्ड रंग",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "The word currently being spoken will highlight in this color and opacity.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextAndIconWhite.copy(alpha = 0.65f)
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))

                                            val standardColors = listOf(
                                                "White" to 0xFFFFFFFFL,
                                                "Yellow" to 0xFFFFEE00L,
                                                "Gold" to 0xFFFFB300L,
                                                "Green" to 0xFF00FF66L,
                                                "Cyan" to 0xFF00F0FFL,
                                                "Blue" to 0xFF2979FFL,
                                                "Hot Pink" to 0xFFFF1493L,
                                                "Orange" to 0xFFFF5722L,
                                                "Red" to 0xFFFF1744L,
                                                "Purple" to 0xFF9D00FFL,
                                                "Lavender" to 0xFFE1BEE7L,
                                                "Black" to 0xFF121212L
                                            )

                                            val currentHlHex = project?.style?.highlightColorHex ?: 0xFF00E5FFL
                                            val rawHlAlpha = ((currentHlHex shr 24) and 0xFFL).toInt()
                                            val hlAlphaInt = if (rawHlAlpha == 0) 255 else rawHlAlpha

                                            // Compact Swatches (32.dp circles, 6 per row)
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                standardColors.chunked(6).forEach { rowColors ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        rowColors.forEach { (label, colorHex) ->
                                                            val isHlSelected = (currentHlHex and 0x00FFFFFFL) == (colorHex and 0x00FFFFFFL)
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                modifier = Modifier.clickable {
                                                                    project?.let { p ->
                                                                        val safeAlpha = if (hlAlphaInt == 0) 255L else hlAlphaInt.toLong()
                                                                        val newHlHex = ((safeAlpha and 0xFFL) shl 24) or (colorHex and 0x00FFFFFFL)
                                                                        viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = newHlHex))
                                                                    }
                                                                }
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(32.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color(colorHex))
                                                                        .border(
                                                                            width = if (isHlSelected) 2.5.dp else 1.dp,
                                                                            color = if (isHlSelected) PrimaryButtonColor else SurfaceCardBackground.copy(alpha = 0.6f),
                                                                            shape = CircleShape
                                                                        ),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    if (isHlSelected) {
                                                                        Icon(
                                                                            imageVector = Icons.Outlined.Check,
                                                                            contentDescription = null,
                                                                            tint = if (colorHex == 0xFFFFFFFFL || colorHex == 0xFFFFEE00L || colorHex == 0xFFFFB300L || colorHex == 0xFF00FF66L || colorHex == 0xFF00F0FFL) Color.Black else Color.White,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Spacer(modifier = Modifier.height(4.dp))
                                                                Text(
                                                                    text = label,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                                    color = TextAndIconWhite.copy(alpha = 0.8f),
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // ACTIVE WORD OPACITY CONTROLS (Slider + Quick Preset Chips)
                                        item {
                                            val currentHlHex = project?.style?.highlightColorHex ?: 0xFF00E5FFL
                                            val rawHlAlpha = ((currentHlHex shr 24) and 0xFFL).toInt()
                                            val hlAlphaInt = if (rawHlAlpha == 0) 255 else rawHlAlpha
                                            val hlAlphaFloat = hlAlphaInt / 255f

                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Active Word Opacity / वर्ड पारदर्शिता",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                        Text(
                                                            text = "${(hlAlphaFloat * 100).roundToInt()}%",
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = PrimaryButtonColor
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Slider(
                                                        value = hlAlphaFloat,
                                                        onValueChange = { newAlpha ->
                                                            project?.let { p ->
                                                                val alphaByte = (newAlpha * 255).roundToInt().coerceIn(25, 255)
                                                                val updatedHex = ((alphaByte.toLong() and 0xFFL) shl 24) or (p.style.highlightColorHex and 0x00FFFFFFL)
                                                                viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = updatedHex))
                                                            }
                                                        },
                                                        valueRange = 0.1f..1.0f,
                                                        colors = SliderDefaults.colors(
                                                            thumbColor = PrimaryButtonColor,
                                                            activeTrackColor = PrimaryButtonColor,
                                                            inactiveTrackColor = GlobalBackground
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    // Quick Presets: 100%, 80%, 60%, 40%
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        listOf(1.0f, 0.8f, 0.6f, 0.4f).forEach { presetAlpha ->
                                                            val isSelectedPreset = kotlin.math.abs(hlAlphaFloat - presetAlpha) < 0.06f
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(if (isSelectedPreset) PrimaryButtonColor else GlobalBackground)
                                                                    .clickable {
                                                                        project?.let { p ->
                                                                            val alphaByte = (presetAlpha * 255).roundToInt().coerceIn(25, 255)
                                                                            val updatedHex = ((alphaByte.toLong() and 0xFFL) shl 24) or (p.style.highlightColorHex and 0x00FFFFFFL)
                                                                            viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = updatedHex))
                                                                        }
                                                                    }
                                                                    .padding(vertical = 8.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = "${(presetAlpha * 100).toInt()}%",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = if (isSelectedPreset) Color.White else TextAndIconWhite.copy(alpha = 0.8f)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Interactive Simulation Box
                                        item {
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text(
                                                        text = "Live Karaoke Simulation",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextAndIconWhite.copy(alpha = 0.6f)
                                                    )
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(GlobalBackground)
                                                            .padding(vertical = 12.dp, horizontal = 16.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.Center,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "सुपरहिट ",
                                                                color = Color(project?.style?.primaryColorHex ?: 0xFFFFFFFFL),
                                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                                            )
                                                            Text(
                                                                text = "वायरल ",
                                                                color = Color(project?.style?.highlightColorHex ?: 0xFF00E5FFL),
                                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                                    fontWeight = FontWeight.Black,
                                                                    fontSize = 20.sp
                                                                )
                                                            )
                                                            Text(
                                                                text = "रील कैप्शन!",
                                                                color = Color(project?.style?.primaryColorHex ?: 0xFFFFFFFFL),
                                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                3 -> {
                                    // SUB-TAB 3: ANIMATION STYLE
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        item {
                                            Text(
                                                text = "Subtitle Animation Effects",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Choose dynamic word animations for reel engagement.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextAndIconWhite.copy(alpha = 0.65f)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }

                                        val animations = listOf(
                                            Triple("Karaoke Highlight", "Words light up synchronously as spoken", AnimationType.KARAOKE_HIGHLIGHT),
                                            Triple("Pop-in Bounce", "Words scale and bounce into view smoothly", AnimationType.POP_IN),
                                            Triple("Smooth Fade", "Subtle opacity fade in/out per sentence", AnimationType.FADE_IN),
                                            Triple("Static (No Motion)", "Clean fixed captions without animation", AnimationType.NONE)
                                        )

                                        items(animations) { (name, desc, animType) ->
                                            val isAnimSelected = project?.animation?.type == animType
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        project?.let { p ->
                                                            viewModel.updateCaptionAnimation(
                                                                p.animation.copy(type = animType)
                                                            )
                                                        }
                                                    },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isAnimSelected) PrimaryButtonColor.copy(alpha = 0.25f) else SurfaceCardBackground
                                                ),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = name,
                                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                                fontWeight = if (isAnimSelected) FontWeight.Bold else FontWeight.Medium
                                                            ),
                                                            color = TextAndIconWhite
                                                        )
                                                        Text(
                                                            text = desc,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = TextAndIconWhite.copy(alpha = 0.65f)
                                                        )
                                                    }
                                                    if (isAnimSelected) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = null,
                                                            tint = PrimaryButtonColor,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ====================================================
    // EDIT CAPTION SEGMENT DIALOG (Spelling Fixes)
    // ====================================================
    editingSegment?.let { segment ->
        AlertDialog(
            onDismissRequest = { editingSegment = null },
            containerColor = SurfaceCardBackground,
            title = {
                Text(
                    text = "Edit Caption (${formatMs(segment.startMs)} - ${formatMs(segment.endMs)})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite
                )
            },
            text = {
                OutlinedTextField(
                    value = editedTextValue,
                    onValueChange = { editedTextValue = it },
                    modifier = Modifier.fillMaxWidth(),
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSegmentText(segment.id, editedTextValue)
                        editingSegment = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryButtonColor,
                        contentColor = TextAndIconWhite
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSegment = null }) {
                    Text("Cancel", color = TextAndIconWhite.copy(alpha = 0.7f))
                }
            }
        )
    }

    // ====================================================
    // EXPORT SUCCESS DIALOG (Screen 5 Result)
    // ====================================================
    if (showExportSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showExportSuccessDialog = false },
            containerColor = SurfaceCardBackground,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF00E676),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Export Successful! 🎉",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Your reel with burned-in AI captions has been exported and saved to your phone's gallery (Movies/OfflineCaptions).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextAndIconWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportSuccessDialog = false
                        exportedVideoUri?.let { uriStr ->
                            try {
                                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(uriStr), "video/*")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(viewIntent)
                            } catch (_: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryButtonColor,
                        contentColor = TextAndIconWhite
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Open Video", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportSuccessDialog = false }) {
                    Text("Done", color = TextAndIconWhite.copy(alpha = 0.8f))
                }
            }
        )
    }

    // Export Error Dialog
    exportErrorMessage?.let { err ->
        AlertDialog(
            onDismissRequest = { exportErrorMessage = null },
            containerColor = SurfaceCardBackground,
            title = {
                Text("Export Failed", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
            },
            text = {
                Text(err, color = TextAndIconWhite)
            },
            confirmButton = {
                Button(
                    onClick = { exportErrorMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonColor)
                ) {
                    Text("OK", color = TextAndIconWhite)
                }
            }
        )
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
