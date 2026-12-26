package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedFill
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.R

internal val TileTop = Color(0xFF3E4044)
internal val TileBottom = Color(0xFF2E3033)
internal val ChipBackground = Color(0xFF383A3E)
internal val Accent = Color(0xFF2F80ED)

private const val PREVIEW_TEXT = "Auto Captions"

enum class FontCategory(val label: String) {
    ALL("All"),
    HINDI("Hindi"),
    REELS("Reels & Viral"),
    AESTHETIC("Poetry & Aesthetic"),
    SERIF("Classic Serif"),
    TECH("Tech & Minimal")
}

/**
 * A caption font backed by its own file in res/font (licenses: assets/font_licenses).
 * Weight and style stay Normal by default because each file already is the intended cut.
 */
data class FontItem(
    val key: String,
    val title: String,
    val fontRes: Int,
    val category: FontCategory,
    val isNew: Boolean = false,
    val weight: FontWeight = FontWeight.Normal,
    val style: FontStyle = FontStyle.Normal
) {
    val family: FontFamily = FontFamily(Font(fontRes))
}

val fontsList = listOf(
    // Original keys, kept so saved projects keep their font
    FontItem("bold-impact", "Bold Impact", R.font.cap_bold_impact, FontCategory.REELS),
    FontItem("hindi-headline", "Hindi Headline", R.font.cap_hindi_headline, FontCategory.HINDI),
    FontItem("hindi-bold", "Hindi Bold", R.font.cap_hindi_bold, FontCategory.HINDI),
    FontItem("hindi-suvichar", "Hindi Quotes", R.font.cap_hindi_suvichar, FontCategory.HINDI),
    FontItem("hindi-shayari", "Hindi Shayari", R.font.cap_hindi_shayari, FontCategory.AESTHETIC),
    FontItem("hindi-dialogue", "Hindi Dialogue", R.font.cap_hindi_dialogue, FontCategory.HINDI),
    FontItem("hindi-bhakti", "Hindi Bhakti", R.font.cap_hindi_bhakti, FontCategory.HINDI),
    FontItem("hindi-story", "Hindi Story", R.font.cap_hindi_story, FontCategory.HINDI),
    FontItem("hindi-kavita", "Hindi Poetry", R.font.cap_hindi_kavita, FontCategory.AESTHETIC),
    FontItem("hindi-gyan", "Motivation", R.font.cap_hindi_gyan, FontCategory.HINDI),
    FontItem("hindi-subtitle", "Subtitle", R.font.cap_hindi_subtitle, FontCategory.HINDI),
    FontItem("hindi-natak", "Hindi Drama", R.font.cap_hindi_natak, FontCategory.HINDI),
    FontItem("hindi-sahitya", "Sahitya", R.font.cap_hindi_sahitya, FontCategory.HINDI),
    FontItem("hindi-patrika", "Hindi Press", R.font.cap_hindi_patrika, FontCategory.HINDI),
    FontItem("hindi-yuva", "Hindi Youth", R.font.cap_hindi_yuva, FontCategory.HINDI),
    FontItem("hindi-sufi", "Hindi Sufi", R.font.cap_hindi_sufi, FontCategory.AESTHETIC),
    FontItem("hindi-desi", "Desi Swag", R.font.cap_hindi_desi, FontCategory.HINDI),
    FontItem("hindi-geet", "Hindi Geet", R.font.cap_hindi_geet, FontCategory.AESTHETIC),
    FontItem("hindi-vichar", "Vachan", R.font.cap_hindi_vichar, FontCategory.HINDI),
    FontItem("hindi-radio", "Hindi Radio", R.font.cap_hindi_radio, FontCategory.HINDI),
    FontItem("reels-black", "Ultra Black", R.font.cap_reels_black, FontCategory.REELS),
    FontItem("reels-condensed", "Tall", R.font.cap_reels_condensed, FontCategory.REELS),
    FontItem("reels-italic-hook", "Dynamic", R.font.cap_reels_italic_hook, FontCategory.REELS),
    FontItem("sans-serif", "Modern Clean", R.font.cap_sans_serif, FontCategory.REELS),
    FontItem("condensed-bold", "Condensed", R.font.cap_condensed_bold, FontCategory.REELS),
    FontItem("sans-heavy", "Punch", R.font.cap_sans_heavy, FontCategory.REELS),
    FontItem("gym-beast", "Beast Mode", R.font.cap_gym_beast, FontCategory.REELS),
    FontItem("gaming-streamer", "Gaming", R.font.cap_gaming_streamer, FontCategory.REELS),
    FontItem("news-ticker", "Breaking", R.font.cap_news_ticker, FontCategory.REELS),
    FontItem("finance-wealth", "Wealth", R.font.cap_finance_wealth, FontCategory.REELS),
    FontItem("serif", "Editorial", R.font.cap_serif, FontCategory.SERIF),
    FontItem("hindi-serif", "Hindi Serif", R.font.cap_hindi_serif, FontCategory.SERIF),
    FontItem("serif-bold", "Royal", R.font.cap_serif_bold, FontCategory.SERIF),
    FontItem("serif-black", "Heavy Serif", R.font.cap_serif_black, FontCategory.SERIF),
    FontItem("serif-italic", "Poetic", R.font.cap_serif_italic, FontCategory.SERIF),
    FontItem("serif-bold-italic", "Mystery", R.font.cap_serif_bold_italic, FontCategory.SERIF),
    FontItem("serif-literary", "Novel", R.font.cap_serif_literary, FontCategory.SERIF),
    FontItem("serif-vintage", "Vintage", R.font.cap_serif_vintage, FontCategory.SERIF),
    FontItem("luxury-gold", "Luxury", R.font.cap_luxury_gold, FontCategory.SERIF),
    FontItem("serif-academic", "Academic", R.font.cap_serif_academic, FontCategory.SERIF),
    FontItem("cursive", "Script", R.font.cap_cursive, FontCategory.AESTHETIC),
    FontItem("cursive-bold", "Signature", R.font.cap_cursive_bold, FontCategory.AESTHETIC),
    FontItem("casual-vlog", "Vlog", R.font.cap_casual_vlog, FontCategory.AESTHETIC),
    FontItem("casual-bold", "Casual Bold", R.font.cap_casual_bold, FontCategory.AESTHETIC),
    FontItem("minimal-light", "Lowkey", R.font.cap_minimal_light, FontCategory.TECH),
    FontItem("sans-thin", "Thin", R.font.cap_sans_thin, FontCategory.TECH),
    FontItem("sans-medium", "Studio", R.font.cap_sans_medium, FontCategory.TECH),
    FontItem("monospace", "Tech Mono", R.font.cap_monospace, FontCategory.TECH),
    FontItem("monospace-light", "Hacker", R.font.cap_monospace_light, FontCategory.TECH),
    FontItem("serif-monospace", "Retro", R.font.cap_serif_monospace, FontCategory.TECH),
    // Newly added
    FontItem("luckiest", "Bubbly", R.font.cap_luckiest, FontCategory.REELS, isNew = true),
    FontItem("bungee", "Sunset", R.font.cap_bungee, FontCategory.REELS, isNew = true),
    FontItem("lilita", "Spotlight", R.font.cap_lilita, FontCategory.REELS, isNew = true),
    FontItem("komika", "Hype", R.font.cap_komika, FontCategory.REELS, isNew = true),
    FontItem("titan", "Titan", R.font.cap_titan, FontCategory.REELS, isNew = true),
    FontItem("rubikmono", "Block", R.font.cap_rubikmono, FontCategory.REELS, isNew = true),
    FontItem("sigmar", "Sigmar", R.font.cap_sigmar, FontCategory.REELS, isNew = true),
    FontItem("passion", "Passion", R.font.cap_passion, FontCategory.REELS, isNew = true),
    FontItem("alfa", "Slab Hit", R.font.cap_alfa, FontCategory.REELS, isNew = true),
    FontItem("blackops", "Military", R.font.cap_blackops, FontCategory.REELS, isNew = true),
    FontItem("righteous", "Retro Pop", R.font.cap_righteous, FontCategory.REELS, isNew = true),
    FontItem("fredoka", "Soft Pop", R.font.cap_fredoka, FontCategory.REELS, isNew = true),
    FontItem("chewy", "Chewy", R.font.cap_chewy, FontCategory.REELS, isNew = true),
    FontItem("bowlby", "Jumbo", R.font.cap_bowlby, FontCategory.REELS, isNew = true),
    FontItem("shrikhand", "Groovy", R.font.cap_shrikhand, FontCategory.REELS, isNew = true),
    FontItem("monoton", "Neon Line", R.font.cap_monoton, FontCategory.TECH, isNew = true),
    FontItem("orbitron", "Future", R.font.cap_orbitron, FontCategory.TECH, isNew = true),
    FontItem("audiowide", "Wide", R.font.cap_audiowide, FontCategory.TECH, isNew = true),
    FontItem("pressstart", "Pixel", R.font.cap_pressstart, FontCategory.TECH, isNew = true),
    FontItem("vt323", "Terminal", R.font.cap_vt323, FontCategory.TECH, isNew = true),
    FontItem("spacegrotesk", "Grotesk", R.font.cap_spacegrotesk, FontCategory.TECH, isNew = true),
    FontItem("michroma", "Micro", R.font.cap_michroma, FontCategory.TECH, isNew = true),
    FontItem("quicksand", "Rounded", R.font.cap_quicksand, FontCategory.TECH, isNew = true),
    FontItem("lobster", "Lobster", R.font.cap_lobster, FontCategory.AESTHETIC, isNew = true),
    FontItem("satisfy", "Satisfy", R.font.cap_satisfy, FontCategory.AESTHETIC, isNew = true),
    FontItem("greatvibes", "Wedding", R.font.cap_greatvibes, FontCategory.AESTHETIC, isNew = true),
    FontItem("sacramento", "Autograph", R.font.cap_sacramento, FontCategory.AESTHETIC, isNew = true),
    FontItem("shadows", "Doodle", R.font.cap_shadows, FontCategory.AESTHETIC, isNew = true),
    FontItem("indie", "Indie", R.font.cap_indie, FontCategory.AESTHETIC, isNew = true),
    FontItem("amatic", "Sketch", R.font.cap_amatic, FontCategory.AESTHETIC, isNew = true),
    FontItem("gloria", "Notebook", R.font.cap_gloria, FontCategory.AESTHETIC, isNew = true),
    FontItem("courgette", "Courgette", R.font.cap_courgette, FontCategory.AESTHETIC, isNew = true),
    FontItem("creepster", "Horror", R.font.cap_creepster, FontCategory.AESTHETIC, isNew = true),
    FontItem("specialelite", "Typewriter", R.font.cap_specialelite, FontCategory.SERIF, isNew = true),
    FontItem("dmserif", "Display", R.font.cap_dmserif, FontCategory.SERIF, isNew = true),
    FontItem("yeseva", "Fashion", R.font.cap_yeseva, FontCategory.SERIF, isNew = true),
    FontItem("prata", "Prata", R.font.cap_prata, FontCategory.SERIF, isNew = true),
    FontItem("cinzeldeco", "Palace", R.font.cap_cinzeldeco, FontCategory.SERIF, isNew = true),
    FontItem("ranga", "Rang", R.font.cap_ranga, FontCategory.HINDI, isNew = true),
    FontItem("arya", "Arya", R.font.cap_arya, FontCategory.HINDI, isNew = true),
    FontItem("biryani", "Biryani", R.font.cap_biryani, FontCategory.HINDI, isNew = true),
    FontItem("dekko", "Chalk", R.font.cap_dekko, FontCategory.HINDI, isNew = true),
    FontItem("glegoo", "Glegoo", R.font.cap_glegoo, FontCategory.HINDI, isNew = true),
    FontItem("halant", "Halant", R.font.cap_halant, FontCategory.HINDI, isNew = true),
    FontItem("jaldi", "Jaldi", R.font.cap_jaldi, FontCategory.HINDI, isNew = true),
    FontItem("palanquin", "Palanquin", R.font.cap_palanquin, FontCategory.HINDI, isNew = true),
    FontItem("sarpanch", "Sarpanch", R.font.cap_sarpanch, FontCategory.HINDI, isNew = true),
    FontItem("gotu", "Gotu", R.font.cap_gotu, FontCategory.HINDI, isNew = true),
    FontItem("akshar", "Akshar", R.font.cap_akshar, FontCategory.HINDI, isNew = true),
    FontItem("inknut", "Antique", R.font.cap_inknut, FontCategory.HINDI, isNew = true)
)

/** Three-column font picker shown in the editor's Font tab. */
@Composable
fun FontPickerGrid(
    selectedKey: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var category by remember { mutableStateOf(FontCategory.ALL) }
    val fonts = remember(category) {
        if (category == FontCategory.ALL) fontsList else fontsList.filter { it.category == category }
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            items(FontCategory.entries) { cat ->
                val selected = category == cat
                Text(
                    text = if (cat == FontCategory.ALL) "${cat.label} (${fontsList.size})" else cat.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) PrimarySelectedFill else ChipBackground)
                        .border(
                            1.dp,
                            if (selected) PrimarySelectedOutline else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { category = cat }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(fonts, key = { it.key }) { font ->
                FontTile(
                    font = font,
                    selected = font.key.equals(selectedKey, ignoreCase = true),
                    onClick = { onSelect(font.key) }
                )
            }
        }
    }
}

@Composable
private fun FontTile(font: FontItem, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.65f)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(TileTop, TileBottom)))
                .then(if (selected) Modifier.border(2.dp, Color.White, shape) else Modifier)
        ) {
            FittedPreview(font)
            if (font.isNew) {
                Text(
                    text = "New",
                    color = Color.White,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Accent)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        Text(
            text = font.title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) Accent else Color.White.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Preview on one line; wide fonts wrap to two lines and then shrink until they fit. */
@Composable
private fun FittedPreview(font: FontItem) {
    var lines by remember(font.key) { mutableIntStateOf(1) }
    var size by remember(font.key) { mutableFloatStateOf(15f) }
    Text(
        text = if (lines == 1) PREVIEW_TEXT else PREVIEW_TEXT.replace(' ', '\n'),
        fontFamily = font.family,
        fontWeight = font.weight,
        fontStyle = font.style,
        fontSize = size.sp,
        lineHeight = (size * 1.3f).sp,
        color = Color.White,
        textAlign = TextAlign.Center,
        maxLines = lines,
        softWrap = false,
        onTextLayout = { result ->
            if (result.hasVisualOverflow) {
                if (lines == 1) lines = 2 else if (size > 7f) size *= 0.9f
            }
        },
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}
