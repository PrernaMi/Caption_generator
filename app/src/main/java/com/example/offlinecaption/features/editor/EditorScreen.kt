package com.example.offlinecaption.features.editor

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.automirrored.outlined.FormatAlignLeft
import androidx.compose.material.icons.outlined.FormatAlignCenter
import androidx.compose.material.icons.automirrored.outlined.FormatAlignRight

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
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.offlinecaption.core.theme.GlobalBackground
import com.example.offlinecaption.core.theme.PrimaryButtonColor
import com.example.offlinecaption.core.theme.StudioSlider
import com.example.offlinecaption.core.theme.SurfaceCardBackground
import com.example.offlinecaption.core.theme.TextAndIconWhite
import com.example.offlinecaption.domain.models.AnimationType
import com.example.offlinecaption.domain.models.CaptionStyle
import com.example.offlinecaption.domain.models.CaptionAnimation
import com.example.offlinecaption.domain.models.CaptionSegment
import com.example.offlinecaption.domain.models.ExportConfiguration
import com.example.offlinecaption.domain.models.ExportResolution
import com.example.offlinecaption.domain.models.RecognizedWord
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
    BACKGROUND_STYLE("Style & Shadow", Icons.Outlined.Layers),
    OPACITY("Opacity", Icons.Outlined.Opacity),
    ANIMATION("Animation", Icons.Outlined.Animation)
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
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val isKaraoke = animType.name.startsWith("KARAOKE")
        if (isKaraoke) {
            // Three words karaoke demonstration
            val words = listOf("सुपरहिट", "वायरल", "कैप्शन")
            val activeIndex = (progress * 3f).toInt().coerceIn(0, 2)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                words.forEachIndexed { idx, w ->
                    val isActive = idx == activeIndex
                    when (animType) {
                        AnimationType.KARAOKE_POP -> {
                            val wordScale = if (isActive) 1.25f else 0.95f
                            Text(
                                text = w,
                                color = if (isActive) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.6f),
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
                                color = if (isActive) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.6f),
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
                                color = if (isActive) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.75f),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                modifier = Modifier.graphicsLayer { translationY = waveY }
                            )
                        }
                        else -> {
                            // Standard KARAOKE_HIGHLIGHT
                            Text(
                                text = w,
                                color = if (isActive) PrimaryButtonColor else TextAndIconWhite.copy(alpha = 0.6f),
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
                        color = PrimaryButtonColor,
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
                        color = PrimaryButtonColor,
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

enum class FontCategory(val label: String) {
    ALL("All (50)"),
    HINDI("Hindi"),
    REELS("Reels & Viral"),
    AESTHETIC("Poetry & Aesthetic"),
    SERIF("Classic Serif"),
    TECH("Tech & Minimal")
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
    FontItem("bold-impact", "Bold Impact • Viral Reels", "TRENDING REELS • सुपरहिट वायरल कैप्शन", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.Black, category = FontCategory.REELS),
    FontItem("hindi-headline", "Hindi Headline • Breaking News", "सुपर ब्रेकिंग न्यूज़ • देश का सबसे बड़ा मुद्दा", FontFamily.SansSerif, FontWeight.Black, category = FontCategory.HINDI),
    FontItem("hindi-bold", "Hindi Bold • Main Headline", "नमस्ते दुनिया • आज का सबसे बड़ा ट्रेंडिंग विषय", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-suvichar", "Hindi Quotes • Wisdom & Quotes", "सच्ची बातें • सुंदर विचार और अनमोल जीवन ज्ञान", FontFamily.Serif, FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-shayari", "Hindi Shayari • Poetry & Emotion", "तेरी यादें • हर लम्हा जो दिल के बेहद करीब है", FontFamily(Typeface.create("cursive", Typeface.NORMAL)), FontWeight.Normal, category = FontCategory.AESTHETIC),
    FontItem("hindi-dialogue", "Hindi Dialogue • Cinema Dialogue", "सिनेमा संवाद • जब बात आत्मसम्मान की हो", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-bhakti", "Hindi Bhakti • Devotional", "हर हर महादेव • ॐ नमः शिवाय जय श्री राम", FontFamily.Serif, FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-story", "Hindi Story • Audio Story", "एक शाम की दास्तान • अनकही प्रेम कहानी", FontFamily.SansSerif, FontWeight.Medium, category = FontCategory.HINDI),
    FontItem("hindi-kavita", "Hindi Poetry • Classic Poem", "काव्य रस • वीरों का कैसा हो वसंत", FontFamily.Serif, FontWeight.Medium, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-gyan", "Hindi Motivation • Inspiration", "संघर्ष ही सफलता है • कभी हिम्मत मत हारो", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.ExtraBold, category = FontCategory.HINDI),

    // 11-20: HINDI SUBTITLES, DRAMA & VACHAN
    FontItem("hindi-subtitle", "Hindi Subtitle • Clean Subtitle", "सिनेमा डायलॉग • जब दिल से निकलती है सच्ची बात", FontFamily.SansSerif, FontWeight.SemiBold, category = FontCategory.HINDI),
    FontItem("hindi-natak", "Hindi Drama • Dramatic Voice", "रहस्य और रोमांच • सच के पीछे का असली सच", FontFamily(Typeface.create("casual", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-sahitya", "Hindi Sahitya • Classic Literature", "मधुशाला • प्रेम और विरह के अमर गीत", FontFamily.Serif, FontWeight.Normal, category = FontCategory.HINDI),
    FontItem("hindi-patrika", "Hindi Press • News & Editorial", "दैनिक समाचार • देश-विदेश की ताज़ा हलचल", FontFamily.Serif, FontWeight.ExtraBold, category = FontCategory.HINDI),
    FontItem("hindi-yuva", "Hindi Youth • Youth Energy", "नया भारत • सपनों की नई उड़ान और हौसला", FontFamily(Typeface.create("sans-serif-condensed-medium", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.HINDI),
    FontItem("hindi-sufi", "Hindi Sufi • Soulful & Sufi", "रूहानियत • मौला मेरे मौला करम हो करम", FontFamily.Serif, FontWeight.Normal, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-desi", "Desi Swag • देसी अंदाज़", "देसी ठाठ • अपनी बोली अपना गौरव", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.Black, category = FontCategory.HINDI),
    FontItem("hindi-geet", "Hindi Geet • Melodic Music", "सुरमयी शाम • सुरों की जादुई दुनिया", FontFamily.Serif, FontWeight.Light, FontStyle.Italic, category = FontCategory.AESTHETIC),
    FontItem("hindi-vichar", "Hindi Vachan • Golden Words", "कर्म ही पूजा है • सत्य की हमेशा जीत होती है", FontFamily.SansSerif, FontWeight.Medium, category = FontCategory.HINDI),
    FontItem("hindi-radio", "Hindi Radio • Radio Host", "आकाशवाणी • आज के इस खास कार्यक्रम में स्वागत है", FontFamily.SansSerif, FontWeight.Normal, category = FontCategory.HINDI),

    // 21-30: REELS, VIRAL & IMPACT
    FontItem("reels-black", "Ultra Black • Viral Reels", "MILLION VIEWS • HIGHEST ENERGY HOOK", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W900, category = FontCategory.REELS),
    FontItem("reels-condensed", "Tall Condensed • Fast Velocity", "FAST CUT REEL • READ THIS RIGHT NOW", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.W800, category = FontCategory.REELS),
    FontItem("reels-italic-hook", "Dynamic Italic • Speed Motion", "WATCH TILL END • धमाकेदार ट्विस्ट", FontFamily(Typeface.create("sans-serif-black", Typeface.BOLD_ITALIC)), FontWeight.W900, FontStyle.Italic, category = FontCategory.REELS),
    FontItem("sans-serif", "Modern Clean • Minimalist", "Modern Clean • साफ़, सुंदर और स्पष्ट सबटाइटल", FontFamily.SansSerif, FontWeight.SemiBold, category = FontCategory.REELS),
    FontItem("condensed-bold", "Condensed Impact • Bold Subtitle", "FAST REELS • तेज़ और प्रभावशाली शॉर्ट्स वीडियो", FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL)), FontWeight.Bold, category = FontCategory.REELS),
    FontItem("sans-heavy", "Heavy Punch • Direct Impact", "DON'T MISS THIS • सीधा दिमाग पर असर", FontFamily.SansSerif, FontWeight.W800, category = FontCategory.REELS),
    FontItem("gym-beast", "Beast Mode • Gym & Workout", "NO EXCUSES • 5 AM GRIND HARD WORK", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W900, category = FontCategory.REELS),
    FontItem("gaming-streamer", "Gaming Stream • High Energy", "INSANE CLUTCH • Headshot gameplay clip", FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD)), FontWeight.W800, FontStyle.Italic, category = FontCategory.REELS),
    FontItem("news-ticker", "Breaking Ticker • Live News", "LIVE UPDATE • सबसे पहले सिर्फ यहाँ", FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL)), FontWeight.W800, category = FontCategory.REELS),
    FontItem("finance-wealth", "Money & Wealth • Finance & Growth", "10X RETURN • Wealth creation formula", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.W700, category = FontCategory.REELS),

    // 31-40: CLASSIC EDITORIAL & SERIF
    FontItem("serif", "Classic Editorial • Timeless Serif", "Vintage Editorial • क्लासिक, गरिमामयी और प्रभावशाली", FontFamily.Serif, FontWeight.Normal, category = FontCategory.SERIF),
    FontItem("hindi-serif", "Hindi Classic Serif • Elegant Serif", "सच्ची बातें • सुंदर विचार और अनमोल वचन", FontFamily.Serif, FontWeight.Bold, category = FontCategory.SERIF),
    FontItem("serif-bold", "Serif Bold • Royal Heritage", "Royal Heritage • क्लासिक और शाही अंदाज़", FontFamily.Serif, FontWeight.W700, category = FontCategory.SERIF),
    FontItem("serif-black", "Serif Heavy • Deep & Powerful", "The Masterpiece • भारी क्लासिक आवाज़", FontFamily.Serif, FontWeight.W900, category = FontCategory.SERIF),
    FontItem("serif-italic", "Editorial Italic • Poetic Grace", "Poetic Memoirs • सुंदर और कोमल एहसास", FontFamily.Serif, FontWeight.W400, FontStyle.Italic, category = FontCategory.SERIF),
    FontItem("serif-bold-italic", "Dramatic Serif • Mystery Story", "The Untold Story • रहस्यमयी और गहरा प्रभाव", FontFamily.Serif, FontWeight.W700, FontStyle.Italic, category = FontCategory.SERIF),
    FontItem("serif-literary", "Literary Novel • Classic Novel", "Chapter One • पन्नों में बसी मीठी यादें", FontFamily.Serif, FontWeight.W500, category = FontCategory.SERIF),
    FontItem("serif-vintage", "Vintage Chronicle • Vintage Diary", "Old London Times • 1920s classic elegance", FontFamily(Typeface.create("serif", Typeface.NORMAL)), FontWeight.W600, category = FontCategory.SERIF),
    FontItem("luxury-gold", "Luxury Lifestyle • Exclusive Luxury", "Exclusive Elegance • सिर्फ चुनिंदा लोगों के लिए", FontFamily.Serif, FontWeight.W300, category = FontCategory.SERIF),
    FontItem("serif-academic", "Academic Journal • Scholarly Research", "Scholarly Research • गंभीर विचार और तथ्य", FontFamily.Serif, FontWeight.Normal, category = FontCategory.SERIF),

    // 41-50: AESTHETIC, MINIMAL & TECH
    FontItem("cursive", "Aesthetic Script • Romantic Poetry", "Poetry & Love • खूबसूरत शायरी, कविता और एहसास", FontFamily.Cursive, FontWeight.Normal, category = FontCategory.AESTHETIC),
    FontItem("cursive-bold", "Bold Script • Signature Handwritten", "Handwritten Magic • दिल से दिल तक की बात", FontFamily(Typeface.create("cursive", Typeface.BOLD)), FontWeight.W700, category = FontCategory.AESTHETIC),
    FontItem("casual-vlog", "Casual Daily • Daily Vlog", "Day In My Life • आज क्या नया और मजेदार हुआ", FontFamily(Typeface.create("casual", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.AESTHETIC),
    FontItem("casual-bold", "Casual Bold • Friendly Vlog", "Listen Up Guys • मज़ाकिया और मस्ती भरा व्लॉग", FontFamily(Typeface.create("casual", Typeface.BOLD)), FontWeight.W700, category = FontCategory.AESTHETIC),
    FontItem("minimal-light", "Minimal Light • Subtle & Soft", "Aesthetic Minimal • शांत, सौम्य और आकर्षक आवाज़", FontFamily(Typeface.create("sans-serif-light", Typeface.NORMAL)), FontWeight.Light, category = FontCategory.TECH),
    FontItem("sans-thin", "Ultra Thin • Elegant Flow", "Elegance in Motion • Smooth visual flow", FontFamily(Typeface.create("sans-serif-thin", Typeface.NORMAL)), FontWeight.W100, category = FontCategory.TECH),
    FontItem("sans-medium", "Studio Medium • Podcast Narration", "Deep Conversation • Honest storytelling vibes", FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.TECH),
    FontItem("monospace", "Tech Monospace • Digital Coding", "CODE 0101 • टेक, कोडिंग और डिजिटल रील्स", FontFamily.Monospace, FontWeight.Bold, category = FontCategory.TECH),
    FontItem("monospace-light", "Hacker Light • Terminal Subtitle", "system.log: listening to incoming audio packet", FontFamily.Monospace, FontWeight.W300, category = FontCategory.TECH),
    FontItem("serif-monospace", "Retro Terminal • Vintage Typewriter", "IBM 1984 System • क्लासिक टाइपराइटर साउंड", FontFamily(Typeface.create("serif-monospace", Typeface.NORMAL)), FontWeight.W500, category = FontCategory.TECH)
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

    // Inline video/project title rename state
    var isEditingTitle by remember { mutableStateOf(false) }
    var editedProjectName by remember { mutableStateOf("") }
    val titleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingTitle) {
        if (isEditingTitle) {
            titleFocusRequester.requestFocus()
        }
    }

    // Intercept system Back when a sub-tool panel or title edit is open
    BackHandler(enabled = activeTool != null || isEditingTitle) {
        if (isEditingTitle) {
            isEditingTitle = false
        } else {
            activeTool = null
        }
    }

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
            delay(25)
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
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Save name",
                                    tint = PrimaryButtonColor,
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
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Rename video",
                                tint = TextAndIconWhite.copy(alpha = 0.6f),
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
                        } ?: project?.segments?.lastOrNull { it.startMs <= currentPositionMs }
                            ?: project?.segments?.firstOrNull()

                        val style = project?.style
                        val anim = project?.animation
                        val currentFontItem = fontsList.firstOrNull { it.key.equals(style?.fontName, ignoreCase = true) } ?: fontsList.first()
                        val fontFam = currentFontItem.family
                        val fontStyleWeight = currentFontItem.weight
                        val fontStyleAngle = currentFontItem.style
                        val fontColor = Color(style?.primaryColorHex ?: 0xFFFFFFFF)
                        val highlightColor = Color(style?.highlightColorHex ?: 0xFF00E5FF)
                        val rawBgColor = style?.backgroundColorHex ?: 0x9917191DL
                        val isBgTransparent = rawBgColor == 0L || (rawBgColor and 0xFF000000L) == 0L
                        val bgPillColor = if (isBgTransparent) Color.Transparent else Color(rawBgColor)
                        val cornerRadius = (style?.cornerRadiusDp ?: 8f).dp
                        val boxBorderHex = style?.boxBorderColorHex ?: 0L
                        val hasBoxBorder = boxBorderHex != 0L && ((boxBorderHex ushr 24) and 0xFFL) > 0L
                        val isUppercase = style?.isUppercase ?: false
                        val textAlignMode = style?.textAlign ?: "center"

                        val captionTextAlign = when (textAlignMode.lowercase()) {
                            "left" -> TextAlign.Left
                            "right" -> TextAlign.Right
                            else -> TextAlign.Center
                        }

                        val captionBoxAlignment = when (textAlignMode.lowercase()) {
                            "left" -> Alignment.BottomStart
                            "right" -> Alignment.BottomEnd
                            else -> Alignment.BottomCenter
                        }

                        val fontSize = (style?.fontSizeSp ?: 20f).sp

                        if (activeSegment != null) {
                            val isKaraokeAnim = anim?.type?.name?.startsWith("KARAOKE") == true
                            val segDuration = (activeSegment.endMs - activeSegment.startMs).coerceAtLeast(1)
                            val segProgress = ((currentPositionMs - activeSegment.startMs).toFloat() / segDuration).coerceIn(0f, 1f)
                            val animType = anim?.type ?: AnimationType.NONE
                            val effectiveWords = remember(activeSegment.id, activeSegment.text, activeSegment.words) {
                                if (activeSegment.words.isNotEmpty()) {
                                    activeSegment.words
                                } else {
                                    val split = activeSegment.text.split("\\s+".toRegex()).filter { it.isNotBlank() }
                                    if (split.isEmpty()) emptyList()
                                    else {
                                        val perWord = segDuration / split.size
                                        split.mapIndexed { idx, w ->
                                            val s = activeSegment.startMs + idx * perWord
                                            val e = if (idx == split.lastIndex) activeSegment.endMs else (s + perWord)
                                            RecognizedWord(id = "${activeSegment.id}_$idx", text = w, startMs = s, endMs = e)
                                        }
                                    }
                                }
                            }
                            val outerAnimModifier = if (!isKaraokeAnim || effectiveWords.isEmpty()) {
                                animatedPhraseGraphicsModifier(animType, segProgress)
                            } else {
                                Modifier
                            }

                            Box(
                                modifier = Modifier
                                    .align(captionBoxAlignment)
                                    .offset { IntOffset(captionOffsetX.roundToInt(), captionOffsetY.roundToInt()) }
                                    .padding(bottom = 36.dp, start = 16.dp, end = 16.dp)
                                    .then(outerAnimModifier)
                                    .clip(RoundedCornerShape(cornerRadius))
                                    .background(bgPillColor)
                                    .border(
                                        width = when {
                                            isDraggingCaption -> 1.5.dp
                                            hasBoxBorder -> 1.5.dp
                                            else -> 0.dp
                                        },
                                        color = when {
                                            isDraggingCaption -> PrimaryButtonColor
                                            hasBoxBorder -> Color(boxBorderHex)
                                            else -> Color.Transparent
                                        },
                                        shape = RoundedCornerShape(cornerRadius)
                                    )
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { isDraggingCaption = true },
                                            onDragEnd = {
                                                isDraggingCaption = false
                                                // Map vertical drag offset to verticalPositionBias (0.12f top to 0.92f bottom)
                                                val bias = (0.85f + (captionOffsetY / containerHeightPx)).coerceIn(0.12f, 0.92f)
                                                viewModel.updateStyle { it.copy(verticalPositionBias = bias) }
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
                                if (isKaraokeAnim && effectiveWords.isNotEmpty()) {
                                    // Karaoke Word-by-Word Highlight using unified AnnotatedString
                                    val annotatedString = buildAnnotatedString {
                                        effectiveWords.forEachIndexed { index, word ->
                                            val isWordActive = currentPositionMs in word.startMs..word.endMs
                                            val animType = anim?.type
                                            val wordColor = when {
                                                !isWordActive -> fontColor
                                                animType == AnimationType.KARAOKE_COLOR_SHIFT ->
                                                    Color(android.graphics.Color.HSVToColor(floatArrayOf(((currentPositionMs / 5L) % 360f), 1f, 1f)))
                                                animType == AnimationType.KARAOKE_FLASH -> Color.White
                                                animType == AnimationType.KARAOKE_GLOW -> Color(0xFFFFE600)
                                                else -> highlightColor
                                            }

                                            val wordScale = when {
                                                !isWordActive -> 1.0f
                                                animType == AnimationType.KARAOKE_POP -> 1.18f
                                                animType == AnimationType.KARAOKE_ZOOM_IN -> 1.24f
                                                animType == AnimationType.KARAOKE_GLOW -> 1.10f
                                                else -> 1.05f
                                            }

                                            val wordBg = if (isWordActive && animType == AnimationType.KARAOKE_BOX) {
                                                highlightColor.copy(alpha = 0.35f)
                                            } else {
                                                Color.Unspecified
                                            }

                                            val wordDeco = if (isWordActive && animType == AnimationType.KARAOKE_UNDERLINE) {
                                                TextDecoration.Underline
                                            } else {
                                                TextDecoration.None
                                            }

                                            val wordShift = when {
                                                isWordActive && animType == AnimationType.KARAOKE_BOUNCE -> BaselineShift(0.22f)
                                                animType == AnimationType.KARAOKE_WAVE -> {
                                                    val phase = ((currentPositionMs / 180f) + index * 0.9f)
                                                    BaselineShift(sin(phase) * 0.16f)
                                                }
                                                else -> BaselineShift.None
                                            }

                                            val wordShadow = when {
                                                isWordActive && animType == AnimationType.KARAOKE_GLOW ->
                                                    Shadow(color = Color(0xFFFFE600), offset = Offset.Zero, blurRadius = 18f)
                                                isWordActive && animType == AnimationType.KARAOKE_FLASH ->
                                                    Shadow(color = Color.White, offset = Offset.Zero, blurRadius = 20f)
                                                else -> null
                                            }

                                            withStyle(
                                                style = SpanStyle(
                                                    color = wordColor,
                                                    background = wordBg,
                                                    textDecoration = wordDeco,
                                                    baselineShift = wordShift,
                                                    shadow = wordShadow,
                                                    fontWeight = if (isWordActive) FontWeight.Black else fontStyleWeight,
                                                    fontSize = (fontSize.value * wordScale).sp,
                                                    fontFamily = fontFam,
                                                    fontStyle = fontStyleAngle
                                                )
                                            ) {
                                                append(if (isUppercase) word.text.uppercase() else word.text)
                                            }
                                            if (index < effectiveWords.size - 1) {
                                                append(" ")
                                            }
                                        }
                                    }

                                    Text(
                                        text = annotatedString,
                                        fontSize = fontSize,
                                        fontFamily = fontFam,
                                        textAlign = captionTextAlign,
                                        softWrap = true,
                                        lineHeight = (fontSize.value * 1.35f).sp
                                    )
                                } else {
                                    // Motion / Pop / Bounce / Fade / 3D / Glitch animation on Phrase Segment
                                    val animatedColor = animatedPhraseColor(animType, segProgress, fontColor)
                                    val animatedLetterSpacing = animatedPhraseLetterSpacing(animType, segProgress)
                                    val baseSegText = if (isUppercase) activeSegment.text.uppercase() else activeSegment.text
                                    val displayText = animatedPhraseText(animType, segProgress, baseSegText)

                                    Text(
                                        text = displayText,
                                        color = animatedColor,
                                        fontSize = fontSize,
                                        fontFamily = fontFam,
                                        fontWeight = fontStyleWeight,
                                        fontStyle = fontStyleAngle,
                                        letterSpacing = animatedLetterSpacing,
                                        textAlign = captionTextAlign,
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
                            StudioSlider(
                                value = playbackProgress,
                                onValueChange = { progress ->
                                    playbackProgress = progress
                                    val targetMs = (progress * videoDurationMs).toLong()
                                    currentPositionMs = targetMs
                                    exoPlayer.seekTo(targetMs)
                                },
                                activeColor = PrimaryButtonColor,
                                inactiveColor = TextAndIconWhite.copy(alpha = 0.35f),
                                thumbColor = TextAndIconWhite,
                                trackHeight = 6.dp,
                                thumbLabel = "${(playbackProgress * 100).toInt()}%",
                                modifier = Modifier.height(28.dp)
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
                                                text = "Select Typography",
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
                                                    text = "${filteredFonts.size} Fonts",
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
                                                    viewModel.updateStyle { it.copy(fontName = item.key) }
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
                                                                val safeAlpha = if (primaryAlphaInt == 0) 255L else primaryAlphaInt.toLong()
                                                                val newColorHex = ((safeAlpha and 0xFFL) shl 24) or (colorHex and 0x00FFFFFFL)
                                                                viewModel.updateStyle { it.copy(primaryColorHex = newColorHex) }

                                                                val hsv = FloatArray(3)
                                                                android.graphics.Color.colorToHSV((colorHex and 0x00FFFFFFL).toInt(), hsv)
                                                                customPrimaryHue = hsv[0]
                                                                customPrimarySat = hsv[1]
                                                                customPrimaryBri = hsv[2]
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
                                                        viewModel.updateStyle { it.copy(primaryColorHex = newHex) }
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
                                                        viewModel.updateStyle { it.copy(primaryColorHex = newHex) }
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
                                                                val safeAlpha = if (hlAlphaInt == 0) 255L else hlAlphaInt.toLong()
                                                                val newHlHex = ((safeAlpha and 0xFFL) shl 24) or (colorHex and 0x00FFFFFFL)
                                                                viewModel.updateStyle { it.copy(highlightColorHex = newHlHex) }

                                                                val hsv = FloatArray(3)
                                                                android.graphics.Color.colorToHSV((colorHex and 0x00FFFFFFL).toInt(), hsv)
                                                                customHlHue = hsv[0]
                                                                customHlSat = hsv[1]
                                                                customHlBri = hsv[2]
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
                                                        viewModel.updateStyle { it.copy(highlightColorHex = newHex) }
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
                                                        viewModel.updateStyle { it.copy(highlightColorHex = newHex) }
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
                                    // 1. Header & Quick Remove Shadow Button
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Style, Shadow & Alignment",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextAndIconWhite
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isTransparentBg) PrimaryButtonColor else SurfaceCardBackground)
                                                    .clickable {
                                                        val newBg = if (isTransparentBg) 0x9917191DL else 0x00000000L
                                                        viewModel.updateStyle { it.copy(backgroundColorHex = newBg) }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = if (isTransparentBg) "✓ Shadow Removed" else "🚫 Remove Shadow",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isTransparentBg) Color.White else PrimaryButtonColor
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
                                                    text = "Text Alignment & Case",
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
                                                            .background(if (isLeft) PrimaryButtonColor else GlobalBackground)
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "left") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(Icons.AutoMirrored.Outlined.FormatAlignLeft, contentDescription = "Left", tint = if (isLeft) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Left", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isLeft) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isCenter = !isLeft && !currentStyle.textAlign.equals("right", ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isCenter) PrimaryButtonColor else GlobalBackground)
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "center") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(Icons.Outlined.FormatAlignCenter, contentDescription = "Center", tint = if (isCenter) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Center", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isCenter) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isRight = currentStyle.textAlign.equals("right", ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isRight) PrimaryButtonColor else GlobalBackground)
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(textAlign = "right") }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                            Icon(Icons.AutoMirrored.Outlined.FormatAlignRight, contentDescription = "Right", tint = if (isRight) Color.White else TextAndIconWhite, modifier = Modifier.size(15.dp))
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text("Right", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isRight) Color.White else TextAndIconWhite)
                                                        }
                                                    }

                                                    val isUpper = currentStyle.isUppercase
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isUpper) PrimaryButtonColor else GlobalBackground)
                                                            .clickable {
                                                                viewModel.updateStyle { it.copy(isUppercase = !it.isUppercase) }
                                                            }
                                                            .padding(vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = if (isUpper) "CAPS ON" else "ALL CAPS",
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
                                                        text = "Background Shadow Opacity",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextAndIconWhite.copy(alpha = 0.7f)
                                                    )
                                                    Text(
                                                        text = if (isTransparentBg) "0% (No Shadow)" else "${(currentBgAlpha * 100).toInt()}%",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (isTransparentBg) Color(0xFFFF5252) else PrimaryButtonColor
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

                                    // 4. 15 Ready-to-use Style Presets Header
                                    item {
                                        Text(
                                            text = "15 Visual Style & Background Presets",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextAndIconWhite
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }

                                    val stylePresets = listOf(
                                        StylePresetItem("no_shadow", "1. Clean Float • नो शैडो / पारदर्शी", "Completely remove dark background, floating text", 0x00000000L, 8f, false, currentStyle.textAlign),
                                        StylePresetItem("classic_pill", "2. Classic Dark Pill • क्लासिक पिल", "Soft translucent dark pill for clear contrast", 0x9917191DL, 8f, false, currentStyle.textAlign),
                                        StylePresetItem("deep_black", "3. Deep Black Box • ब्लैक बॉक्स", "Solid black background for bright active videos", 0xE6000000L, 6f, false, currentStyle.textAlign),
                                        StylePresetItem("capsule_round", "4. Capsule Oval • कैप्सूल राउंड", "Smooth fully rounded pill shape", 0x9911141BL, 24f, false, currentStyle.textAlign),
                                        StylePresetItem("cinema_wide", "5. Cinema Bar • सिनेमा बार", "Cinematic translucent horizontal letterbox", 0x66000000L, 0f, false, "center"),
                                        StylePresetItem("left_viral_hook", "6. Left Viral Hook • लेफ्ट हुक", "Left-aligned, bold ALL CAPS speech hook", 0x99000000L, 6f, true, "left"),
                                        StylePresetItem("right_dialogue", "7. Right Dialogue • राइट अलाइन", "Right-aligned artistic cinema subtitle", 0x88000000L, 8f, false, "right"),
                                        StylePresetItem("neon_cyan_aura", "8. Neon Cyan Box • नियॉन बॉक्स", "Cyber cyan tinted pill with glowing border", 0x4400E5FFL, 10f, true, currentStyle.textAlign, borderHex = 0xFF00E5FFL),
                                        StylePresetItem("crimson_alert", "9. Crimson Alert • रेड बैनर", "High-energy red background for viral news", 0xCCB00020L, 6f, true, currentStyle.textAlign, borderHex = 0xFFFF5252L),
                                        StylePresetItem("yellow_highlighter", "10. Yellow Marker • मार्कर बॉक्स", "Bright yellow highlighter marker box", 0xEEFFD700L, 6f, true, currentStyle.textAlign, textColorHex = 0xFF121212L),
                                        StylePresetItem("frosted_glass", "11. Frosted Glass • फ्रॉस्टेड ग्लास", "Modern translucent glass pill with crisp outline", 0x38FFFFFFL, 14f, false, currentStyle.textAlign, borderHex = 0x88FFFFFFL),
                                        StylePresetItem("royal_violet", "12. Royal Violet • रॉयल पर्पल", "Rich purple creator pill with neon trim", 0xCC4A148CL, 14f, false, currentStyle.textAlign, borderHex = 0xFFCE93D8L),
                                        StylePresetItem("ocean_cobalt", "13. Ocean Cobalt • ओशन ब्लू", "Deep royal blue studio subtitle box", 0xCC1543A8L, 12f, false, currentStyle.textAlign, borderHex = 0xFF64B5F6L),
                                        StylePresetItem("emerald_mint", "14. Emerald Mint • एमरल्ड बॉक्स", "Dark emerald pill with vibrant mint border", 0xCC004D40L, 12f, false, currentStyle.textAlign, borderHex = 0xFF00E676L),
                                        StylePresetItem("paper_white", "15. Paper White Tag • व्हाइट टैग", "Clean high-contrast white tag with dark text", 0xF2FFFFFFL, 10f, false, currentStyle.textAlign, textColorHex = 0xFF121212L)
                                    )

                                    items(stylePresets, key = { it.id }) { preset ->
                                        val isPresetSelected = (preset.bgHex == 0x00000000L && isTransparentBg) ||
                                            (preset.bgHex == rawBg && preset.radiusDp == currentStyle.cornerRadiusDp && preset.align == currentStyle.textAlign && preset.borderHex == currentStyle.boxBorderColorHex)
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.updateStyle {
                                                        it.copy(
                                                            backgroundColorHex = preset.bgHex,
                                                            cornerRadiusDp = preset.radiusDp,
                                                            textAlign = preset.align,
                                                            isUppercase = preset.upper,
                                                            boxBorderColorHex = preset.borderHex,
                                                            primaryColorHex = preset.textColorHex ?: if (it.primaryColorHex == 0xFF121212L) 0xFFFFFFFFL else it.primaryColorHex
                                                        )
                                                    }
                                                },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isPresetSelected) PrimaryButtonColor.copy(alpha = 0.22f) else SurfaceCardBackground
                                            ),
                                            border = if (isPresetSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryButtonColor) else null,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = preset.title,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                        Text(
                                                            text = preset.desc,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                            color = TextAndIconWhite.copy(alpha = 0.65f)
                                                        )
                                                    }
                                                    if (isPresetSelected) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = "Selected",
                                                            tint = PrimaryButtonColor,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                // Live Visual Reference Preview for this background preset
                                                val previewAlign = when (preset.align) {
                                                    "left" -> Alignment.CenterStart
                                                    "right" -> Alignment.CenterEnd
                                                    else -> Alignment.Center
                                                }
                                                val previewBg = if (preset.bgHex == 0L) Color.Transparent else Color(preset.bgHex)
                                                val previewTextColor = Color(preset.textColorHex ?: 0xFFFFFFFFL)
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(40.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                listOf(Color(0xFF1F242D), Color(0xFF2B3240), Color(0xFF1F242D))
                                                            )
                                                        )
                                                        .padding(horizontal = 10.dp),
                                                    contentAlignment = previewAlign
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(preset.radiusDp.dp))
                                                            .background(previewBg)
                                                            .then(
                                                                if (preset.borderHex != 0L) {
                                                                    Modifier.border(
                                                                        1.2.dp,
                                                                        Color(preset.borderHex),
                                                                        RoundedCornerShape(preset.radiusDp.dp)
                                                                    )
                                                                } else Modifier
                                                            )
                                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(
                                                            text = if (preset.upper) "REEL CAPTION • रील कैप्शन" else "Reel Caption • रील कैप्शन",
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = previewTextColor,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            EditorBottomTool.ANIMATION -> {
                                var selectedAnimCategory by remember { mutableStateOf(AnimationCategory.ALL) }
                                val filteredAnimations = remember(selectedAnimCategory) {
                                    if (selectedAnimCategory == AnimationCategory.ALL) animationStylesList
                                    else animationStylesList.filter { it.category == selectedAnimCategory }
                                }

                                // High performance continuous 60fps clock for live card animations
                                val animClockTransition = rememberInfiniteTransition(label = "animationClock")
                                val animLoopProgress by animClockTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(durationMillis = 2000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "animLoop"
                                )

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Animation Styles",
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
                                                    text = "${filteredAnimations.size} Animations",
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
                                            items(AnimationCategory.entries) { cat ->
                                                val isCatSelected = selectedAnimCategory == cat
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(if (isCatSelected) PrimaryButtonColor else SurfaceCardBackground)
                                                        .clickable { selectedAnimCategory = cat }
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

                                    items(filteredAnimations, key = { it.type.name }) { item ->
                                        val isSel = project?.animation?.type == item.type
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.updateAnimation { it.copy(type = item.type) }
                                                },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSel) PrimaryButtonColor.copy(alpha = 0.22f) else SurfaceCardBackground
                                            ),
                                            border = if (isSel) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryButtonColor) else null,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.title,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = TextAndIconWhite
                                                        )
                                                        Text(
                                                            text = item.description,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                            color = TextAndIconWhite.copy(alpha = 0.65f)
                                                        )
                                                    }
                                                    if (isSel) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = "Selected",
                                                            tint = PrimaryButtonColor,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                // LIVE RUNNING ANIMATION PREVIEW IN EVERY CARD
                                                LiveAnimationCardPreview(
                                                    animType = item.type,
                                                    progress = animLoopProgress,
                                                    sampleText = item.sampleText
                                                )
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
