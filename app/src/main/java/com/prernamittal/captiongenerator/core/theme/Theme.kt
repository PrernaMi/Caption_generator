package com.prernamittal.captiongenerator.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * The app's single dark theme. Colours are in Color.kt and text styles in Type.kt.
 * Cards are flat: a thin outline, no shadow.
 */
private val StrictDarkColorScheme = darkColorScheme(
    primary = PrimaryButtonColor,
    onPrimary = TextAndIconWhite,
    primaryContainer = PrimarySelectedFill,
    onPrimaryContainer = TextAndIconWhite,
    secondary = PrimaryButtonColor,
    onSecondary = TextAndIconWhite,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = TextAndIconWhite,
    tertiary = PrimaryButtonColor,
    onTertiary = TextAndIconWhite,
    background = GlobalBackground,
    onBackground = TextAndIconWhite,
    surface = SurfaceCardBackground,
    onSurface = TextAndIconWhite,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = GlobalBackground,
    surfaceContainerLow = SurfaceCardBackground,
    surfaceContainer = SurfaceCardBackground,
    surfaceContainerHigh = SurfaceCardBackground,
    surfaceContainerHighest = SurfaceRaised,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle,
    error = DangerRed,
    onError = TextAndIconWhite
)
@Composable
fun OfflineCaptionTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = StrictDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = GlobalBackground.toArgb()
                window.navigationBarColor = GlobalBackground.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VnTypography,
        content = content
    )
}
