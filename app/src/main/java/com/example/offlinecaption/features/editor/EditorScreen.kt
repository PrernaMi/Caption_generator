package com.example.offlinecaption.features.editor

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlinx.coroutines.delay

/**
 * Main Video Editor Screen
 *
 * Layout Requirements:
 * - Background: Entire screen background is #17191d.
 * - Video Player: Centered 9:16 aspect ratio PlayerView (Media3 ExoPlayer) for vertical reels.
 * - Bottom Panel: Horizontal scrolling area for styling options.
 * - Styling Cards: 'Font Selection' & 'Color Selection' with background #313339, text/icons #ffffff,
 *   0dp elevation (no shadow), and 0dp border/stroke.
 * - Action Button: 'Generate Captions' button at the bottom using color #2a5ed0 with white text.
 */
@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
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
    val uiState by viewModel.uiState.collectAsState()
    val project = uiState.project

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

    // Connect project video URI to ExoPlayer
    LaunchedEffect(project?.sourceVideoUri) {
        val uriString = project?.sourceVideoUri
        if (!uriString.isNullOrBlank()) {
            try {
                val mediaItem = MediaItem.fromUri(android.net.Uri.parse(uriString))
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
            } catch (_: Exception) {
            }
        }
    }

    // Track playback state & timeline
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

    // Polling progress while playing
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            val current = exoPlayer.currentPosition
            val total = if (exoPlayer.duration > 0) exoPlayer.duration else videoDurationMs
            currentPositionMs = current
            if (total > 0) {
                playbackProgress = (current.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            }
            delay(100)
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
                        text = project?.name ?: "Video Editor",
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
                    IconButton(
                        onClick = { project?.let { onNavigateToExport(it.id) } },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.IosShare,
                            contentDescription = "Export Video",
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
                .background(GlobalBackground)
        ) {
            // ==========================================
            // CENTERED 9:16 ASPECT RATIO VIDEO PLAYER
            // ==========================================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                // 9:16 Vertical Reel Player Container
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
                        // Media3 ExoPlayer PlayerView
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

                        // Subtitle Preview Overlay (Synchronized with styling and timeline)
                        val activeSegment = project?.segments?.firstOrNull { seg ->
                            currentPositionMs in seg.startMs..seg.endMs
                        } ?: project?.segments?.firstOrNull()

                        val activeText = activeSegment?.text ?: "Offline AI Captions"

                        val style = project?.style
                        val fontFam = when (style?.fontName?.lowercase()) {
                            "serif" -> FontFamily.Serif
                            "monospace" -> FontFamily.Monospace
                            "cursive" -> FontFamily.Cursive
                            else -> FontFamily.SansSerif
                        }
                        val fontColor = Color(style?.primaryColorHex ?: 0xFFFFFFFF)
                        val highlightColor = Color(style?.highlightColorHex ?: 0xFF2A5ED0)
                        val bgPillColor = Color(style?.backgroundColorHex ?: 0x9917191D)
                        val fontSize = (style?.fontSizeSp ?: 22f).sp

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 44.dp, start = 16.dp, end = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgPillColor)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = activeText,
                                color = fontColor,
                                fontSize = fontSize,
                                fontFamily = fontFam,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Play / Pause Toggle Center Button
                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(PrimaryButtonColor)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Compact Timeline Scrubber at Bottom Edge of Player
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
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
                                    .height(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==========================================
            // BOTTOM PANEL: HORIZONTAL SCROLLING STYLING
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Styling Options",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Font Selection Card
                    item {
                        StylingCard(
                            title = "Font Selection",
                            subtitle = project?.style?.fontName ?: "Sans-Serif",
                            icon = Icons.Outlined.TextFields,
                            onClick = { project?.let { onNavigateToFontSelection(it.id) } }
                        )
                    }

                    // 2. Color Selection Card
                    item {
                        StylingCard(
                            title = "Color Selection",
                            subtitle = "Text & Highlight",
                            icon = Icons.Outlined.Palette,
                            onClick = { project?.let { onNavigateToColorSelection(it.id) } }
                        )
                    }

                    // 3. Animation Selector Card
                    item {
                        StylingCard(
                            title = "Animation Style",
                            subtitle = project?.animation?.type?.name ?: "Karaoke",
                            icon = Icons.Outlined.Animation,
                            onClick = { project?.let { onNavigateToAnimations(it.id) } }
                        )
                    }

                    // 4. Position & Placement Card
                    item {
                        StylingCard(
                            title = "Alignment",
                            subtitle = "Bottom Reel",
                            icon = Icons.Outlined.VerticalAlignBottom,
                            onClick = { project?.let { onNavigateToStyles(it.id) } }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ==========================================
            // ACTION BUTTON: GENERATE CAPTIONS (#2a5ed0)
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { project?.let { onGenerateCaptions(it.id) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryButtonColor,
                        contentColor = TextAndIconWhite
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = TextAndIconWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Captions",
                        color = TextAndIconWhite,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

/**
 * Reusable Flat Styling Option Card
 * Strictly adheres to design system:
 * - Background: #313339
 * - Text and Icons: #ffffff
 * - Elevation: 0dp (no shadow)
 * - Stroke / Border: 0dp
 */
@Composable
private fun StylingCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .height(96.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GlobalBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = TextAndIconWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextAndIconWhite.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }
        }
    }
}
