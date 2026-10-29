package com.example.offlinecaption.features.editor

import android.content.Intent
import android.graphics.Typeface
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FormatSize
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
import androidx.compose.ui.graphics.Brush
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
enum class EditorBottomTool(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    CAPTIONS("Captions", Icons.Outlined.ClosedCaption),
    FONT_FAMILY("Font", Icons.Outlined.TextFields),
    FONT_SIZE("Font Size", Icons.Outlined.FormatSize),
    COLOR("Color", Icons.Outlined.Palette),
    ACTIVE_COLOR("Active Word", Icons.Outlined.AutoAwesome),
    OPACITY("Opacity", Icons.Outlined.Opacity),
    ANIMATION("Animation", Icons.Outlined.Animation)
}

enum class FontCategory(val label: String) {
    ALL("सभी (50)"),
    HINDI("हिंदी विशेष"),
    REELS("Reels & Viral"),
    AESTHETIC("शायरी व कविता"),
    SERIF("क्लासिक सेरिफ"),
    TECH("टेक व मिनिमल")
}

data class FontItem(
    val key: String,
    val badge: String,
    val previewText: String,
    val family: FontFamily,
    val weight: FontWeight,
    val style: FontStyle = FontStyle.Normal,
    val category: FontCategory = FontCategory.ALL
)

val fontsList = listOf(
    // 1-10: HINDI SPECIAL / हिंदी विशेष
    FontItem("bold-impact", "Bold Impact • वायरल रील", "TRENDING REELS • सुपरहिट वायरल कैप्शन", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.Black, category = FontCategory.REELS),
    FontItem("hindi-headline", "Hindi Headline • मुख्य खबर", "सुपर ब्रेकिंग न्यूज़ • देश का सबसे बड़ा मुद्दा", FontFamily.SansSerif, FontWeight.Black, category = FontCategory.HINDI),
    FontItem("hindi-bold", "Hindi Bold • मुख्य हेडलाइन", "नमस्ते दुनिया • आज का सबसे बड़ा ट्रेंडिंग विषय", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-suvichar", "Hindi Suvichar • सुविचार व अनमोल बोल", "सच्ची बातें • सुंदर विचार और अनमोल जीवन ज्ञान", FontFamily.Serif, FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-shayari", "Hindi Shayari • शायरी व जज़्बात", "तेरी यादें • हर लम्हा जो दिल के बेहद करीब है", FontFamily(Typeface.create("cursive", Typeface.NORMAL)), FontWeight.Normal, category = FontCategory.AESTHETIC),
    FontItem("hindi-dialogue", "Hindi Dialogue • डायलॉग व संवाद", "सिनेमा संवाद • जब बात आत्मसम्मान की हो", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-bhakti", "Hindi Bhakti • भजन व अध्यात्म", "हर हर महादेव • ॐ नमः शिवाय जय श्री राम", FontFamily.Serif, FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-story", "Hindi Kahani • कहानी व पॉडकास्ट", "एक शाम की दास्तान • अनकही प्रेम कहानी", FontFamily.SansSerif, FontWeight.Medium, category = FontCategory.HINDI),
    FontItem("hindi-kavita", "Hindi Kavita • कविता व छंद", "काव्य रस • वीरों का कैसा हो वसंत", FontFamily.Serif, FontWeight.Medium, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-gyan", "Hindi Motivation • जीवन प्रेरणा", "संघर्ष ही सफलता है • कभी हिम्मत मत हारो", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),

    // 11-20: HINDI SUBTITLES, DRAMA & VACHAN
    FontItem("hindi-subtitle", "Hindi Subtitle • साफ़ सबटाइटल", "सिनेमा डायलॉग • जब दिल से निकलती है सच्ची बात", FontFamily.SansSerif, FontWeight.SemiBold, category = FontCategory.HINDI),
    FontItem("hindi-natak", "Hindi Drama • नाटकीय अभिव्यक्ति", "रहस्य और रोमांच • सच के पीछे का असली सच", FontFamily(Typeface.create("casual", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-sahitya", "Hindi Sahitya • साहित्यिक धरोहर", "मधुशाला • प्रेम और विरह के अमर गीत", FontFamily.Serif, FontWeight.Normal, category = FontCategory.HINDI),
    FontItem("hindi-patrika", "Hindi Press • समाचार व संपादकीय", "दैनिक समाचार • देश-विदेश की ताज़ा हलचल", FontFamily.Serif, FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-yuva", "Hindi Youth • युवा जोश", "नया भारत • सपनों की नई उड़ान और हौसला", FontFamily(Typeface.create("sans-serif-condensed-medium", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-sufi", "Hindi Sufi • सूफी व रूहानी", "रूहानियत • मौला मेरे मौला करम हो करम", FontFamily.Serif, FontWeight.Normal, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-desi", "Desi Swag • देसी अंदाज़", "देसी ठाठ • अपनी बोली अपना गौरव", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.Black, category = FontCategory.HINDI),
    FontItem("hindi-geet", "Hindi Geet • मधुर संगीत", "सुरमयी शाम • सुरों की जादुई दुनिया", FontFamily.Serif, FontWeight.Light, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-vichar", "Anmol Vachan • अनमोल वचन", "कर्म ही पूजा है • सत्य की हमेशा जीत होती है", FontFamily.SansSerif, FontWeight.Medium, category = FontCategory.HINDI),
    FontItem("hindi-radio", "Radio Voice • रेडियो उद्घोषक", "आकाशवाणी • आज के इस खास कार्यक्रम में स्वागत है", FontFamily.SansSerif, FontWeight.Normal, category = FontCategory.HINDI),

    // 21-30: REELS, VIRAL & IMPACT
    FontItem("reels-black", "Ultra Black • महाबोल्ड रील", "MILLION VIEWS • HIGHEST ENERGY HOOK", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W900, category = FontCategory.REELS),
    FontItem("reels-condensed", "Tall Condensed • तेज़ रफ़्तार", "FAST CUT REEL • READ THIS RIGHT NOW", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.W800, category = FontCategory.REELS),
    FontItem("reels-italic-hook", "Dynamic Italic • स्पीड मोशन", "WATCH TILL END • धमाकेदार ट्विस्ट", FontFamily(Typeface.create("sans-serif-black", Typeface.BOLD_ITALIC)), FontWeight.W900, FontStyle.Italic, category = FontCategory.REELS),
    FontItem("sans-serif", "Modern Clean • आधुनिक सरल", "Modern Clean • साफ़, सुंदर और स्पष्ट सबटाइटल", FontFamily.SansSerif, FontWeight.SemiBold, category = FontCategory.REELS),
    FontItem("condensed-bold", "Condensed Impact • बोल्ड सबटाइटल", "FAST REELS • तेज़ और प्रभावशाली शॉर्ट्स वीडियो", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.REELS),
    FontItem("sans-heavy", "Heavy Punch • मजबूत पंच", "DON'T MISS THIS • सीधा दिमाग पर असर", FontFamily.SansSerif, FontWeight.W800, category = FontCategory.REELS),
    FontItem("gym-beast", "Beast Mode • जिम व वर्कआउट", "NO EXCUSES • 5 AM GRIND HARD WORK", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W900, category = FontCategory.REELS),
    FontItem("gaming-streamer", "Gaming Stream • गेमिंग जोश", "INSANE CLUTCH • Headshot gameplay clip", FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD)), FontWeight.W800, FontStyle.Italic, category = FontCategory.REELS),
    FontItem("news-ticker", "Breaking Ticker • ताज़ा समाचार", "LIVE UPDATE • सबसे पहले सिर्फ यहाँ", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W800, category = FontCategory.REELS),
    FontItem("finance-wealth", "Money & Wealth • शेयर व बिज़नेस", "10X RETURN • Wealth creation formula", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.W700, category = FontCategory.REELS),

    // 31-40: CLASSIC EDITORIAL & SERIF
    FontItem("serif", "Classic Editorial • क्लासिक सेरिफ", "Vintage Editorial • क्लासिक, गरिमामयी और प्रभावशाली", FontFamily.Serif, FontWeight.Normal, category = FontCategory.SERIF),
    FontItem("hindi-serif", "Hindi Classic Serif • सुविचार", "सच्ची बातें • सुंदर विचार और अनमोल वचन", FontFamily.Serif, FontWeight.Bold, category = FontCategory.SERIF),
    FontItem("serif-bold", "Serif Bold • गरिमापूर्ण गहरा", "Royal Heritage • क्लासिक और शाही अंदाज़", FontFamily.Serif, FontWeight.W700, category = FontCategory.SERIF),
    FontItem("serif-black", "Serif Heavy • गंभीर व गहरा", "The Masterpiece • भारी क्लासिक आवाज़", FontFamily.Serif, FontWeight.W900, category = FontCategory.SERIF),
    FontItem("serif-italic", "Editorial Italic • नज़ाकत व भाव", "Poetic Memoirs • सुंदर और कोमल एहसास", FontFamily.Serif, FontWeight.W400, FontStyle.Italic, category = FontCategory.SERIF),
    FontItem("serif-bold-italic", "Dramatic Serif • नाटकीय सेरिफ", "The Untold Story • रहस्यमयी और गहरा प्रभाव", FontFamily.Serif, FontWeight.W700, FontStyle.Italic, category = FontCategory.SERIF),
    FontItem("serif-literary", "Literary Novel • उपन्यास व साहित्य", "Chapter One • पन्नों में बसी मीठी यादें", FontFamily.Serif, FontWeight.W500, category = FontCategory.SERIF),
    FontItem("serif-vintage", "Vintage Chronicle • विंटेज डायरी", "Old London Times • 1920s classic elegance", FontFamily(Typeface.create("serif", Typeface.NORMAL)), FontWeight.W600, category = FontCategory.SERIF),
    FontItem("luxury-gold", "Luxury Lifestyle • रॉयल व लग्जरी", "Exclusive Elegance • सिर्फ चुनिंदा लोगों के लिए", FontFamily.Serif, FontWeight.W300, category = FontCategory.SERIF),
    FontItem("serif-academic", "Academic Journal • शोध व ज्ञान", "Scholarly Research • गंभीर विचार और तथ्य", FontFamily.Serif, FontWeight.Normal, category = FontCategory.SERIF),

    // 41-50: AESTHETIC, MINIMAL & TECH
    FontItem("cursive", "Aesthetic Script • शायरी व कविता", "Poetry & Love • खूबसूरत शायरी, कविता और एहसास", FontFamily.Cursive, FontWeight.Normal, category = FontCategory.AESTHETIC),
    FontItem("cursive-bold", "Bold Script • सिग्नेचर बोल्ड", "Handwritten Magic • दिल से दिल तक की बात", FontFamily(Typeface.create("cursive", Typeface.BOLD)), FontWeight.W700, category = FontCategory.AESTHETIC),
    FontItem("casual-vlog", "Casual Daily • व्लॉग व बातें", "Day In My Life • आज क्या नया और मजेदार हुआ", FontFamily(Typeface.create("casual", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.AESTHETIC),
    FontItem("casual-bold", "Casual Bold • फ्रेंडली बकैती", "Listen Up Guys • मज़ाकिया और मस्ती भरा व्लॉग", FontFamily(Typeface.create("casual", Typeface.BOLD)), FontWeight.W700, category = FontCategory.AESTHETIC),
    FontItem("minimal-light", "Minimal Light • सूक्ष्म सौम्य", "Aesthetic Minimal • शांत, सौम्य और आकर्षक आवाज़", FontFamily(Typeface.create("sans-serif-light", Typeface.NORMAL)), FontWeight.Light, category = FontCategory.TECH),
    FontItem("sans-thin", "Ultra Thin • स्लिम एलिगेंट", "Elegance in Motion • Smooth visual flow", FontFamily(Typeface.create("sans-serif-thin", Typeface.NORMAL)), FontWeight.W100, category = FontCategory.TECH),
    FontItem("sans-medium", "Studio Medium • पोडकास्ट वॉइस", "Deep Conversation • Honest storytelling vibes", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.TECH),
    FontItem("monospace", "Tech Monospace • डिजिटल", "CODE 0101 • टेक, कोडिंग और डिजिटल रील्स", FontFamily.Monospace, FontWeight.Bold, category = FontCategory.TECH),
    FontItem("monospace-light", "Hacker Light • टेक सबटाइटल", "system.log: listening to incoming audio packet", FontFamily.Monospace, FontWeight.W300, category = FontCategory.TECH),
    FontItem("serif-monospace", "Retro Terminal • विंटेज टेक", "IBM 1984 System • क्लासिक टाइपराइटर साउंड", FontFamily(Typeface.create("serif-monospace", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.TECH)
)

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

    // Active Bottom Tool state (null = show horizontal scrollable bottom toolbar)
    var activeTool by remember { mutableStateOf<EditorBottomTool?>(null) }
    var customPrimaryHue by remember { mutableFloatStateOf(180f) }
    var customPrimarySat by remember { mutableFloatStateOf(1f) }
    var customPrimaryBri by remember { mutableFloatStateOf(1f) }
    var customHlHue by remember { mutableFloatStateOf(60f) }
    var customHlSat by remember { mutableFloatStateOf(1f) }
    var customHlBri by remember { mutableFloatStateOf(1f) }
    // Sub-tab state for quick switches if needed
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
                    .weight(if (activeTool == null || activeTool == EditorBottomTool.OPACITY || activeTool == EditorBottomTool.FONT_SIZE) 1f else 0.46f)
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
                        val currentFontItem = fontsList.firstOrNull { it.key.equals(style?.fontName, ignoreCase = true) } ?: fontsList.first()
                        val fontFam = currentFontItem.family
                        val fontStyleWeight = currentFontItem.weight
                        val fontStyleAngle = currentFontItem.style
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
            // BOTTOM HALF: CAPCUT/VN STYLE STUDIO TOOLBAR & PANELS
            // ====================================================
            val currentPrimaryHex = project?.style?.primaryColorHex ?: 0xFFFFFFFFL
            val rawPrimaryAlpha = ((currentPrimaryHex shr 24) and 0xFFL).toInt()
            val primaryAlphaInt = if (rawPrimaryAlpha == 0) 255 else rawPrimaryAlpha
            val primaryAlphaFloat = primaryAlphaInt / 255f

            val currentHlHex = project?.style?.highlightColorHex ?: 0xFF00E5FFL
            val rawHlAlpha = ((currentHlHex shr 24) and 0xFFL).toInt()
            val hlAlphaInt = if (rawHlAlpha == 0) 255 else rawHlAlpha
            val hlAlphaFloat = hlAlphaInt / 255f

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



            // When no tool is open: Show playback status & horizontal scrollable tools list (Image 2)
            if (activeTool == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlobalBackground)
                ) {
                    // Playback time & current playing caption banner
                    val activeSeg = project?.segments?.firstOrNull { seg ->
                        currentPositionMs in seg.startMs..seg.endMs
                    } ?: project?.segments?.firstOrNull()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable { activeTool = EditorBottomTool.CAPTIONS },
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(PrimaryButtonColor.copy(alpha = 0.25f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${formatMs(currentPositionMs)} / ${formatMs(videoDurationMs)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryButtonColor
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = activeSeg?.text ?: "Tap tool below to edit subtitle style & timing",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = TextAndIconWhite,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                tint = TextAndIconWhite.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // BOTTOM TOOLBAR: HORIZONTAL SCROLLABLE LIST (Image 2 style)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(EditorBottomTool.entries) { tool ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeTool = tool }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(GlobalBackground),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tool.icon,
                                            contentDescription = tool.title,
                                            tint = TextAndIconWhite,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tool.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                        color = TextAndIconWhite.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (activeTool == EditorBottomTool.OPACITY) {
                // ====================================================
                // OPACITY TOOL (EXACTLY AS IN THIRD SCREENSHOT)
                // Bottom thin line slider in app's theme with X & ✓
                // ====================================================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCardBackground)
                ) {
                    // Opacity Row: "Opacity"  [───●────]  "100%"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Opacity",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextAndIconWhite
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        // Very thin line slider in app's theme
                        Slider(
                            value = primaryAlphaFloat,
                            onValueChange = { newAlpha ->
                                project?.let { p ->
                                    val alphaByte = (newAlpha * 255).roundToInt().coerceIn(20, 255)
                                    val updatedHex = ((alphaByte.toLong() and 0xFFL) shl 24) or (p.style.primaryColorHex and 0x00FFFFFFL)
                                    viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = updatedHex))
                                }
                            },
                            valueRange = 0.05f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = PrimaryButtonColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    sliderState = sliderState,
                                    modifier = Modifier.height(2.5.dp),
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = PrimaryButtonColor,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    drawStopIndicator = null
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "${(primaryAlphaFloat * 100).roundToInt()}%",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite,
                            modifier = Modifier.width(44.dp),
                            textAlign = TextAlign.End
                        )
                    }

                    // Bottom Bar with Cancel (X) and Confirm (✓) (Image 3)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Done",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else if (activeTool == EditorBottomTool.FONT_SIZE) {
                // ====================================================
                // COMPACT FONT SIZE TOOL (NO EXTRA SPACE, PRESETS REMOVED)
                // ====================================================
                val currentSp = project?.style?.fontSizeSp ?: 20f

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCardBackground)
                ) {
                    // Slider Row: "Caption Font Size" [───●────] "22 sp"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Caption Font Size",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextAndIconWhite
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        Slider(
                            value = currentSp,
                            onValueChange = { newSp ->
                                project?.let { p ->
                                    viewModel.updateCaptionStyle(p.style.copy(fontSizeSp = newSp))
                                }
                            },
                            valueRange = 10f..40f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = PrimaryButtonColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    sliderState = sliderState,
                                    modifier = Modifier.height(2.5.dp),
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = PrimaryButtonColor,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    drawStopIndicator = null
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "${currentSp.toInt()} sp",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite,
                            modifier = Modifier.width(48.dp),
                            textAlign = TextAlign.End
                        )
                    }

                    // Bottom Bar with Cancel (X), Title, and Confirm (✓)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = "Font Size",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite
                        )

                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Done",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else {
                // ====================================================
                // SUB-TOOL PANEL: FONT, COLOR, ACTIVE COLOR, SIZE, ANIMATION, CAPTIONS
                // ====================================================
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxWidth()
                        .background(GlobalBackground)
                ) {
                    // Tool Content Area
                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTool) {
                            EditorBottomTool.CAPTIONS -> {
                                val segments = project?.segments ?: emptyList()
                                if (segments.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No captions available.", color = TextAndIconWhite.copy(alpha = 0.5f))
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(segments, key = { it.id }) { segment ->
                                            val isPlayingSegment = currentPositionMs in segment.startMs..segment.endMs
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        currentPositionMs = segment.startMs
                                                        exoPlayer.seekTo(segment.startMs)
                                                    },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isPlayingSegment) PrimaryButtonColor.copy(alpha = 0.25f) else SurfaceCardBackground
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${formatMs(segment.startMs)} - ${formatMs(segment.endMs)}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = if (isPlayingSegment) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.6f)
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = segment.text,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            editingSegment = segment
                                                            editedTextValue = segment.text
                                                        },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Edit,
                                                            contentDescription = "Edit Text",
                                                            tint = TextAndIconWhite.copy(alpha = 0.8f),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            EditorBottomTool.FONT_FAMILY -> {
                                var selectedFontCategory by remember { mutableStateOf(FontCategory.ALL) }
                                val filteredFonts = remember(selectedFontCategory) {
                                    if (selectedFontCategory == FontCategory.ALL) fontsList
                                    else fontsList.filter { it.category == selectedFontCategory }
                                }

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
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
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(PrimaryButtonColor.copy(alpha = 0.2f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${filteredFonts.size} फॉन्ट",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = PrimaryButtonColor
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Category filter chips
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 6.dp)
                                        ) {
                                            items(FontCategory.entries) { cat ->
                                                val isCatSelected = selectedFontCategory == cat
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(if (isCatSelected) PrimaryButtonColor else SurfaceCardBackground)
                                                        .clickable { selectedFontCategory = cat }
                                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = cat.label,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = if (isCatSelected) Color.White else TextAndIconWhite.copy(alpha = 0.8f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    items(filteredFonts, key = { it.key }) { item ->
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
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.badge,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        ),
                                                        color = if (isSelected) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.65f)
                                                    )
                                                    Spacer(modifier = Modifier.height(1.dp))
                                                    Text(
                                                        text = item.previewText,
                                                        fontFamily = item.family,
                                                        fontWeight = item.weight,
                                                        fontStyle = item.style,
                                                        fontSize = 14.sp,
                                                        color = TextAndIconWhite,
                                                        lineHeight = 18.sp
                                                    )
                                                }
                                                if (isSelected) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Icon(
                                                        imageVector = Icons.Outlined.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = PrimaryButtonColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            EditorBottomTool.COLOR -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 1. Standard Swatches
                                    item {
                                        Text(
                                            text = "Standard Colors / मुख्य रंग",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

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

                                                                    val hsv = FloatArray(3)
                                                                    android.graphics.Color.colorToHSV((colorHex and 0x00FFFFFFL).toInt(), hsv)
                                                                    customPrimaryHue = hsv[0]
                                                                    customPrimarySat = hsv[1]
                                                                    customPrimaryBri = hsv[2]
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

                                    // 2. Compact Custom Color Palette (Shorter height)
                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val currHex = (project?.style?.primaryColorHex ?: 0xFFFFFFFFL) and 0x00FFFFFFL
                                                val hexString = String.format(Locale.US, "#%06X", currHex)

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Palette,
                                                            contentDescription = null,
                                                            tint = PrimaryButtonColor,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Custom Palette / कस्टम रंग",
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                    // Live Color Hex Chip
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(GlobalBackground)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(12.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(project?.style?.primaryColorHex ?: 0xFFFFFFFFL))
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = hexString,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                }

                                                // Compact Rainbow Hue Slider (0° to 360°)
                                                Slider(
                                                    value = customPrimaryHue,
                                                    onValueChange = { newHue ->
                                                        customPrimaryHue = newHue
                                                        val rgbInt = android.graphics.Color.HSVToColor(floatArrayOf(newHue, customPrimarySat, customPrimaryBri))
                                                        val newRgb = rgbInt.toLong() and 0x00FFFFFFL
                                                        val newHex = ((primaryAlphaInt.toLong() and 0xFFL) shl 24) or newRgb
                                                        project?.let { p ->
                                                            viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = newHex))
                                                        }
                                                    },
                                                    valueRange = 0f..360f,
                                                    thumb = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(16.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(android.graphics.Color.HSVToColor(floatArrayOf(customPrimaryHue, customPrimarySat, customPrimaryBri))))
                                                                .border(2.dp, Color.White, CircleShape)
                                                        )
                                                    },
                                                    track = {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(7.dp)
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(
                                                                            Color.Red,
                                                                            Color.Yellow,
                                                                            Color.Green,
                                                                            Color.Cyan,
                                                                            Color.Blue,
                                                                            Color.Magenta,
                                                                            Color.Red
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(26.dp)
                                                )

                                                // Compact Tone / Brightness Slider (0.1f to 1f)
                                                Slider(
                                                    value = customPrimaryBri,
                                                    onValueChange = { newBri ->
                                                        customPrimaryBri = newBri
                                                        val rgbInt = android.graphics.Color.HSVToColor(floatArrayOf(customPrimaryHue, customPrimarySat, newBri))
                                                        val newRgb = rgbInt.toLong() and 0x00FFFFFFL
                                                        val newHex = ((primaryAlphaInt.toLong() and 0xFFL) shl 24) or newRgb
                                                        project?.let { p ->
                                                            viewModel.updateCaptionStyle(p.style.copy(primaryColorHex = newHex))
                                                        }
                                                    },
                                                    valueRange = 0.1f..1f,
                                                    thumb = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(14.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.White)
                                                                .border(1.5.dp, PrimaryButtonColor, CircleShape)
                                                        )
                                                    },
                                                    track = {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(6.dp)
                                                                .clip(RoundedCornerShape(3.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(
                                                                            Color.Black,
                                                                            Color(android.graphics.Color.HSVToColor(floatArrayOf(customPrimaryHue, 1f, 1f))),
                                                                            Color.White
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(24.dp)
                                                )
                                            }
                                        }
                                    }


                                }
                            }

                            EditorBottomTool.ACTIVE_COLOR -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 1. Standard Swatches
                                    item {
                                        Text(
                                            text = "Active Word Colors / एक्टिव वर्ड रंग",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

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

                                                                    val hsv = FloatArray(3)
                                                                    android.graphics.Color.colorToHSV((colorHex and 0x00FFFFFFL).toInt(), hsv)
                                                                    customHlHue = hsv[0]
                                                                    customHlSat = hsv[1]
                                                                    customHlBri = hsv[2]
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

                                    // 2. Compact Custom Color Palette for Active Word (Shorter height)
                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val currHex = (project?.style?.highlightColorHex ?: 0xFF00E5FFL) and 0x00FFFFFFL
                                                val hexString = String.format(Locale.US, "#%06X", currHex)

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Palette,
                                                            contentDescription = null,
                                                            tint = PrimaryButtonColor,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Custom Palette / कस्टम रंग",
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(GlobalBackground)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(12.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(project?.style?.highlightColorHex ?: 0xFF00E5FFL))
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = hexString,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                                            color = TextAndIconWhite
                                                        )
                                                    }
                                                }

                                                // Compact Rainbow Hue Slider (0° to 360°)
                                                Slider(
                                                    value = customHlHue,
                                                    onValueChange = { newHue ->
                                                        customHlHue = newHue
                                                        val rgbInt = android.graphics.Color.HSVToColor(floatArrayOf(newHue, customHlSat, customHlBri))
                                                        val newRgb = rgbInt.toLong() and 0x00FFFFFFL
                                                        val newHex = ((hlAlphaInt.toLong() and 0xFFL) shl 24) or newRgb
                                                        project?.let { p ->
                                                            viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = newHex))
                                                        }
                                                    },
                                                    valueRange = 0f..360f,
                                                    thumb = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(16.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(android.graphics.Color.HSVToColor(floatArrayOf(customHlHue, customHlSat, customHlBri))))
                                                                .border(2.dp, Color.White, CircleShape)
                                                        )
                                                    },
                                                    track = {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(7.dp)
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(
                                                                            Color.Red,
                                                                            Color.Yellow,
                                                                            Color.Green,
                                                                            Color.Cyan,
                                                                            Color.Blue,
                                                                            Color.Magenta,
                                                                            Color.Red
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(26.dp)
                                                )

                                                // Compact Tone / Brightness Slider (0.1f to 1f)
                                                Slider(
                                                    value = customHlBri,
                                                    onValueChange = { newBri ->
                                                        customHlBri = newBri
                                                        val rgbInt = android.graphics.Color.HSVToColor(floatArrayOf(customHlHue, customHlSat, newBri))
                                                        val newRgb = rgbInt.toLong() and 0x00FFFFFFL
                                                        val newHex = ((hlAlphaInt.toLong() and 0xFFL) shl 24) or newRgb
                                                        project?.let { p ->
                                                            viewModel.updateCaptionStyle(p.style.copy(highlightColorHex = newHex))
                                                        }
                                                    },
                                                    valueRange = 0.1f..1f,
                                                    thumb = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(14.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.White)
                                                                .border(1.5.dp, PrimaryButtonColor, CircleShape)
                                                        )
                                                    },
                                                    track = {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(6.dp)
                                                                .clip(RoundedCornerShape(3.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(
                                                                            Color.Black,
                                                                            Color(android.graphics.Color.HSVToColor(floatArrayOf(customHlHue, 1f, 1f))),
                                                                            Color.White
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(24.dp)
                                                )
                                            }
                                        }
                                    }


                                }
                            }

                            EditorBottomTool.ANIMATION -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Text(
                                            text = "Animation Style / एनीमेशन स्टाइल",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    val animStyles = listOf(
                                        Triple("None", "Static clean subtitle without animation", AnimationType.NONE),
                                        Triple("Karaoke Word-by-Word", "Dynamic karaoke highlight as spoken", AnimationType.KARAOKE_HIGHLIGHT),
                                        Triple("Pop-In Scale", "Bouncy scale in on each phrase", AnimationType.POP_IN),
                                        Triple("Fade In", "Smooth cinematic opacity fade", AnimationType.FADE_IN),
                                        Triple("Typewriter", "Progressive typewriter reveal", AnimationType.TYPEWRITER),
                                        Triple("Bounce", "Dynamic playful bounce on speech", AnimationType.BOUNCE)
                                    )

                                    items(animStyles) { (name, desc, animType) ->
                                        val isSel = project?.animation?.type == animType
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    project?.let { p ->
                                                        viewModel.updateCaptionAnimation(p.animation.copy(type = animType))
                                                    }
                                                },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSel) PrimaryButtonColor.copy(alpha = 0.22f) else SurfaceCardBackground
                                            ),
                                            border = if (isSel) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryButtonColor) else null,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = name,
                                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = TextAndIconWhite
                                                    )
                                                    Text(
                                                        text = desc,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextAndIconWhite.copy(alpha = 0.65f)
                                                    )
                                                }
                                                if (isSel) {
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

                            else -> {}
                        }
                    }

                    // Bottom Confirmation Bar for Active Tool: [X]  Title  [✓]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(SurfaceCardBackground)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextAndIconWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = activeTool?.title ?: "",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextAndIconWhite
                        )

                        IconButton(
                            onClick = { activeTool = null },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Done",
                                tint = PrimaryButtonColor,
                                modifier = Modifier.size(24.dp)
                            )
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
