package com.prernamittal.captiongenerator.features.home

import com.prernamittal.captiongenerator.core.analytics.Analytics
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.R
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.BrandPrimary
import com.prernamittal.captiongenerator.core.theme.BrandPrimaryDark
import com.prernamittal.captiongenerator.core.theme.BrandPrimaryLight
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.OutlineSubtle
import com.prernamittal.captiongenerator.core.theme.PrimaryButton
import com.prernamittal.captiongenerator.core.theme.PrimarySelectedOutline
import com.prernamittal.captiongenerator.core.theme.StudioDialog
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceRaised
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.TextFaint
import com.prernamittal.captiongenerator.core.theme.TextMuted
import com.prernamittal.captiongenerator.features.modelmanager.LanguagePacks

/** Width of the drawer panel. The rest of the screen stays visible behind the scrim. */
val DrawerWidth = 308.dp

/**
 * The panel that slides in from the left of the home screen: the app's header, the places a user
 * can go, and the small things every app needs (share, rate, about).
 *
 * @param isOpen true while the drawer is showing, so the pack count is fresh each time it opens
 * @param onClose closes the drawer; every row calls it before doing its own work
 */
@Composable
fun AppDrawerContent(
    isOpen: Boolean,
    projectCount: Int,
    onClose: () -> Unit,
    onNewVideo: () -> Unit,
    onOpenLanguagePacks: () -> Unit,
    onOpenStorage: () -> Unit
) {
    val context = LocalContext.current
    var packCount by remember { mutableStateOf<Int?>(null) }
    var showHowItWorks by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LaunchedEffect(isOpen) {
        if (isOpen) packCount = LanguagePacks.installed(context).size
    }

    if (showHowItWorks) HowItWorksDialog(onDismiss = { showHowItWorks = false })
    if (showAbout) AboutDialog(version = appVersion(context), onDismiss = { showAbout = false })

    val panelShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    Column(
        modifier = Modifier
            .width(DrawerWidth)
            .fillMaxHeight()
            .clip(panelShape)
            .background(GlobalBackground)
            .border(1.dp, OutlineSubtle.copy(alpha = 0.6f), panelShape)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            DrawerHeader(projectCount = projectCount, packCount = packCount)

            SectionLabel("Workspace")
            DrawerRow(
                icon = AppIcons.Folder,
                label = "Projects",
                selected = true,
                trailing = projectCount.takeIf { it > 0 }?.toString(),
                onClick = onClose
            )
            DrawerRow(
                icon = AppIcons.Clapperboard,
                label = "New video",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "new_video"); onClose(); onNewVideo() }
            )

            SectionLabel("Library")
            DrawerRow(
                icon = AppIcons.Languages,
                label = "Language packs",
                trailing = packCount?.takeIf { it > 0 }?.toString(),
                onClick = { Analytics.log("drawer_item_tapped", "item" to "language_packs"); onClose(); onOpenLanguagePacks() }
            )
            DrawerRow(
                icon = AppIcons.HardDrive,
                label = "Storage",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "storage"); onClose(); onOpenStorage() }
            )

            SectionLabel("More")
            DrawerRow(
                icon = AppIcons.Sparkles,
                label = "How it works",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "how_it_works"); showHowItWorks = true }
            )
            DrawerRow(
                icon = AppIcons.Share,
                label = "Share the app",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "share_app"); onClose(); shareApp(context) }
            )
            DrawerRow(
                icon = AppIcons.Star,
                label = "Rate on Play Store",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "rate_app"); onClose(); openStorePage(context) }
            )
            DrawerRow(
                icon = AppIcons.Info,
                label = "About",
                onClick = { Analytics.log("drawer_item_tapped", "item" to "about"); showAbout = true }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        HorizontalDivider(color = OutlineSubtle.copy(alpha = 0.6f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(AppIcons.Smartphone, contentDescription = null, tint = AccentOnDark, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Made on your phone",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "v${appVersion(context)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextFaint
            )
        }
    }
}

/** The card at the top: the app's mark and name over a warm glow, then two counts. */
@Composable
private fun DrawerHeader(projectCount: Int, packCount: Int?) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceCardBackground)
            .background(
                Brush.linearGradient(
                    listOf(BrandPrimary.copy(alpha = 0.42f), BrandPrimaryDark.copy(alpha = 0.10f), Color.Transparent)
                )
            )
            .border(1.dp, OutlineSubtle, shape)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(BrandPrimaryLight, BrandPrimaryDark))),
                contentAlignment = Alignment.Center
            ) {
                Icon(AppIcons.Captions, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Captions for any video",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeaderCount(
                value = projectCount.toString(),
                label = if (projectCount == 1) "Project" else "Projects",
                modifier = Modifier.weight(1f)
            )
            HeaderCount(
                value = packCount?.toString() ?: "–",
                label = if (packCount == 1) "Language pack" else "Language packs",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HeaderCount(value: String, label: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(GlobalBackground.copy(alpha = 0.55f))
            .border(1.dp, OutlineSubtle.copy(alpha = 0.7f), shape)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextAndIconWhite
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp),
        color = TextFaint,
        modifier = Modifier.padding(start = 10.dp, top = 16.dp, bottom = 4.dp)
    )
}

/** One destination. The selected one carries the primary outline, like every selected item in the app. */
@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    trailing: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .heightIn(min = 46.dp)
            .clip(shape)
            .border(1.dp, if (selected) PrimarySelectedOutline else Color.Transparent, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(SurfaceCardBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AccentOnDark else TextAndIconWhite,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp
            ),
            color = TextAndIconWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextMuted,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SurfaceRaised)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            )
        } else if (!selected) {
            Icon(AppIcons.ChevronRight, contentDescription = null, tint = TextFaint, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun HowItWorksDialog(onDismiss: () -> Unit) {
    StudioDialog(onDismiss = onDismiss) {
        Text(
            text = "How it works",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextAndIconWhite
        )
        Spacer(modifier = Modifier.height(14.dp))
        Step(1, "Import a video", "Pick any video from your gallery.")
        Step(2, "Choose the spoken language", "The first time, its language pack is downloaded once.")
        Step(3, "Edit and style", "Fix words, change the font, colour and animation.")
        Step(4, "Export", "The video with captions is saved to your gallery.")
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryButton("Got it", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Step(number: Int, title: String, detail: String) {
    Row(modifier = Modifier.padding(bottom = 12.dp)) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .border(1.dp, PrimarySelectedOutline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = AccentOnDark
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, fontSize = 15.sp),
                color = TextAndIconWhite
            )
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

@Composable
private fun AboutDialog(version: String, onDismiss: () -> Unit) {
    StudioDialog(onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextAndIconWhite
        )
        Text(text = "Version $version", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Captions are made on your phone. Your videos, audio and captions are never uploaded. " +
                "The internet is used to download language packs and to send anonymous usage statistics, " +
                "such as which screens and features are opened.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(18.dp))
        PrimaryButton("Close", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
    }
}

private fun appVersion(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""

private fun storeLink(context: Context) = "https://play.google.com/store/apps/details?id=${context.packageName}"

private fun shareApp(context: Context) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Add captions to any video, right on your phone: ${storeLink(context)}")
    context.startActivity(Intent.createChooser(send, null))
}

/**
 * Opens the app's page in Google Play. The Play Store app is named directly: on phones that also
 * have the maker's own store, a plain store link opens that one, which does not list the app.
 * Without the Play Store app the page opens in the browser.
 */
private fun openStorePage(context: Context) {
    val page = Intent(Intent.ACTION_VIEW, Uri.parse(storeLink(context)))
    try {
        context.startActivity(Intent(page).setPackage(PLAY_STORE_PACKAGE))
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(page)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Google Play is not available on this phone", Toast.LENGTH_SHORT).show()
        }
    }
}

private const val PLAY_STORE_PACKAGE = "com.android.vending"
