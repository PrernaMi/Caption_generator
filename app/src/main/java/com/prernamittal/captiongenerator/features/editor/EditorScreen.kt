package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.core.analytics.Analytics
import com.prernamittal.captiongenerator.core.theme.OnButtonFill
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import com.prernamittal.captiongenerator.core.theme.ButtonFill
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.prernamittal.captiongenerator.ai.translate.CaptionTranslator
import com.prernamittal.captiongenerator.core.files.ProjectAudioStore
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.data.local.StyleTemplate
import com.prernamittal.captiongenerator.data.local.StyleTemplateStore
import com.prernamittal.captiongenerator.data.local.applyTo
import com.prernamittal.captiongenerator.domain.models.CanvasRatio
import com.prernamittal.captiongenerator.domain.models.CaptionLanguageMode
import com.prernamittal.captiongenerator.domain.models.ProjectAudio
import com.prernamittal.captiongenerator.media.audio.FfmpegAudioExtractor
import com.prernamittal.captiongenerator.media.rendering.SubtitleFormats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.R
import androidx.compose.ui.res.painterResource
import android.content.Intent
import android.content.Context
import android.content.ClipData
import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.PI

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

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
import com.prernamittal.captiongenerator.domain.models.FrameSize
import androidx.compose.foundation.layout.widthIn
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.SuccessGreen
import com.prernamittal.captiongenerator.core.theme.StudioCard
import com.prernamittal.captiongenerator.core.theme.TextMuted
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.StudioSlider
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.domain.models.AnimationType
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.ExportResolution
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import com.prernamittal.captiongenerator.media.rendering.CaptionFileSaver
import com.prernamittal.captiongenerator.media.rendering.CaptionRenderer
import com.prernamittal.captiongenerator.media.rendering.CaptionShapes
import com.prernamittal.captiongenerator.media.rendering.TransformerVideoExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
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
enum class EditorBottomTool(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    /** A short panel under the full-size video, instead of a panel that takes half the screen. */
    val compact: Boolean = false
) {
    CAPTIONS("Captions", AppIcons.Captions),
    TRANSLATE("Translate", AppIcons.Languages),
    FONT_FAMILY("Font", AppIcons.Type),
    FONT_SIZE("Size", AppIcons.ALargeSmall, compact = true),
    COLOR("Color", AppIcons.Palette),
    ACTIVE_COLOR("Highlight", AppIcons.Sparkles),
    BACKGROUND_STYLE("Style", AppIcons.Layers),
    OPACITY("Opacity", AppIcons.Droplet, compact = true),
    ANIMATION("Animation", AppIcons.WandSparkles),
    CANVAS("Ratio", AppIcons.Ratio, compact = true),
    TRIM("Trim", AppIcons.Scissors, compact = true),
    AUDIO("Audio", AppIcons.Music)
}



data class StylePresetItem(
    val id: String,
    val title: String,
    val desc: String,
    val bgHex: Long,
    val radiusDp: Float,
    val upper: Boolean,
    val align: String,
    val borderHex: Long = 0L,
    val textColorHex: Long? = null
)

enum class AnimationCategory(val label: String) {
    ALL("All (60)"),
    KARAOKE("Karaoke"),
    POP("Pop & Scale"),
    BOUNCE("Bounce & Jump"),
    MOTION("Slide & Motion"),
    GLOW("Glow & Fade"),
    TECH("Glitch & 3D")
}

data class AnimationStyleItem(
    val type: AnimationType,
    val title: String,
    val description: String,
    val category: AnimationCategory,
    val sampleText: String = "सुपरहिट वायरल रील कैप्शन"
)

val animationStylesList = listOf(
    // 0: None
    AnimationStyleItem(AnimationType.NONE, "Static Clean • बिना एनीमेशन", "साधारण और शांत सबटाइटल", AnimationCategory.ALL, "साफ़ और सादा सबटाइटल"),

    // 1-10: KARAOKE WORD-BY-WORD
    AnimationStyleItem(AnimationType.KARAOKE_HIGHLIGHT, "Classic Karaoke • कराओके क्लासिक", "शब्द-दर-शब्द आकर्षक कराओके हाईलाइट", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_POP, "Karaoke Pop • कराओके पॉप", "बोलते ही शब्द बड़ा होकर पॉप करता है", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_GLOW, "Neon Karaoke • नियॉन कराओके", "शब्द पर नियॉन पीले रंग की रोशनी", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_BOUNCE, "Bouncing Karaoke • बाउंस कराओके", "बोलते ही शब्द ऊपर उछलता है", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_BOX, "Marker Box • मार्कर बॉक्स", "सक्रिय शब्द के पीछे बैकग्राउंड बॉक्स", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_UNDERLINE, "Dynamic Underline • रनिंग अंडरलाइन", "शब्द के नीचे चमकती हुई रेखा", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_COLOR_SHIFT, "Rainbow Karaoke • सतरंगी कराओके", "सक्रिय शब्द का रंग बदलता है", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_ZOOM_IN, "Word Punch • वर्ड पंच", "शब्द सीधे स्क्रीन की ओर ज़ूम होता है", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_FLASH, "Flash Spotlight • फ्लैश कराओके", "शब्द पर तुरंत चमकदार फ्लैश", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),
    AnimationStyleItem(AnimationType.KARAOKE_WAVE, "Wave Karaoke • तरंग कराओके", "शब्दों की लहरदार तरंग चाल", AnimationCategory.KARAOKE, "सुपरहिट वायरल कैप्शन"),

    // 11-20: POP & SCALE
    AnimationStyleItem(AnimationType.POP_IN, "Pop In Scale • स्मूथ पॉप इन", "प्रत्येक पंक्ति का स्मूथ स्केल पॉप", AnimationCategory.POP, "VIRAL REEL HOOK"),
    AnimationStyleItem(AnimationType.POP_HEAVY, "Heavy Slam • महाबोल्ड पॉप", "धमाकेदार वायरल रील्स इम्पैक्ट", AnimationCategory.POP, "BREAKING NEWS HOOK"),
    AnimationStyleItem(AnimationType.ZOOM_IN, "Smooth Zoom • ज़ूम इन", "सिनेमैटिक लगातार ज़ूम इन", AnimationCategory.POP, "WATCH TILL END"),
    AnimationStyleItem(AnimationType.ZOOM_OUT, "Zoom Out Reveal • ज़ूम आउट", "बड़ा होकर शांत फ़ोकस में आना", AnimationCategory.POP, "DON'T MISS THIS"),
    AnimationStyleItem(AnimationType.PULSE, "Heartbeat Pulse • हार्टबीट पल्स", "धड़कन की तरह नियमित पल्सिंग", AnimationCategory.POP, "100% VIRAL SECRET"),
    AnimationStyleItem(AnimationType.RUBBER_BAND, "Rubber Band • रबर बैंड स्नैप", "रबर की तरह खिंचकर वापस आना", AnimationCategory.POP, "TRENDING SHORTS"),
    AnimationStyleItem(AnimationType.JELLO_POP, "Jello Wobble • जेली वॉबल", "जेली की तरह लचीला कंपन", AnimationCategory.POP, "SUPER FUNNY CLIP"),
    AnimationStyleItem(AnimationType.TADA_POP, "Tada Surprise • टा-डा सरप्राइज़", "उत्साह भरा जश्न वाइब", AnimationCategory.POP, "SPECIAL ANNOUNCEMENT"),
    AnimationStyleItem(AnimationType.SQUASH_STRETCH, "Squash & Stretch • कार्टून मोशन", "दबकर ऊपर खिंचने वाला एनिमेशन", AnimationCategory.POP, "BOUNCY ANIMATION"),
    AnimationStyleItem(AnimationType.POP_ROTATING, "Twist Pop • ट्विस्ट पॉप", "हल्के घुमाव के साथ पॉप", AnimationCategory.POP, "CRAZY REACTION"),

    // 21-30: BOUNCE & JUMP
    AnimationStyleItem(AnimationType.BOUNCE, "Playful Bounce • क्लासिक बाउंस", "ऊर्जावान ऊँचा बाउंसिंग मोशन", AnimationCategory.BOUNCE, "ENERGY JUMP REEL"),
    AnimationStyleItem(AnimationType.BOUNCE_DOUBLE, "Double Hop • डबल जंप", "दो बार तेज़ उछल-कूद", AnimationCategory.BOUNCE, "QUICK DOUBLE HOP"),
    AnimationStyleItem(AnimationType.DROP_BOUNCE, "Drop & Bounce • ऊपर से ड्रॉप", "ऊपर से गिरकर ज़मीन पर उछलना", AnimationCategory.BOUNCE, "FALL FROM SKY"),
    AnimationStyleItem(AnimationType.TRAMPOLINE, "Trampoline • ट्रैम्पोलिन", "ऊँचा और लोचदार उछाल", AnimationCategory.BOUNCE, "MEGA HIGH BOUNCE"),
    AnimationStyleItem(AnimationType.SPRING_BOUNCE, "Spring Coil • स्प्रिंग मोशन", "स्प्रिंग की तरह हिलकर स्थिर होना", AnimationCategory.BOUNCE, "SPRINGY CAPTIONS"),
    AnimationStyleItem(AnimationType.FLOAT_BOUNCE, "Soft Float • फ्लोटिंग वेव", "बादलों की तरह तैरता हुआ सबटाइटल", AnimationCategory.BOUNCE, "CALM FLOATING VIBE"),
    AnimationStyleItem(AnimationType.PENDULUM_SWING, "Pendulum Swing • पेंडुलम झूला", "घड़ी के पेंडुलम की तरह झूलना", AnimationCategory.BOUNCE, "SWINGING PENDULUM"),
    AnimationStyleItem(AnimationType.HEAD_BOB, "Rhythm Bob • रिदम बॉब", "म्यूज़िक बीट के साथ बॉबिंग", AnimationCategory.BOUNCE, "MUSIC BEAT SYNC"),
    AnimationStyleItem(AnimationType.VERTICAL_LEAP, "Power Leap • पावर लीप", "नीचे से तेज़ छलांग", AnimationCategory.BOUNCE, "HIGH POWER JUMP"),
    AnimationStyleItem(AnimationType.GROUND_SLAM, "Earthquake Slam • अर्थक्वेक स्लैम", "ज़ोरदार प्रहार और हल्का कंपन", AnimationCategory.BOUNCE, "EARTHQUAKE IMPACT"),

    // 31-40: SLIDE & MOTION
    AnimationStyleItem(AnimationType.SLIDE_UP, "Slide Up • नीचे से स्लाइड", "स्मूथ ऊपर की ओर प्रवेश", AnimationCategory.MOTION, "SMOOTH SLIDE UP"),
    AnimationStyleItem(AnimationType.SLIDE_DOWN, "Slide Down • ऊपर से स्लाइड", "ऊपर से नीचे की ओर प्रवेश", AnimationCategory.MOTION, "SMOOTH SLIDE DOWN"),
    AnimationStyleItem(AnimationType.SLIDE_LEFT, "Slide Left • बाएं से स्लाइड", "बाईं तरफ से तेजी से आना", AnimationCategory.MOTION, "SLIDE FROM LEFT"),
    AnimationStyleItem(AnimationType.SLIDE_RIGHT, "Slide Right • दाएं से स्लाइड", "दाईं तरफ से तेजी से आना", AnimationCategory.MOTION, "SLIDE FROM RIGHT"),
    AnimationStyleItem(AnimationType.WIPE_RIGHT, "Curtain Wipe • पर्दा वाइप", "पर्दे की तरह खुलता हुआ सबटाइटल", AnimationCategory.MOTION, "CINEMATIC CURTAIN"),
    AnimationStyleItem(AnimationType.DIAGONAL_SLIDE, "Diagonal Slide • तिरछा स्लाइड", "कोने से तिरछा खिसकना", AnimationCategory.MOTION, "DIAGONAL MOTION"),
    AnimationStyleItem(AnimationType.SWAP_TRACK, "Ticker Glide • न्यूज़ टिकर", "समाचार पट्टी की तरह लगातार प्रवाह", AnimationCategory.MOTION, "BREAKING NEWS TICKER"),
    AnimationStyleItem(AnimationType.SPLIT_OPEN, "Split Expand • स्प्लिट एक्सपैंड", "बीच में से दोनों तरफ फैलना", AnimationCategory.MOTION, "SPLIT FROM CENTER"),
    AnimationStyleItem(AnimationType.ROLL_IN, "Roll In Wheel • रोलिंग इन", "पहिये की तरह घूमते हुए आना", AnimationCategory.MOTION, "ROLLING IN TEXT"),
    AnimationStyleItem(AnimationType.DRIFT_CINEMATIC, "Cinematic Drift • सिनेमैटिक ड्रिफ्ट", "हॉलीवुड स्टाइल धीमा ड्रिफ्ट", AnimationCategory.MOTION, "HOLLYWOOD DRIFT"),

    // 41-50: GLOW & FADE
    AnimationStyleItem(AnimationType.FADE_IN, "Cinematic Fade • सिनेमैटिक फेड", "सुंदर और कोमल पारदर्शिता फेड", AnimationCategory.GLOW, "BEAUTIFUL FADE IN"),
    AnimationStyleItem(AnimationType.NEON_PULSE, "Neon Glow Pulse • नियॉन पल्स", "नियॉन रोशनी की रंगीन चमक", AnimationCategory.GLOW, "NEON GLOW AURA"),
    AnimationStyleItem(AnimationType.FLASH_STROBE, "Strobe Flash • स्ट्रोब फ्लैश", "ऊर्जावान डिस्को फ्लैश", AnimationCategory.GLOW, "DISCO FLASH STROBE"),
    AnimationStyleItem(AnimationType.SHIMMER_SWEEP, "Shimmer Sweep • गोल्डन शिमर", "अक्षरों पर चमकती सुनहरी किरण", AnimationCategory.GLOW, "GOLDEN SHIMMER LIGHT"),
    AnimationStyleItem(AnimationType.COLOR_CYCLE, "RGB Spectrum • कलर साइकल", "इंद्रधनुषी रंगों का चक्र", AnimationCategory.GLOW, "RAINBOW COLOR CYCLE"),
    AnimationStyleItem(AnimationType.BREATHE, "Soft Breathe • ब्रीदिंग ग्लो", "धीमी सांस की तरह रोशनी कम-ज्यादा", AnimationCategory.GLOW, "GENTLE BREATHING"),
    AnimationStyleItem(AnimationType.FIRE_GLOW, "Fire Spark • फायर ग्लो", "आग के अंगारों की तरह चमक", AnimationCategory.GLOW, "FIRE BURNING GLOW"),
    AnimationStyleItem(AnimationType.CYAN_ELECTRIC, "Electric Cyan • इलेक्ट्रिक सायन", "बिजली जैसी सायन चमक", AnimationCategory.GLOW, "ELECTRIC HIGH VOLT"),
    AnimationStyleItem(AnimationType.FADE_SCALE, "Ghost Fade • घोस्ट फेड", "फेड और धीमी जूमिंग एक साथ", AnimationCategory.GLOW, "GHOSTLY MYSTERY"),
    AnimationStyleItem(AnimationType.SMOKE_DISSOLVE, "Smoke Dissolve • स्मोक फेड", "धुएं की तरह तैरता हुआ प्रभाव", AnimationCategory.GLOW, "SMOKY FLOATING FADE"),

    // 51-60: GLITCH, TECH & 3D
    AnimationStyleItem(AnimationType.TYPEWRITER, "Typewriter Retro • टाइपराइटर", "अक्षर-दर-अक्षर टाइपिंग प्रभाव", AnimationCategory.TECH, "टाइपराइटर फॉन्ट"),
    AnimationStyleItem(AnimationType.CYBER_CURSOR, "Terminal Hacker • साइबर टर्मिनल", "ब्लिंकिंग कर्सर के साथ कोडिंग स्टाइल", AnimationCategory.TECH, "SYSTEM.READY >_"),
    AnimationStyleItem(AnimationType.RGB_GLITCH, "Chromatic Glitch • ग्लिच कंपन", "RGB चैनल कंपन और शेक", AnimationCategory.TECH, "GLITCH OVERLOAD"),
    AnimationStyleItem(AnimationType.FLIP_3D_X, "3D Card Flip • 3D फ्लिप", "3D कार्ड की तरह पलटना", AnimationCategory.TECH, "3D HORIZONTAL FLIP"),
    AnimationStyleItem(AnimationType.FLIP_3D_Y, "3D Coin Spin • 3D कॉइन स्पिन", "सिक्के की तरह 3D घूमना", AnimationCategory.TECH, "3D COIN SPINNING"),
    AnimationStyleItem(AnimationType.SHAKE_EARTHQUAKE, "Screen Shake • स्क्रीन शेक", "तेज़ भूकंप कंपन प्रभाव", AnimationCategory.TECH, "INTENSE EARTHQUAKE"),
    AnimationStyleItem(AnimationType.MATRIX_REVEAL, "Digital Code • मैट्रिक्स डिजिटल", "डिजिटल हैकर कोड डिकोडिंग", AnimationCategory.TECH, "DECODING MATRIX"),
    AnimationStyleItem(AnimationType.LETTER_EXPAND, "Letter Expand • लेटर एक्सपैंड", "अक्षरों के बीच का खिंचाव", AnimationCategory.TECH, "WIDE EXPANDING TEXT"),
    AnimationStyleItem(AnimationType.SWING_3D, "3D Door Swing • 3D डोर स्विंग", "दरवाजे की तरह 3D खुलना", AnimationCategory.TECH, "3D DOOR SWING OPEN")
)

@Composable
fun LiveAnimationCardPreview(
    animType: AnimationType,
    progress: Float,
    sampleText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val isKaraoke = animType.name.startsWith("KARAOKE")
        if (isKaraoke) {
            // Word-by-word karaoke demonstration
            val words = sampleText.split(" ")
            val activeIndex = (progress * words.size).toInt().coerceIn(0, words.lastIndex)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                words.forEachIndexed { idx, w ->
                    val isActive = idx == activeIndex
                    when (animType) {
                        AnimationType.KARAOKE_POP -> {
                            val wordScale = if (isActive) 1.25f else 0.95f
                            Text(
                                text = w,
                                color = if (isActive) AccentOnDark else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal,
                                fontSize = 13.sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = wordScale
                                    scaleY = wordScale
                                }
                            )
                        }
                        AnimationType.KARAOKE_BOUNCE -> {
                            val bounceY = if (isActive) -7f else 0f
                            Text(
                                text = w,
                                color = if (isActive) Color(0xFFFFD700) else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal,
                                fontSize = 13.sp,
                                modifier = Modifier.graphicsLayer { translationY = bounceY }
                            )
                        }
                        AnimationType.KARAOKE_BOX -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isActive) PrimaryButtonColor.copy(alpha = 0.35f) else Color.Transparent)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = w,
                                    color = if (isActive) Color.White else TextAndIconWhite.copy(alpha = 0.6f),
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        AnimationType.KARAOKE_GLOW -> {
                            Text(
                                text = w,
                                color = if (isActive) Color(0xFFFFE600) else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.Black else FontWeight.Normal,
                                fontSize = if (isActive) 14.sp else 12.sp
                            )
                        }
                        AnimationType.KARAOKE_COLOR_SHIFT -> {
                            val activeColor = if (isActive) {
                                Color(android.graphics.Color.HSVToColor(floatArrayOf((progress * 360f) % 360f, 1f, 1f)))
                            } else {
                                TextAndIconWhite.copy(alpha = 0.6f)
                            }
                            Text(
                                text = w,
                                color = activeColor,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                        AnimationType.KARAOKE_UNDERLINE -> {
                            Text(
                                text = w,
                                color = if (isActive) AccentOnDark else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                textDecoration = if (isActive) TextDecoration.Underline else TextDecoration.None,
                                fontSize = 13.sp
                            )
                        }
                        AnimationType.KARAOKE_ZOOM_IN -> {
                            val wordScale = if (isActive) 1.32f else 0.92f
                            Text(
                                text = w,
                                color = if (isActive) Color(0xFF00E5FF) else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.Black else FontWeight.Normal,
                                fontSize = 13.sp,
                                modifier = Modifier.graphicsLayer { scaleX = wordScale; scaleY = wordScale }
                            )
                        }
                        AnimationType.KARAOKE_FLASH -> {
                            Text(
                                text = w,
                                color = if (isActive) Color.White else TextAndIconWhite.copy(alpha = 0.55f),
                                fontWeight = if (isActive) FontWeight.Black else FontWeight.Normal,
                                fontSize = if (isActive) 14.sp else 12.sp
                            )
                        }
                        AnimationType.KARAOKE_WAVE -> {
                            val waveY = sin(progress * 4f * PI.toFloat() + idx * 1.4f) * 5f
                            Text(
                                text = w,
                                color = if (isActive) AccentOnDark else TextAndIconWhite.copy(alpha = 0.75f),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                modifier = Modifier.graphicsLayer { translationY = waveY }
                            )
                        }
                        else -> {
                            // Standard KARAOKE_HIGHLIGHT
                            Text(
                                text = w,
                                color = if (isActive) AccentOnDark else TextAndIconWhite.copy(alpha = 0.6f),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                fontSize = if (isActive) 14.sp else 12.sp
                            )
                        }
                    }
                }
            }
        } else {
            // Phrase & single text animations
            when (animType) {
                AnimationType.POP_IN -> {
                    val s = 0.85f + 0.3f * abs(sin(progress * PI.toFloat()))
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s }
                    )
                }
                AnimationType.POP_HEAVY -> {
                    val s = 0.8f + 0.45f * abs(sin(progress * PI.toFloat()))
                    Text(
                        text = sampleText,
                        color = AccentOnDark,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s }
                    )
                }
                AnimationType.ZOOM_IN -> {
                    val s = 0.85f + 0.35f * progress
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s }
                    )
                }
                AnimationType.ZOOM_OUT -> {
                    val s = 1.25f - 0.3f * progress
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s }
                    )
                }
                AnimationType.PULSE -> {
                    val s = 1f + 0.15f * sin(progress * 4f * PI.toFloat())
                    Text(
                        text = sampleText,
                        color = Color(0xFFFF5252),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s }
                    )
                }
                AnimationType.RUBBER_BAND -> {
                    val sx = 1f + 0.3f * sin(progress * 2f * PI.toFloat())
                    val sy = 1f - 0.2f * sin(progress * 2f * PI.toFloat())
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = sx; scaleY = sy }
                    )
                }
                AnimationType.JELLO_POP -> {
                    val rot = sin(progress * 4f * PI.toFloat()) * 8f
                    val sx = 1f + 0.12f * cos(progress * 4f * PI.toFloat())
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { rotationZ = rot; scaleX = sx }
                    )
                }
                AnimationType.TADA_POP -> {
                    val s = 1f + 0.15f * sin(progress * 2f * PI.toFloat())
                    val rot = sin(progress * 6f * PI.toFloat()) * 9f
                    Text(
                        text = sampleText,
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s; rotationZ = rot }
                    )
                }
                AnimationType.BOUNCE, AnimationType.TRAMPOLINE, AnimationType.VERTICAL_LEAP -> {
                    val ty = -abs(sin(progress * 2f * PI.toFloat())) * 14f
                    Text(
                        text = sampleText,
                        color = AccentOnDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty }
                    )
                }
                AnimationType.BOUNCE_DOUBLE -> {
                    val ty = -abs(sin(progress * 4f * PI.toFloat())) * 9f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty }
                    )
                }
                AnimationType.DROP_BOUNCE -> {
                    val fallProgress = (progress * 2f).coerceAtMost(1f)
                    val ty = (1f - fallProgress) * -18f + sin(fallProgress * PI.toFloat()) * -4f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty }
                    )
                }
                AnimationType.FLOAT_BOUNCE -> {
                    val ty = sin(progress * 2f * PI.toFloat()) * 6f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty }
                    )
                }
                AnimationType.PENDULUM_SWING -> {
                    val rot = sin(progress * 2f * PI.toFloat()) * 16f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { rotationZ = rot }
                    )
                }
                AnimationType.SLIDE_UP -> {
                    val ty = (1f - (progress * 2f).coerceAtMost(1f)) * 22f
                    val a = (progress * 2f).coerceAtMost(1f)
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty; alpha = a }
                    )
                }
                AnimationType.SLIDE_DOWN -> {
                    val ty = -((1f - (progress * 2f).coerceAtMost(1f)) * 22f)
                    val a = (progress * 2f).coerceAtMost(1f)
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationY = ty; alpha = a }
                    )
                }
                AnimationType.SLIDE_LEFT -> {
                    val tx = (1f - (progress * 2f).coerceAtMost(1f)) * 30f
                    val a = (progress * 2f).coerceAtMost(1f)
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationX = tx; alpha = a }
                    )
                }
                AnimationType.SLIDE_RIGHT -> {
                    val tx = -((1f - (progress * 2f).coerceAtMost(1f)) * 30f)
                    val a = (progress * 2f).coerceAtMost(1f)
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationX = tx; alpha = a }
                    )
                }
                AnimationType.SWAP_TRACK -> {
                    val tx = sin(progress * 2f * PI.toFloat()) * 25f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationX = tx }
                    )
                }
                AnimationType.ROLL_IN -> {
                    val rot = (1f - (progress * 2f).coerceAtMost(1f)) * 180f
                    val tx = (1f - (progress * 2f).coerceAtMost(1f)) * -30f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { rotationZ = rot; translationX = tx }
                    )
                }
                AnimationType.FADE_IN, AnimationType.FADE_SCALE, AnimationType.SMOKE_DISSOLVE -> {
                    val a = 0.15f + 0.85f * abs(sin(progress * PI.toFloat()))
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { alpha = a }
                    )
                }
                AnimationType.NEON_PULSE -> {
                    val neonColor = if ((progress * 4f).toInt() % 2 == 0) PrimaryButtonColor else Color(0xFFFF007F)
                    Text(
                        text = sampleText,
                        color = neonColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
                AnimationType.FLASH_STROBE -> {
                    val a = if ((progress * 10f).toInt() % 2 == 0) 1f else 0.25f
                    Text(
                        text = sampleText,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { alpha = a }
                    )
                }
                AnimationType.COLOR_CYCLE -> {
                    val hsvColor = Color(android.graphics.Color.HSVToColor(floatArrayOf((progress * 360f) % 360f, 0.85f, 1f)))
                    Text(
                        text = sampleText,
                        color = hsvColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
                AnimationType.TYPEWRITER -> {
                    val charLen = (progress * (sampleText.length + 3)).toInt().coerceIn(1, sampleText.length)
                    val cursor = if ((progress * 8f).toInt() % 2 == 0) "_" else ""
                    Text(
                        text = sampleText.take(charLen) + cursor,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                AnimationType.CYBER_CURSOR -> {
                    val charLen = (progress * (sampleText.length + 3)).toInt().coerceIn(1, sampleText.length)
                    val cursor = if ((progress * 8f).toInt() % 2 == 0) "█" else ""
                    Text(
                        text = sampleText.take(charLen) + cursor,
                        color = Color(0xFF00FF66),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                AnimationType.RGB_GLITCH, AnimationType.SHAKE_EARTHQUAKE -> {
                    val jitter = if ((progress * 12f).toInt() % 3 == 0) sin(progress * 30f * PI.toFloat()) * 6f else 0f
                    Text(
                        text = sampleText,
                        color = if (jitter != 0f) Color(0xFFFF0055) else TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { translationX = jitter }
                    )
                }
                AnimationType.FLIP_3D_X -> {
                    val rotX = sin(progress * 2f * PI.toFloat()) * 65f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { rotationX = rotX }
                    )
                }
                AnimationType.FLIP_3D_Y -> {
                    val rotY = sin(progress * 2f * PI.toFloat()) * 65f
                    Text(
                        text = sampleText,
                        color = TextAndIconWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { rotationY = rotY }
                    )
                }
                else -> {
                    Text(
                        text = animatedPhraseText(animType, progress, sampleText),
                        color = animatedPhraseColor(animType, progress, TextAndIconWhite),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        letterSpacing = animatedPhraseLetterSpacing(animType, progress),
                        modifier = animatedPhraseGraphicsModifier(animType, progress)
                    )
                }
            }
        }
    }
}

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
    // Sub-tab state for quick switches if needed
    var selectedStyleSubTab by remember { mutableIntStateOf(0) }

    // Finger draggable caption position offset state
    val captionRenderer = remember { CaptionRenderer(context.applicationContext) }
    var draggedStyle by remember { mutableStateOf<CaptionStyle?>(null) }
    var isDraggingCaption by remember { mutableStateOf(false) }

    // Kept here so the tool row stays where the user scrolled it after a tool is closed
    val toolbarState = rememberLazyListState()

    // Caption editing dialog state
    var editingSegment by remember { mutableStateOf<CaptionSegment?>(null) }
    var newCaptionRange by remember { mutableStateOf<CaptionEditing.Range?>(null) }

    // Inline video/project title rename state
    var isEditingTitle by remember { mutableStateOf(false) }
    var editedProjectName by remember { mutableStateOf("") }
    val titleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingTitle) {
        if (isEditingTitle) {
            titleFocusRequester.requestFocus()
        }
    }

    // Full screen shows only the video and its playback controls
    var isFullscreen by remember { mutableStateOf(false) }

    // Intercept system Back when full screen, a sub-tool panel or title edit is open
    BackHandler(enabled = isFullscreen || activeTool != null || isEditingTitle) {
        if (isFullscreen) {
            isFullscreen = false
        } else if (isEditingTitle) {
            isEditingTitle = false
        } else {
            activeTool = null
        }
    }

    // Export state
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var exportedVideoUri by remember { mutableStateOf<String?>(null) }
    var exportJob by remember { mutableStateOf<Job?>(null) }
    var exportErrorMessage by remember { mutableStateOf<String?>(null) }
    var showExportSheet by remember { mutableStateOf(false) }
    var videoPixelSize by remember { mutableStateOf(FrameSize(1080, 1920)) }

    // Translation to English
    val translator = remember {
        CaptionTranslator(context.applicationContext, FfmpegAudioExtractor(context.applicationContext))
    }
    var translateState by remember { mutableStateOf<TranslateState>(TranslateState.Idle) }
    var translateJob by remember { mutableStateOf<Job?>(null) }
    var languagePackReady by remember { mutableStateOf(translator.isLanguagePackReady()) }

    // Saved style templates
    val templateStore = remember { StyleTemplateStore(context.applicationContext) }
    var templates by remember { mutableStateOf<List<StyleTemplate>>(emptyList()) }
    var namingTemplate by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { templates = templateStore.load() }

    // Added sound, caption files and the questions asked before captions are replaced
    val audioStore = remember { ProjectAudioStore(context.applicationContext) }
    var addingAudio by remember { mutableStateOf(false) }
    var confirmRegenerate by remember { mutableStateOf(false) }
    var importedCaptions by remember { mutableStateOf<List<CaptionSegment>?>(null) }

    fun addAudio(slot: ProjectAudioStore.Slot, picked: Uri?) {
        val projectId = project?.id
        if (picked == null || projectId == null) return
        coroutineScope.launch {
            addingAudio = true
            val track = audioStore.keep(projectId, slot, picked)
            addingAudio = false
            if (track == null) {
                Toast.makeText(context, "Could not open this file. Try another one.", Toast.LENGTH_LONG).show()
            } else {
                viewModel.updateProject {
                    when (slot) {
                        ProjectAudioStore.Slot.VOICE_OVER -> it.copy(audio = it.audio.copy(voiceOver = track))
                        // Music sits behind the speech, so it starts quieter
                        ProjectAudioStore.Slot.MUSIC -> it.copy(audio = it.audio.copy(music = track.copy(volume = 0.35f)))
                    }
                }
            }
        }
    }
    val pickVoiceOver = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        addAudio(ProjectAudioStore.Slot.VOICE_OVER, it)
    }
    val pickMusic = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        addAudio(ProjectAudioStore.Slot.MUSIC, it)
    }
    val pickCaptionFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) coroutineScope.launch {
            val parsed = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(picked)?.use { input ->
                        // Subtitle files are small; anything larger is not one
                        val bytes = input.readNBytesCompat(MAX_CAPTION_FILE_BYTES)
                        SubtitleFormats.parse(String(bytes, Charsets.UTF_8)) { UUID.randomUUID().toString() }
                    }
                }.getOrNull().orEmpty()
            }
            if (parsed.isNotEmpty()) Analytics.log("caption_file_imported", "captions" to parsed.size)
            when {
                parsed.isEmpty() -> Toast.makeText(
                    context, "No captions found. Choose an .srt or .vtt file.", Toast.LENGTH_LONG
                ).show()
                project?.segments.isNullOrEmpty() -> viewModel.replaceSegments(parsed)
                else -> importedCaptions = parsed
            }
        }
    }

    fun startTranslation() {
        val current = project ?: return
        Analytics.log("translate_started", "language" to current.selectedLanguageCode)
        translateJob = coroutineScope.launch {
            try {
                if (!languagePackReady) {
                    translateState = TranslateState.Downloading(0f)
                    val download = translator.downloadLanguagePack { translateState = TranslateState.Downloading(it) }
                    if (download.isFailure) {
                        translateState = TranslateState.Failed("Download failed. Check your internet connection and try again.")
                        return@launch
                    }
                    languagePackReady = true
                }
                translateState = TranslateState.Translating(0f)
                val result = translator.translate(current) { translateState = TranslateState.Translating(it) }
                val translated = result.getOrNull()
                if (translated == null) {
                    translateState = TranslateState.Failed(
                        result.exceptionOrNull()?.message ?: "Could not translate the captions. Please try again."
                    )
                    Analytics.log("translate_failed")
                    return@launch
                }
                Analytics.log("translate_done", "captions" to translated.size)
                // Captions may have been edited meanwhile, so the result is matched by caption
                val byId = translated.associate { it.id to it.translation }
                viewModel.updateProject { latest ->
                    latest.copy(
                        segments = latest.segments.map { it.copy(translation = byId[it.id] ?: it.translation) },
                        captionLanguageMode = if (latest.captionLanguageMode == CaptionLanguageMode.ORIGINAL) {
                            CaptionLanguageMode.BOTH
                        } else {
                            latest.captionLanguageMode
                        }
                    )
                }
                translateState = TranslateState.Idle
            } finally {
                // Cancelled part-way
                if (translateState is TranslateState.Downloading || translateState is TranslateState.Translating) {
                    translateState = TranslateState.Idle
                }
            }
        }
    }

    // Media3 ExoPlayer Instance
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            playWhenReady = false
        }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var videoAspect by remember { mutableFloatStateOf(9f / 16f) }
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
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspect = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                    videoPixelSize = FrameSize(
                        (videoSize.width * videoSize.pixelWidthHeightRatio).roundToInt(),
                        videoSize.height
                    )
                }
            }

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
            delay(25)
        }
    }

    // The part of the video that is kept. Caption times always count from the original start.
    val trimStartMs = (project?.trimStartMs ?: 0L).coerceIn(0L, (videoDurationMs - 1).coerceAtLeast(0L))
    val trimEndMs = (project?.trimEndOr(videoDurationMs) ?: videoDurationMs).coerceAtLeast(trimStartMs + 1)
    val keptMs = trimEndMs - trimStartMs
    val shownProgress = ((currentPositionMs - trimStartMs).toFloat() / keptMs).coerceIn(0f, 1f)

    // Added sound plays from players of its own, kept in step with the video
    val projectAudio = project?.audio ?: ProjectAudio()
    val voicePlayer = rememberSoundPlayer(projectAudio.voiceOver?.uri, projectAudio.voiceOver?.volume ?: 1f, loop = false)
    val musicPlayer = rememberSoundPlayer(projectAudio.music?.uri, projectAudio.music?.volume ?: 1f, loop = true)
    LaunchedEffect(projectAudio.originalVolume) { exoPlayer.volume = projectAudio.originalVolume }

    val currentTrimStartMs by rememberUpdatedState(trimStartMs)
    val currentTrimEndMs by rememberUpdatedState(trimEndMs)
    fun syncSound(videoMs: Long, playing: Boolean, force: Boolean) {
        voicePlayer?.let { player ->
            if (force || abs(player.currentPosition - videoMs) > SOUND_DRIFT_MS) player.seekTo(videoMs)
            player.playWhenReady = playing
        }
        musicPlayer?.let { player ->
            val length = player.duration
            val sinceStart = (videoMs - currentTrimStartMs).coerceAtLeast(0L)
            val expected = if (length > 0) sinceStart % length else 0L
            if (force || abs(player.currentPosition - expected) > SOUND_DRIFT_MS) player.seekTo(expected)
            player.playWhenReady = playing
        }
    }
    LaunchedEffect(isPlaying, voicePlayer, musicPlayer) {
        syncSound(exoPlayer.currentPosition, isPlaying, force = true)
        while (isPlaying) {
            val position = exoPlayer.currentPosition
            // Playback stays inside the kept part and starts over at its end
            if (position >= currentTrimEndMs || position < currentTrimStartMs - TRIM_SLACK_MS) {
                exoPlayer.seekTo(currentTrimStartMs)
                syncSound(currentTrimStartMs, playing = true, force = true)
            } else {
                syncSound(position, playing = true, force = false)
            }
            delay(100)
        }
    }
    // A paused video left outside the kept part goes back to where that part starts
    LaunchedEffect(trimStartMs, trimEndMs) {
        if (!isPlaying && activeTool != EditorBottomTool.TRIM &&
            (currentPositionMs < trimStartMs || currentPositionMs > trimEndMs)
        ) {
            currentPositionMs = trimStartMs
            exoPlayer.seekTo(trimStartMs)
        }
    }

    val togglePlay = { if (isPlaying) exoPlayer.pause() else exoPlayer.play() }
    val seekToFraction: (Float) -> Unit = { progress ->
        playbackProgress = progress
        val targetMs = trimStartMs + (progress * keptMs).toLong()
        currentPositionMs = targetMs
        exoPlayer.seekTo(targetMs)
    }

    Scaffold(
        containerColor = GlobalBackground,
        topBar = {
            if (!isFullscreen) TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GlobalBackground,
                    titleContentColor = TextAndIconWhite,
                    navigationIconContentColor = TextAndIconWhite,
                    actionIconContentColor = TextAndIconWhite
                ),
                title = {
                    if (isEditingTitle) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceCardBackground)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            BasicTextField(
                                value = editedProjectName,
                                onValueChange = { editedProjectName = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextAndIconWhite
                                ),
                                cursorBrush = SolidColor(PrimaryButtonColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        viewModel.updateProjectName(editedProjectName)
                                        isEditingTitle = false
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(titleFocusRequester)
                            )
                            IconButton(
                                onClick = {
                                    viewModel.updateProjectName(editedProjectName)
                                    isEditingTitle = false
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = "Save name",
                                    tint = AccentOnDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    editedProjectName = project?.name.orEmpty()
                                    isEditingTitle = true
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = project?.name ?: "Advanced Video Editor",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextAndIconWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = AppIcons.Pencil,
                                contentDescription = "Rename video",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.ArrowLeft,
                            contentDescription = "Back",
                            tint = TextAndIconWhite
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::undo, enabled = uiState.canUndo, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = AppIcons.Undo2,
                            contentDescription = "Undo",
                            tint = if (uiState.canUndo) TextAndIconWhite else TextFaint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = viewModel::redo, enabled = uiState.canRedo, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = AppIcons.Redo2,
                            contentDescription = "Redo",
                            tint = if (uiState.canRedo) TextAndIconWhite else TextFaint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = {
                            if (project != null) {
                                exoPlayer.pause()
                                showExportSheet = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonFill, contentColor = OnButtonFill,
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.padding(end = 12.dp).height(34.dp)
                    ) {
                        Text(
                            text = "Export",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = OnButtonFill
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
                    .weight(if (isFullscreen || activeTool?.compact != false) 1f else 0.46f)
                    .fillMaxWidth()
                    .padding(horizontal = if (isFullscreen) 0.dp else 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // The canvas has the shape of the export; the video is fitted or cropped inside it
                val canvasRatio = project?.canvasRatio ?: CanvasRatio.ORIGINAL
                val canvasAspect = canvasRatio.aspect(videoAspect)
                val fillsCanvas = canvasRatio == CanvasRatio.ORIGINAL || project?.fillCanvas == true
                Card(
                    modifier = Modifier
                        .aspectRatio(canvasAspect, matchHeightConstraintsFirst = canvasAspect < 1f)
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
                            update = { view ->
                                view.resizeMode = if (fillsCanvas) {
                                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                } else {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Captions, drawn by the same renderer the export uses (draggable)
                        val shownProject by rememberUpdatedState(project)
                        val shownPositionMs by rememberUpdatedState(currentPositionMs)
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    var grabbed = false
                                    detectDragGestures(
                                        onDragStart = { touch ->
                                            val current = shownProject
                                            grabbed = current != null && captionRenderer
                                                .bounds(current, shownPositionMs, size.width.toFloat(), size.height.toFloat())
                                                ?.contains(touch.x, touch.y) == true
                                            if (grabbed && current != null) {
                                                draggedStyle = current.style
                                                isDraggingCaption = true
                                            }
                                        },
                                        onDragEnd = {
                                            draggedStyle?.let { moved ->
                                                viewModel.updateStyle {
                                                    it.copy(
                                                        verticalPositionBias = moved.verticalPositionBias,
                                                        horizontalOffsetFraction = moved.horizontalOffsetFraction
                                                    )
                                                }
                                            }
                                            draggedStyle = null
                                            isDraggingCaption = false
                                        },
                                        onDragCancel = {
                                            draggedStyle = null
                                            isDraggingCaption = false
                                        }
                                    ) { change, dragAmount ->
                                        val moving = draggedStyle
                                        if (grabbed && moving != null) {
                                            change.consume()
                                            draggedStyle = moving.copy(
                                                horizontalOffsetFraction = (moving.horizontalOffsetFraction + dragAmount.x / size.width)
                                                    .coerceIn(-0.4f, 0.4f),
                                                verticalPositionBias = (moving.verticalPositionBias + dragAmount.y / size.height)
                                                    .coerceIn(0.12f, 0.92f)
                                            )
                                        }
                                    }
                                }
                        ) {
                            val current = project ?: return@Canvas
                            val shown = draggedStyle?.let { current.copy(style = it) } ?: current
                            captionRenderer.draw(
                                canvas = drawContext.canvas.nativeCanvas,
                                width = size.width,
                                height = size.height,
                                project = shown,
                                positionMs = currentPositionMs,
                                dragging = isDraggingCaption
                            )
                        }

                        if (isFullscreen) {
                            IconButton(
                                onClick = { isFullscreen = false },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                            ) {
                                Icon(
                                    imageVector = AppIcons.Minimize,
                                    contentDescription = "Exit full screen",
                                    tint = TextAndIconWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            PlaybackBar(
                                isPlaying = isPlaying,
                                positionMs = (currentPositionMs - trimStartMs).coerceIn(0L, keptMs),
                                durationMs = keptMs,
                                progress = shownProgress,
                                onTogglePlay = togglePlay,
                                onSeek = seekToFraction,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }

            if (!isFullscreen) {
                PlaybackBar(
                    isPlaying = isPlaying,
                    positionMs = (currentPositionMs - trimStartMs).coerceIn(0L, keptMs),
                    durationMs = keptMs,
                    progress = shownProgress,
                    onTogglePlay = togglePlay,
                    onSeek = seekToFraction,
                    onFullscreen = { isFullscreen = true },
                    modifier = Modifier.padding(horizontal = 8.dp)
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




            // When no tool is open: Show playback status & horizontal scrollable tools list (Image 2)
            if (isFullscreen) {
                // Only the video is shown
            } else if (activeTool == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlobalBackground)
                ) {
                    // Playback time & current playing caption banner
                    val activeSeg = project?.segments?.firstOrNull { seg ->
                        currentPositionMs in seg.startMs..seg.endMs
                    } ?: project?.segments?.firstOrNull()

                    StudioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        onClick = { activeTool = EditorBottomTool.CAPTIONS },
                        corner = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = AppIcons.Captions,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = activeSeg?.text ?: "No captions yet. Tap to add one.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = TextAndIconWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = AppIcons.Pencil,
                                contentDescription = "Edit captions",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else if (activeTool == EditorBottomTool.CANVAS) {
                CanvasPanel(
                    ratio = project?.canvasRatio ?: CanvasRatio.ORIGINAL,
                    fill = project?.fillCanvas == true,
                    videoAspect = videoAspect,
                    onRatioChange = { ratio -> viewModel.updateProject { it.copy(canvasRatio = ratio) } },
                    onFillChange = { fill -> viewModel.updateProject { it.copy(fillCanvas = fill) } }
                )
            } else if (activeTool == EditorBottomTool.TRIM) {
                TrimPanel(
                    durationMs = videoDurationMs,
                    startMs = trimStartMs,
                    endMs = trimEndMs,
                    positionMs = currentPositionMs,
                    onChange = { start, end ->
                        // Show the frame at the edge being moved
                        val shown = if (start != trimStartMs) start else end
                        exoPlayer.pause()
                        currentPositionMs = shown
                        exoPlayer.seekTo(shown)
                        viewModel.updateProject {
                            it.copy(trimStartMs = start, trimEndMs = if (end >= videoDurationMs) 0L else end)
                        }
                    },
                    onReset = { viewModel.updateProject { it.copy(trimStartMs = 0L, trimEndMs = 0L) } }
                )
            } else if (activeTool == EditorBottomTool.OPACITY) {
                // ====================================================
                // OPACITY TOOL
                // Thin line slider; the tool row below closes it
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
                            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Opacity",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextAndIconWhite
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        // Very thin line slider in app's theme
                        StudioSlider(
                            value = primaryAlphaFloat,
                            onValueChange = { newAlpha ->
                                val alphaByte = (newAlpha * 255).roundToInt().coerceIn(20, 255)
                                val alphaMask = (alphaByte.toLong() and 0xFFL) shl 24
                                viewModel.updateStyle { style ->
                                    style.copy(
                                        primaryColorHex = alphaMask or (style.primaryColorHex and 0x00FFFFFFL),
                                        highlightColorHex = alphaMask or (style.highlightColorHex and 0x00FFFFFFL)
                                    )
                                }
                            },
                            valueRange = 0.05f..1.0f,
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
                            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Size",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextAndIconWhite
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        StudioSlider(
                            value = currentSp,
                            onValueChange = { newSp ->
                                viewModel.updateStyle { it.copy(fontSizeSp = newSp) }
                            },
                            valueRange = 10f..40f,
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
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        item {
                                            CaptionActionsRow(
                                                hasCaptions = segments.isNotEmpty(),
                                                onAdd = {
                                                    exoPlayer.pause()
                                                    val slot = CaptionEditing.freeSlot(segments, currentPositionMs, videoDurationMs)
                                                    if (slot != null) {
                                                        newCaptionRange = slot
                                                    } else {
                                                        Toast.makeText(
                                                            context,
                                                            "No free space here. Shorten or delete a caption first.",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                },
                                                onImport = { pickCaptionFile.launch(arrayOf("*/*")) },
                                                onExport = { format ->
                                                    Analytics.log("caption_file_saved", "format" to format.toString().lowercase())
                                                    coroutineScope.launch {
                                                        // Only the captions of the kept part, timed from where it starts
                                                        val kept = segments.filter { it.endMs > trimStartMs && it.startMs < trimEndMs }
                                                        val message = CaptionFileSaver
                                                            .save(
                                                                context = context,
                                                                projectName = project?.name.orEmpty(),
                                                                segments = kept,
                                                                format = format,
                                                                offsetMs = trimStartMs,
                                                                useTranslation = project?.captionLanguageMode == CaptionLanguageMode.TRANSLATION
                                                            )
                                                            .fold(
                                                                onSuccess = { "Captions saved to $it" },
                                                                onFailure = { "Could not save captions. Please try again." }
                                                            )
                                                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                                    }
                                                }
                                            )
                                        }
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
                                                            color = if (isPlayingSegment) AccentOnDark else TextAndIconWhite.copy(alpha = 0.6f)
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = segment.text,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                            color = TextAndIconWhite
                                                        )
                                                        segment.translation?.takeIf { it.isNotBlank() }?.let { english ->
                                                            Text(
                                                                text = english,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextMuted
                                                            )
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            exoPlayer.pause()
                                                            editingSegment = segment
                                                        },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = AppIcons.Pencil,
                                                            contentDescription = "Edit Text",
                                                            tint = TextMuted,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                            }

                            EditorBottomTool.TRANSLATE -> {
                                TranslatePanel(
                                    hasCaptions = !project?.segments.isNullOrEmpty(),
                                    hasTranslation = project?.hasTranslation == true,
                                    spokenInEnglish = project?.selectedLanguageCode?.lowercase() == "en",
                                    languagePackReady = languagePackReady,
                                    mode = project?.captionLanguageMode ?: CaptionLanguageMode.ORIGINAL,
                                    state = translateState,
                                    onModeChange = { mode -> viewModel.updateProject { it.copy(captionLanguageMode = mode) } },
                                    onTranslate = { startTranslation() },
                                    onCancel = { translateJob?.cancel() },
                                    onRemove = {
                                        viewModel.updateProject { current ->
                                            current.copy(
                                                segments = current.segments.map { it.copy(translation = null) },
                                                captionLanguageMode = CaptionLanguageMode.ORIGINAL
                                            )
                                        }
                                    }
                                )
                            }

                            EditorBottomTool.AUDIO -> {
                                AudioPanel(
                                    audio = projectAudio,
                                    busy = addingAudio,
                                    onOriginalVolume = { volume ->
                                        viewModel.updateProject { it.copy(audio = it.audio.copy(originalVolume = volume)) }
                                    },
                                    onPickVoiceOver = { pickVoiceOver.launch("audio/*") },
                                    onVoiceOverVolume = { volume ->
                                        viewModel.updateProject { it.copy(audio = it.audio.copy(voiceOver = it.audio.voiceOver?.copy(volume = volume))) }
                                    },
                                    onRemoveVoiceOver = { viewModel.updateProject { it.copy(audio = it.audio.copy(voiceOver = null)) } },
                                    onPickMusic = { pickMusic.launch("audio/*") },
                                    onMusicVolume = { volume ->
                                        viewModel.updateProject { it.copy(audio = it.audio.copy(music = it.audio.music?.copy(volume = volume))) }
                                    },
                                    onRemoveMusic = { viewModel.updateProject { it.copy(audio = it.audio.copy(music = null)) } },
                                    onRegenerateCaptions = {
                                        if (project?.segments.isNullOrEmpty()) {
                                            project?.let { onGenerateCaptions(it.id) }
                                        } else {
                                            confirmRegenerate = true
                                        }
                                    }
                                )
                            }

                            EditorBottomTool.FONT_FAMILY -> {
                                FontPickerGrid(
                                    selectedKey = project?.style?.fontName,
                                    onSelect = { key -> viewModel.updateStyle { it.copy(fontName = key) } }
                                )
                            }

                            EditorBottomTool.COLOR -> {
                                CaptionColorPicker(
                                    title = "Text color",
                                    currentArgb = currentPrimaryHex,
                                    onColorPicked = { rgb ->
                                        val argb = ((primaryAlphaInt.toLong() and 0xFFL) shl 24) or rgb
                                        viewModel.updateStyle { it.copy(primaryColorHex = argb) }
                                    }
                                )
                            }

                            EditorBottomTool.ACTIVE_COLOR -> {
                                CaptionColorPicker(
                                    title = "Highlight color",
                                    currentArgb = currentHlHex,
                                    onColorPicked = { rgb ->
                                        val argb = ((hlAlphaInt.toLong() and 0xFFL) shl 24) or rgb
                                        viewModel.updateStyle { it.copy(highlightColorHex = argb) }
                                    }
                                )
                            }

                                                        EditorBottomTool.BACKGROUND_STYLE -> {
                                val currentStyle = project?.style ?: CaptionStyle()
                                val rawBg = currentStyle.backgroundColorHex
                                val isTransparentBg = rawBg == 0L || (rawBg and 0xFF000000L) == 0L
                                val currentBgAlpha = if (isTransparentBg) 0f else ((rawBg ushr 24) and 0xFFL).toFloat() / 255f

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        TemplatesRow(
                                            templates = templates,
                                            onSaveCurrent = { namingTemplate = true },
                                            onApply = { template ->
                                                Analytics.log("template_applied")
                                                viewModel.updateProject {
                                                    it.copy(style = template.applyTo(it.style), animation = template.animation)
                                                }
                                            },
                                            onDelete = { template ->
                                                coroutineScope.launch { templates = templateStore.delete(template.id) }
                                            }
                                        )
                                    }

                                    item {
                                        Text(
                                            text = "Stylish",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }

                                    items(designerStyles.chunked(3)) { rowStyles ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowStyles.forEach { designer ->
                                                val applied = designer.applyTo(currentStyle)
                                                DesignerStyleTile(
                                                    style = applied,
                                                    title = designer.title,
                                                    selected = applied == currentStyle,
                                                    renderer = captionRenderer,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = {
                                                        Analytics.log("style_applied", "style" to designer.title)
                                                        viewModel.updateStyle { designer.applyTo(it) }
                                                    }
                                                )
                                            }
                                            repeat(3 - rowStyles.size) { Spacer(modifier = Modifier.weight(1f)) }
                                        }
                                    }


                                    // 1. Header & Quick Remove Shadow Button
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Background",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SurfaceRaised)
.border(1.dp, if (isTransparentBg) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        val newBg = if (isTransparentBg) 0x9917191DL else 0x00000000L
                                                        viewModel.updateStyle { it.copy(backgroundColorHex = newBg) }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = if (isTransparentBg) "Shadow removed" else "Remove shadow",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = TextAndIconWhite
                                                )
                                            }
                                        }
                                    }

                                    // 2. Alignment & Case Controls
                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = "Alignment",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = TextAndIconWhite.copy(alpha = 0.7f)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val isLeft = currentStyle.textAlign.equals("left", ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(SurfaceRaised)
.border(1.dp, if (isLeft) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "left") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(AppIcons.AlignLeft, contentDescription = "Left", tint = if (isLeft) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Left", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isLeft) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isCenter = !isLeft && !currentStyle.textAlign.equals("right", ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(SurfaceRaised)
.border(1.dp, if (isCenter) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "center") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(AppIcons.AlignCenter, contentDescription = "Center", tint = if (isCenter) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Center", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isCenter) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isRight = currentStyle.textAlign.equals("right", ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(SurfaceRaised)
.border(1.dp, if (isRight) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "right") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(AppIcons.AlignRight, contentDescription = "Right", tint = if (isRight) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Right", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isRight) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isUpper = currentStyle.isUppercase
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(SurfaceRaised)
.border(1.dp, if (isUpper) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(isUppercase = !it.isUppercase) }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "ALL CAPS",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = if (isUpper) Color.White else TextAndIconWhite
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // 3. Shadow / Background Opacity Slider Card
                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Background opacity",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextAndIconWhite.copy(alpha = 0.7f)
                                                    )
                                                    Text(
                                                        text = if (isTransparentBg) "Off" else "${(currentBgAlpha * 100).toInt()}%",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (isTransparentBg) TextMuted else TextAndIconWhite
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(2.dp))

                                                StudioSlider(
                                                    value = if (isTransparentBg) 0f else currentBgAlpha,
                                                    onValueChange = { newAlpha ->
                                                        val alphaInt = (newAlpha * 255).toInt().coerceIn(0, 255)
                                                        viewModel.updateStyle { style ->
                                                            val currentRgb = if (style.backgroundColorHex == 0L) 0x17191DL else (style.backgroundColorHex and 0x00FFFFFFL)
                                                            val newHex = (alphaInt.toLong() shl 24) or currentRgb
                                                            style.copy(backgroundColorHex = newHex)
                                                        }
                                                    },
                                                    valueRange = 0f..1f,
                                                    modifier = Modifier.height(24.dp)
                                                )
                                            }
                                        }
                                    }

                                    item {
                                        Text(
                                            text = "Boxes",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }

                                    val stylePresets = listOf(
                                        StylePresetItem("no_shadow", "Clean Float", "Completely remove dark background, floating text", 0x00000000L, 8f, false, currentStyle.textAlign),
                                        StylePresetItem("classic_pill", "Classic Dark Pill", "Soft translucent dark pill for clear contrast", 0x9917191DL, 8f, false, currentStyle.textAlign),
                                        StylePresetItem("deep_black", "Deep Black Box", "Solid black background for bright active videos", 0xE6000000L, 6f, false, currentStyle.textAlign),
                                        StylePresetItem("capsule_round", "Capsule Oval", "Smooth fully rounded pill shape", 0x9911141BL, 24f, false, currentStyle.textAlign),
                                        StylePresetItem("cinema_wide", "Cinema Bar", "Cinematic translucent horizontal letterbox", 0x66000000L, 0f, false, "center"),
                                        StylePresetItem("left_viral_hook", "Left Viral Hook", "Left-aligned, bold ALL CAPS speech hook", 0x99000000L, 6f, true, "left"),
                                        StylePresetItem("right_dialogue", "Right Dialogue", "Right-aligned artistic cinema subtitle", 0x88000000L, 8f, false, "right"),
                                        StylePresetItem("neon_cyan_aura", "Neon Cyan Box", "Cyber cyan tinted pill with glowing border", 0x4400E5FFL, 10f, true, currentStyle.textAlign, borderHex = 0xFF00E5FFL),
                                        StylePresetItem("crimson_alert", "Crimson Alert", "High-energy red background for viral news", 0xCCB00020L, 6f, true, currentStyle.textAlign, borderHex = 0xFFFF5252L),
                                        StylePresetItem("yellow_highlighter", "Yellow Marker", "Bright yellow highlighter marker box", 0xEEFFD700L, 6f, true, currentStyle.textAlign, textColorHex = 0xFF121212L),
                                        StylePresetItem("frosted_glass", "Frosted Glass", "Modern translucent glass pill with crisp outline", 0x38FFFFFFL, 14f, false, currentStyle.textAlign, borderHex = 0x88FFFFFFL),
                                        StylePresetItem("royal_violet", "Royal Violet", "Rich purple creator pill with neon trim", 0xCC4A148CL, 14f, false, currentStyle.textAlign, borderHex = 0xFFCE93D8L),
                                        StylePresetItem("ocean_cobalt", "Ocean Cobalt", "Deep royal blue studio subtitle box", 0xCC1543A8L, 12f, false, currentStyle.textAlign, borderHex = 0xFF64B5F6L),
                                        StylePresetItem("emerald_mint", "Emerald Mint", "Dark emerald pill with vibrant mint border", 0xCC004D40L, 12f, false, currentStyle.textAlign, borderHex = 0xFF00E676L),
                                        StylePresetItem("paper_white", "Paper White Tag", "Clean high-contrast white tag with dark text", 0xF2FFFFFFL, 10f, false, currentStyle.textAlign, textColorHex = 0xFF121212L),
                                        StylePresetItem("sunset_orange", "Sunset Orange", "Warm orange creator box", 0xCCE65100L, 12f, false, currentStyle.textAlign, borderHex = 0xFFFFAB40L),
                                        StylePresetItem("hot_pink_pop", "Hot Pink Pop", "Bold pink ALL CAPS box", 0xCCC2185BL, 14f, true, currentStyle.textAlign, borderHex = 0xFFFF80ABL),
                                        StylePresetItem("midnight_indigo", "Midnight Indigo", "Deep indigo night box", 0xCC1A237EL, 10f, false, currentStyle.textAlign, borderHex = 0xFF8C9EFFL),
                                        StylePresetItem("forest_lime", "Forest Lime", "Dark green box with lime trim", 0xCC1B5E20L, 10f, false, currentStyle.textAlign, borderHex = 0xFFB2FF59L),
                                        StylePresetItem("gold_premium", "Gold Premium", "Black box with gold text and border", 0xE6000000L, 8f, false, currentStyle.textAlign, borderHex = 0xFFFFD700L, textColorHex = 0xFFFFD700L),
                                        StylePresetItem("peach_tag", "Soft Peach Tag", "Light peach tag with dark text", 0xF2FFCCBCL, 12f, false, currentStyle.textAlign, textColorHex = 0xFF3E2723L),
                                        StylePresetItem("mint_tag", "Mint Fresh Tag", "Fresh mint tag with green text", 0xF2B2DFDBL, 12f, false, currentStyle.textAlign, textColorHex = 0xFF004D40L),
                                        StylePresetItem("sky_tag", "Sky Blue Tag", "Light blue tag with navy text", 0xF2BBDEFBL, 12f, false, currentStyle.textAlign, textColorHex = 0xFF0D47A1L),
                                        StylePresetItem("lavender_dream", "Lavender Dream", "Soft lavender rounded tag", 0xF2E1BEE7L, 16f, false, currentStyle.textAlign, textColorHex = 0xFF4A148CL),
                                        StylePresetItem("outline_frame", "Outline Frame", "No fill, thin white frame", 0x00000000L, 8f, false, currentStyle.textAlign, borderHex = 0xFFFFFFFFL),
                                        StylePresetItem("neon_pink_glow", "Neon Pink Glow", "Pink tinted box with glowing border", 0x44FF1493L, 12f, true, currentStyle.textAlign, borderHex = 0xFFFF1493L),
                                        StylePresetItem("neon_green_glow", "Neon Green Glow", "Green tinted box with glowing border", 0x4400FF66L, 12f, true, currentStyle.textAlign, borderHex = 0xFF00FF66L),
                                        StylePresetItem("pebble_black", "Black Pebble", "Soft rounded black box", 0xB3000000L, 18f, false, currentStyle.textAlign),
                                        StylePresetItem("right_cinema_bar", "Right Cinema Bar", "Right-aligned sharp cinema bar", 0x99000000L, 0f, false, "right"),
                                        StylePresetItem("breaking_news", "Breaking News", "Solid red ALL CAPS news tag", 0xFFD50000L, 2f, true, currentStyle.textAlign)
                                    )

                                    items(stylePresets.chunked(3)) { rowPresets ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowPresets.forEach { preset ->
                                                val isPlainBox = currentStyle.boxShape == CaptionShapes.ROUNDED &&
                                                    currentStyle.textEffect == CaptionShapes.EFFECT_NONE &&
                                                    currentStyle.boxShadowColorHex == 0L && currentStyle.tiltDegrees == 0f
                                                val isPresetSelected = isPlainBox && ((preset.bgHex == 0x00000000L && isTransparentBg && preset.borderHex == currentStyle.boxBorderColorHex) ||
                                                    (preset.bgHex == rawBg && preset.radiusDp == currentStyle.cornerRadiusDp && preset.align == currentStyle.textAlign && preset.borderHex == currentStyle.boxBorderColorHex))
                                                val applyPreset = { it: CaptionStyle ->
                                                    it.copy(
                                                        backgroundColorHex = preset.bgHex,
                                                        cornerRadiusDp = preset.radiusDp,
                                                        textAlign = preset.align,
                                                        isUppercase = preset.upper,
                                                        boxBorderColorHex = preset.borderHex,
                                                        boxShape = CaptionShapes.ROUNDED,
                                                        boxShadowColorHex = 0L,
                                                        textEffect = CaptionShapes.EFFECT_NONE,
                                                        tiltDegrees = 0f,
                                                        primaryColorHex = preset.textColorHex ?: if (it.primaryColorHex == 0xFF121212L) 0xFFFFFFFFL else it.primaryColorHex
                                                    )
                                                }
                                                DesignerStyleTile(
                                                    style = applyPreset(currentStyle),
                                                    title = preset.title,
                                                    selected = isPresetSelected,
                                                    renderer = captionRenderer,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = { viewModel.updateStyle(applyPreset) }
                                                )
                                            }
                                            repeat(3 - rowPresets.size) { Spacer(modifier = Modifier.weight(1f)) }
                                        }
                                    }
                                }
                            }

                            EditorBottomTool.ANIMATION -> {
                                AnimationPickerGrid(
                                    selected = project?.animation?.type,
                                    onSelect = { type -> viewModel.updateAnimation { it.copy(type = type) } }
                                )
                            }

                            else -> {}
                        }
                    }
                }
            }

            // Tool row: always visible. Tapping a tool opens its panel,
            // tapping the open tool again closes it.
            if (!isFullscreen) {
                LazyRow(
                    state = toolbarState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlobalBackground)
                        .padding(top = 2.dp, bottom = 4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(EditorBottomTool.entries) { tool ->
                        val isOpen = activeTool == tool
                        // The open tool is marked by a neutral raised tile, not by colour.
                        val tint = TextAndIconWhite
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, if (isOpen) PrimarySelectedOutline else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (!isOpen) Analytics.log("tool_opened", "tool" to tool.name.lowercase())
                                    activeTool = if (isOpen) null else tool
                                }
                                .widthIn(min = 64.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Box {
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (isOpen) {
                                    // Outline icons have one stroke weight, so the open tool is
                                    // drawn again a hair to each side to read as bold.
                                    listOf(-0.45f to 0f, 0.45f to 0f, 0f to -0.45f, 0f to 0.45f).forEach { (dx, dy) ->
                                        Icon(
                                            imageVector = tool.icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.offset(dx.dp, dy.dp).size(21.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isOpen) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = tint,
                                maxLines = 1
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
        val segments = project?.segments.orEmpty()
        val close = { editingSegment = null }
        CaptionEditDialog(
            title = "Edit caption",
            initialText = segment.text,
            initialRange = CaptionEditing.Range(segment.startMs, segment.endMs),
            limits = CaptionEditing.bounds(segments, segment.id, videoDurationMs),
            positionMs = currentPositionMs,
            onDismiss = close,
            onSave = { text, startMs, endMs ->
                viewModel.updateSegment(segment.id, text, startMs, endMs)
                close()
            },
            // Split and merge run after onSave has stored the edits
            onSplit = { viewModel.splitSegment(segment.id, currentPositionMs) },
            onMerge = if (segments.lastOrNull()?.id == segment.id) null else {
                { viewModel.mergeWithNext(segment.id) }
            },
            onDelete = {
                viewModel.deleteSegment(segment.id)
                close()
            },
            // Read from the project so each word change shows at once
            words = segments.firstOrNull { it.id == segment.id }?.let(CaptionEditing::wordsOf).orEmpty(),
            highlightColor = Color(0xFF000000L or ((project?.style?.highlightColorHex ?: 0xFF00E5FFL) and 0xFFFFFFL)),
            onWordEmphasis = { index, emphasized -> viewModel.setWordEmphasis(segment.id, index, emphasized) },
            onWordTime = { index, startMs, endMs -> viewModel.retimeWord(segment.id, index, startMs, endMs) }
        )
    }

    if (namingTemplate) {
        TemplateNameDialog(
            suggestion = "My style ${templates.size + 1}",
            onDismiss = { namingTemplate = false },
            onSave = { name ->
                namingTemplate = false
                val current = project
                if (current != null) coroutineScope.launch {
                    templates = templateStore.add(name, current.style, current.animation)
                    Analytics.log("template_saved")
                    Toast.makeText(context, "Saved to My templates", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (confirmRegenerate) {
        ConfirmDialog(
            title = "Regenerate captions?",
            message = "New captions replace the ${project?.segments?.size ?: 0} you have now, including your edits and the translation.",
            confirmLabel = "Regenerate",
            onDismiss = { confirmRegenerate = false },
            onConfirm = {
                confirmRegenerate = false
                exoPlayer.pause()
                project?.let { onGenerateCaptions(it.id) }
            }
        )
    }

    importedCaptions?.let { imported ->
        ConfirmDialog(
            title = "Replace captions?",
            message = "The file has ${imported.size} captions. They replace the ${project?.segments?.size ?: 0} you have now. You can undo this.",
            confirmLabel = "Replace",
            onDismiss = { importedCaptions = null },
            onConfirm = {
                importedCaptions = null
                viewModel.replaceSegments(imported)
            }
        )
    }

    newCaptionRange?.let { range ->
        val close = { newCaptionRange = null }
        val nextStart = project?.segments.orEmpty()
            .filter { it.startMs >= range.startMs }
            .minOfOrNull { it.startMs }
        val previousEnd = project?.segments.orEmpty()
            .filter { it.endMs <= range.startMs }
            .maxOfOrNull { it.endMs }
        CaptionEditDialog(
            title = "Add caption",
            initialText = "",
            initialRange = range,
            limits = CaptionEditing.Range(previousEnd ?: 0L, nextStart ?: videoDurationMs),
            positionMs = currentPositionMs,
            onDismiss = close,
            onSave = { text, startMs, endMs ->
                viewModel.addSegment(text, CaptionEditing.Range(startMs, endMs))
                close()
            }
        )
    }

    // One sheet for the whole export: settings, then progress, then the finished video
    if (showExportSheet && project != null) {
        val exported = exportedVideoUri
        ExportSheet(
            projectId = project.id,
            sourceWidth = project.canvasRatio.takeIf { it != CanvasRatio.ORIGINAL }?.width ?: videoPixelSize.width,
            sourceHeight = project.canvasRatio.takeIf { it != CanvasRatio.ORIGINAL }?.height ?: videoPixelSize.height,
            durationMs = keptMs,
            phase = when {
                isExporting -> ExportPhase.Exporting(exportProgress)
                exported != null -> ExportPhase.Done(exported)
                else -> ExportPhase.Settings
            },
            onDismiss = {
                showExportSheet = false
                exportedVideoUri = null
            },
            onExport = { config ->
                isExporting = true
                exportProgress = 0f
                exportErrorMessage = null
                val exportDetails = arrayOf<Pair<String, Any?>>(
                    "size" to config.resolution.name.lowercase(),
                    "fps" to config.frameRate,
                    "quality" to config.quality.name.lowercase(),
                    "codec" to config.codec.name.lowercase()
                )
                Analytics.log("export_started", *exportDetails)
                exportJob = coroutineScope.launch {
                    var exportOutcome = "export_cancelled"
                    try {
                        val result = TransformerVideoExporter(context).exportVideoWithSubtitles(
                            config = config,
                            project = project,
                            onProgress = { p -> exportProgress = p }
                        )
                        exportOutcome = if (result.isSuccess) "export_done" else "export_failed"
                        if (result.isSuccess) {
                            exportedVideoUri = result.getOrNull()
                        } else {
                            showExportSheet = false
                            exportErrorMessage = result.exceptionOrNull()?.message ?: "Export failed"
                        }
                    } finally {
                        // Also runs when the user cancels the export
                        isExporting = false
                        Analytics.log(exportOutcome, *exportDetails)
                    }
                }
            },
            onCancelExport = { exportJob?.cancel() },
            onPlay = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(exported), "video/*")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    )
                } catch (_: Exception) {
                    Toast.makeText(context, "No app found to play the video.", Toast.LENGTH_SHORT).show()
                }
            },
            onShare = { exported?.let { shareVideo(context, Uri.parse(it)) } },
            onMakeAnother = { exportedVideoUri = null }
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
                    shape = RoundedCornerShape(6.dp),
                    onClick = { exportErrorMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonFill, contentColor = OnButtonFill)
                ) {
                    Text("OK", color = OnButtonFill)
                }
            }
        )
    }
}

/**
 * Play button, elapsed time, seek slider and total time in one row.
 * Pass [onFullscreen] to add the full screen button at the end.
 */
@Composable
private fun PlaybackBar(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    progress: Float,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onFullscreen: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onTogglePlay) {
            Icon(
                imageVector = if (isPlaying) AppIcons.Pause else AppIcons.Play,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = TextAndIconWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = formatMs(positionMs),
            style = MaterialTheme.typography.bodyMedium,
            color = TextAndIconWhite
        )
        StudioSlider(
            value = progress,
            onValueChange = onSeek,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        )
        Text(
            text = formatMs(durationMs),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        if (onFullscreen != null) {
            IconButton(onClick = onFullscreen) {
                Icon(
                    imageVector = AppIcons.Maximize,
                    contentDescription = "Full screen",
                    tint = TextAndIconWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(12.dp))
        }
    }
}

private fun shareVideo(context: Context, video: Uri) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, video)
        clipData = ClipData.newRawUri(null, video)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(send, "Share video"))
    } catch (_: Exception) {
        Toast.makeText(context, "No app found to share this video.", Toast.LENGTH_LONG).show()
    }
}

private fun animatedPhraseGraphicsModifier(animType: AnimationType, progress: Float): Modifier {
    return Modifier.graphicsLayer {
        when (animType) {
            // POP & SCALE
            AnimationType.POP_IN -> {
                val s = if (progress < 0.25f) 0.75f + (progress / 0.25f) * 0.30f else 1.0f
                scaleX = s; scaleY = s
            }
            AnimationType.POP_HEAVY -> {
                val s = if (progress < 0.25f) 0.70f + (progress / 0.25f) * 0.42f else 1.0f
                scaleX = s; scaleY = s
            }
            AnimationType.ZOOM_IN -> {
                val s = 0.88f + 0.24f * progress
                scaleX = s; scaleY = s
            }
            AnimationType.ZOOM_OUT -> {
                val s = 1.20f - 0.22f * progress
                scaleX = s; scaleY = s
            }
            AnimationType.PULSE -> {
                val s = 1f + 0.10f * sin(progress * 4f * PI.toFloat())
                scaleX = s; scaleY = s
            }
            AnimationType.RUBBER_BAND -> {
                scaleX = 1f + 0.20f * sin(progress * 3f * PI.toFloat())
                scaleY = 1f - 0.14f * sin(progress * 3f * PI.toFloat())
            }
            AnimationType.JELLO_POP -> {
                rotationZ = sin(progress * 4f * PI.toFloat()) * 6f
                scaleX = 1f + 0.10f * cos(progress * 4f * PI.toFloat())
                scaleY = 1f - 0.06f * cos(progress * 4f * PI.toFloat())
            }
            AnimationType.TADA_POP -> {
                val s = 1f + 0.12f * abs(sin(progress * 2f * PI.toFloat()))
                scaleX = s; scaleY = s
                rotationZ = sin(progress * 6f * PI.toFloat()) * 6f
            }
            AnimationType.SQUASH_STRETCH -> {
                val wave = sin(progress * 3f * PI.toFloat())
                scaleX = 1f - 0.14f * wave
                scaleY = 1f + 0.18f * wave
            }
            AnimationType.POP_ROTATING -> {
                val t = (progress / 0.35f).coerceIn(0f, 1f)
                val s = 0.75f + 0.25f * t
                scaleX = s; scaleY = s
                rotationZ = (1f - t) * -12f
            }

            // BOUNCE & JUMP
            AnimationType.BOUNCE, AnimationType.TRAMPOLINE, AnimationType.VERTICAL_LEAP -> {
                translationY = -abs(sin(progress * 3f * PI.toFloat())) * 16f
            }
            AnimationType.BOUNCE_DOUBLE -> {
                translationY = -abs(sin(progress * 5f * PI.toFloat())) * 12f
            }
            AnimationType.DROP_BOUNCE -> {
                val fall = (progress * 2.5f).coerceAtMost(1f)
                translationY = (1f - fall) * -28f - abs(sin(fall * PI.toFloat())) * 6f
            }
            AnimationType.SPRING_BOUNCE -> {
                val decay = (1f - progress).coerceAtLeast(0.15f)
                translationY = -abs(sin(progress * 6f * PI.toFloat())) * 18f * decay
            }
            AnimationType.FLOAT_BOUNCE -> {
                translationY = sin(progress * 2f * PI.toFloat()) * 8f
            }
            AnimationType.PENDULUM_SWING -> {
                rotationZ = sin(progress * 2f * PI.toFloat()) * 10f
            }
            AnimationType.HEAD_BOB -> {
                translationY = sin(progress * 4f * PI.toFloat()) * 7f
                rotationZ = sin(progress * 2f * PI.toFloat()) * 3f
            }
            AnimationType.GROUND_SLAM -> {
                val impact = (progress * 3f).coerceAtMost(1f)
                if (impact < 0.4f) {
                    val s = 1.35f - (impact / 0.4f) * 0.35f
                    scaleX = s; scaleY = s
                } else if (impact < 0.7f) {
                    translationX = sin(progress * 40f * PI.toFloat()) * 5f
                }
            }

            // SLIDE & MOTION
            AnimationType.SLIDE_UP -> {
                val t = (progress / 0.28f).coerceIn(0f, 1f)
                translationY = (1f - t) * 28f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_DOWN -> {
                val t = (progress / 0.28f).coerceIn(0f, 1f)
                translationY = -(1f - t) * 28f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_LEFT -> {
                val t = (progress / 0.28f).coerceIn(0f, 1f)
                translationX = (1f - t) * 40f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.SLIDE_RIGHT -> {
                val t = (progress / 0.28f).coerceIn(0f, 1f)
                translationX = -(1f - t) * 40f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.WIPE_RIGHT -> {
                val t = (progress / 0.35f).coerceIn(0f, 1f)
                scaleX = 0.2f + 0.8f * t
                alpha = 0.3f + 0.7f * t
            }
            AnimationType.DIAGONAL_SLIDE -> {
                val t = (progress / 0.30f).coerceIn(0f, 1f)
                translationX = -(1f - t) * 32f
                translationY = (1f - t) * 20f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.SWAP_TRACK -> {
                translationX = sin(progress * 2f * PI.toFloat()) * 18f
            }
            AnimationType.SPLIT_OPEN -> {
                val t = (progress / 0.35f).coerceIn(0f, 1f)
                scaleX = 0.65f + 0.35f * t
                alpha = 0.3f + 0.7f * t
            }
            AnimationType.ROLL_IN -> {
                val t = (progress / 0.35f).coerceIn(0f, 1f)
                rotationZ = (1f - t) * -90f
                translationX = (1f - t) * -36f
                alpha = 0.25f + 0.75f * t
            }
            AnimationType.DRIFT_CINEMATIC -> {
                translationX = (progress - 0.5f) * 20f
            }

            // GLOW & FADE
            AnimationType.FADE_IN, AnimationType.SMOKE_DISSOLVE -> {
                alpha = 0.25f + 0.75f * (progress / 0.30f).coerceIn(0f, 1f)
            }
            AnimationType.FADE_SCALE -> {
                val t = (progress / 0.35f).coerceIn(0f, 1f)
                alpha = 0.25f + 0.75f * t
                val s = 0.85f + 0.15f * t
                scaleX = s; scaleY = s
            }
            AnimationType.FLASH_STROBE -> {
                alpha = if ((progress * 10f).toInt() % 2 == 0) 1f else 0.35f
            }
            AnimationType.BREATHE -> {
                alpha = 0.55f + 0.45f * abs(sin(progress * 2f * PI.toFloat()))
                val s = 0.96f + 0.06f * abs(sin(progress * 2f * PI.toFloat()))
                scaleX = s; scaleY = s
            }

            // GLITCH, TECH & 3D
            AnimationType.RGB_GLITCH, AnimationType.SHAKE_EARTHQUAKE -> {
                if ((progress * 14f).toInt() % 3 == 0) {
                    translationX = sin(progress * 35f * PI.toFloat()) * 7f
                    translationY = cos(progress * 25f * PI.toFloat()) * 3f
                }
            }
            AnimationType.FLIP_3D_X -> {
                cameraDistance = 12f * density
                rotationX = sin(progress * 2f * PI.toFloat()) * 50f
            }
            AnimationType.FLIP_3D_Y -> {
                cameraDistance = 12f * density
                rotationY = sin(progress * 2f * PI.toFloat()) * 50f
            }
            AnimationType.SWING_3D -> {
                cameraDistance = 12f * density
                rotationY = sin(progress * 2f * PI.toFloat()) * 40f
                rotationZ = cos(progress * 2f * PI.toFloat()) * 4f
            }
            else -> {}
        }
    }
}

private fun animatedPhraseColor(animType: AnimationType, progress: Float, baseColor: Color): Color {
    return when (animType) {
        AnimationType.NEON_PULSE -> if ((progress * 4f).toInt() % 2 == 0) PrimaryButtonColor else Color(0xFFFF007F)
        AnimationType.COLOR_CYCLE -> Color(android.graphics.Color.HSVToColor(floatArrayOf((progress * 360f) % 360f, 0.85f, 1f)))
        AnimationType.SHIMMER_SWEEP -> if ((progress * 5f).toInt() % 2 == 0) Color(0xFFFFD700) else baseColor
        AnimationType.FIRE_GLOW -> if ((progress * 6f).toInt() % 2 == 0) Color(0xFFFF6D00) else Color(0xFFFFAB00)
        AnimationType.CYAN_ELECTRIC -> if ((progress * 6f).toInt() % 2 == 0) Color(0xFF00E5FF) else Color.White
        AnimationType.CYBER_CURSOR -> Color(0xFF00FF66)
        AnimationType.TADA_POP -> Color(0xFFFFD700)
        AnimationType.RGB_GLITCH -> if ((progress * 14f).toInt() % 3 == 0) Color(0xFFFF0055) else baseColor
        else -> baseColor
    }
}

private fun animatedPhraseLetterSpacing(animType: AnimationType, progress: Float): TextUnit {
    return when (animType) {
        AnimationType.LETTER_EXPAND -> (0.5f + 3.5f * abs(sin(progress * PI.toFloat()))).sp
        AnimationType.SPLIT_OPEN -> (0.5f + 2.5f * (progress / 0.35f).coerceIn(0f, 1f)).sp
        else -> TextUnit.Unspecified
    }
}

private fun animatedPhraseText(animType: AnimationType, progress: Float, baseText: String): String {
    if (baseText.isEmpty()) return baseText
    return when (animType) {
        AnimationType.TYPEWRITER -> {
            val len = (progress * (baseText.length + 2)).toInt().coerceIn(1, baseText.length)
            val cursor = if ((progress * 8f).toInt() % 2 == 0) "_" else ""
            baseText.take(len) + cursor
        }
        AnimationType.CYBER_CURSOR -> {
            val len = (progress * (baseText.length + 2)).toInt().coerceIn(1, baseText.length)
            val cursor = if ((progress * 8f).toInt() % 2 == 0) "█" else ""
            baseText.take(len) + cursor
        }
        AnimationType.MATRIX_REVEAL -> {
            val revealed = (progress * (baseText.length + 2)).toInt().coerceIn(1, baseText.length)
            if (revealed >= baseText.length) baseText
            else baseText.take(revealed) + "#".repeat((baseText.length - revealed).coerceAtMost(3))
        }
        else -> baseText
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

/** A player for one added sound file, or null when there is none. Released when the file changes. */
@Composable
private fun rememberSoundPlayer(uri: String?, volume: Float, loop: Boolean): ExoPlayer? {
    val context = LocalContext.current
    val player = remember(uri) {
        uri?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(it)))
                repeatMode = if (loop) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
                playWhenReady = false
                prepare()
            }
        }
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }
    LaunchedEffect(player, volume) { player?.volume = volume }
    return player
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardBackground,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, color = TextAndIconWhite) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = TextMuted) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ButtonFill, contentColor = OnButtonFill),
                shape = RoundedCornerShape(6.dp)
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(shape = RoundedCornerShape(6.dp), onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

@Composable
private fun TemplateNameDialog(suggestion: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(suggestion) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardBackground,
        title = { Text("Save this look", style = MaterialTheme.typography.titleMedium, color = TextAndIconWhite) },
        text = {
            Column {
                Text(
                    "Font, size, colors, box and animation are saved. Use it on any video from the Style tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(StyleTemplateStore.MAX_NAME_LENGTH) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentOnDark,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextAndIconWhite,
                        unfocusedTextColor = TextAndIconWhite,
                        focusedContainerColor = GlobalBackground,
                        unfocusedContainerColor = GlobalBackground,
                        cursorColor = AccentOnDark
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonFill, contentColor = OnButtonFill),
                shape = RoundedCornerShape(6.dp)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(shape = RoundedCornerShape(6.dp), onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

/** Reads at most [limit] bytes; java.io.InputStream.readNBytes needs a newer Android. */
private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    while (out.size() < limit) {
        val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
        if (read < 0) break
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}

private const val MAX_CAPTION_FILE_BYTES = 2 * 1024 * 1024
/** How far an added sound may run from the video before it is moved back in step. */
private const val SOUND_DRIFT_MS = 350L
private const val TRIM_SLACK_MS = 150L
