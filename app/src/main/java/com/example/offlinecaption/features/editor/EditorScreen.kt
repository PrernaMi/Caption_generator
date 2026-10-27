package com.example.offlinecaption.features.editor

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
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

                        // Live Rendered Captions Overlay
                        val activeSegment = project?.segments?.firstOrNull { seg ->
                            currentPositionMs in seg.startMs..seg.endMs
                        }

                        val style = project?.style
                        val anim = project?.animation
                        val fontFam = when (style?.fontName?.lowercase()) {
                            "serif" -> FontFamily.Serif
                            "monospace" -> FontFamily.Monospace
                            "cursive" -> FontFamily.Cursive
                            else -> FontFamily.SansSerif
                        }
                        val fontColor = Color(style?.primaryColorHex ?: 0xFFFFFFFF)
                        val highlightColor = Color(style?.highlightColorHex ?: 0xFF00E5FF)
                        val bgPillColor = Color(style?.backgroundColorHex ?: 0x9917191D)
                        val fontSize = (style?.fontSizeSp ?: 20f).sp

                        if (activeSegment != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 36.dp, start = 12.dp, end = 12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgPillColor)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (anim?.type == AnimationType.KARAOKE_HIGHLIGHT && activeSegment.words.isNotEmpty()) {
                                    // Karaoke Word-by-Word Highlight
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        activeSegment.words.forEach { word ->
                                            val isWordActive = currentPositionMs in word.startMs..word.endMs
                                            Text(
                                                text = "${word.text} ",
                                                color = if (isWordActive) highlightColor else fontColor,
                                                fontSize = if (isWordActive) (fontSize.value * 1.08f).sp else fontSize,
                                                fontFamily = fontFam,
                                                fontWeight = if (isWordActive) FontWeight.Black else FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                } else {
                                    // Clean / Pop-in Segment Text
                                    Text(
                                        text = activeSegment.text,
                                        color = fontColor,
                                        fontSize = fontSize,
                                        fontFamily = fontFam,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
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
                        // TAB 2: STYLE & ANIMATION SELECTOR
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Section 1: Font Selection
                            item {
                                Text(
                                    text = "Font Family",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextAndIconWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val fonts = listOf(
                                        "Sans-Serif" to "sans-serif",
                                        "Serif" to "serif",
                                        "Monospace" to "monospace",
                                        "Cursive" to "cursive"
                                    )
                                    items(fonts) { (name, fontKey) ->
                                        val isSelected = project?.style?.fontName?.equals(fontKey, ignoreCase = true) == true
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) PrimaryButtonColor else SurfaceCardBackground)
                                                .clickable {
                                                    project?.let { p ->
                                                        viewModel.updateCaptionStyle(p.style.copy(fontName = fontKey))
                                                    }
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = name,
                                                color = TextAndIconWhite,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // Section 2: Text Color Selection (Including #760501)
                            item {
                                Text(
                                    text = "Text Color",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextAndIconWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Specifically include user-requested #760501 along with curated vibrant colors
                                    val colors = listOf(
                                        "Maroon" to 0xFF760501L,
                                        "White" to 0xFFFFFFFFL,
                                        "Cyan" to 0xFF00E5FFL,
                                        "Gold" to 0xFFFFD700L,
                                        "Blue" to 0xFF2A5ED0L,
                                        "Hot Pink" to 0xFFFF2A85L,
                                        "Neon Green" to 0xFF00E676L
                                    )
                                    items(colors) { (label, colorHex) ->
                                        val isColorSelected = project?.style?.primaryColorHex == colorHex
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable {
                                                project?.let { p ->
                                                    viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = colorHex))
                                                }
                                            }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(colorHex))
                                                    .border(
                                                        width = if (isColorSelected) 3.dp else 1.dp,
                                                        color = if (isColorSelected) PrimaryButtonColor else SurfaceCardBackground,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isColorSelected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = null,
                                                        tint = if (colorHex == 0xFFFFFFFFL || colorHex == 0xFFFFD700L) Color.Black else Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextAndIconWhite.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Section 3: Highlight Color (for Karaoke)
                            item {
                                Text(
                                    text = "Karaoke Active Word Color",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextAndIconWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val highlightColors = listOf(
                                        "Cyan" to 0xFF00E5FFL,
                                        "Gold" to 0xFFFFD700L,
                                        "Hot Pink" to 0xFFFF2A85L,
                                        "Blue" to 0xFF2A5ED0L,
                                        "Maroon" to 0xFF760501L
                                    )
                                    items(highlightColors) { (label, colorHex) ->
                                        val isHlSelected = project?.style?.highlightColorHex == colorHex
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable {
                                                project?.let { p ->
                                                    viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = colorHex))
                                                }
                                            }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(colorHex))
                                                    .border(
                                                        width = if (isHlSelected) 3.dp else 1.dp,
                                                        color = if (isHlSelected) PrimaryButtonColor else SurfaceCardBackground,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isHlSelected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = null,
                                                        tint = if (colorHex == 0xFFFFD700L) Color.Black else Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextAndIconWhite.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Section 4: Animation Style
                            item {
                                Text(
                                    text = "Animation Style",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextAndIconWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val animations = listOf(
                                    "Karaoke Highlight" to AnimationType.KARAOKE_HIGHLIGHT,
                                    "Pop-in Bounce" to AnimationType.POP_IN,
                                    "Smooth Fade" to AnimationType.FADE_IN,
                                    "Static" to AnimationType.NONE
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    animations.forEach { (name, animType) ->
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
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = name,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (isAnimSelected) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = TextAndIconWhite
                                                )
                                                if (isAnimSelected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.CheckCircle,
                                                        contentDescription = null,
                                                        tint = PrimaryButtonColor,
                                                        modifier = Modifier.size(20.dp)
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
