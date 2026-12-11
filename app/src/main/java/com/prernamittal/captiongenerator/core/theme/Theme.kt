package com.prernamittal.captiongenerator.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Strict Custom Theme System:
 * - Global Background (all screens): #17191d
 * - Surface/Cards Background: #313339
 * - Primary Buttons: #2a5ed0
 * - All Text and Icons: #ffffff (White)
 *
 * Rules:
 * - Cards must have NO borders, NO strokes, and ZERO elevation/shadow.
 * - Do not use any Material default colors (no purple, no teal).
 * - Strictly enforce this color palette across the application.
 */
private val StrictDarkColorScheme = darkColorScheme(
    primary = PrimaryButtonColor,
    onPrimary = TextAndIconWhite,
    primaryContainer = PrimaryButtonColor,
    onPrimaryContainer = TextAndIconWhite,
    secondary = PrimaryButtonColor,
    onSecondary = TextAndIconWhite,
    secondaryContainer = SurfaceCardBackground,
    onSecondaryContainer = TextAndIconWhite,
    tertiary = PrimaryButtonColor,
    onTertiary = TextAndIconWhite,
    background = GlobalBackground,
    onBackground = TextAndIconWhite,
    surface = SurfaceCardBackground,
    onSurface = TextAndIconWhite,
    surfaceVariant = SurfaceCardBackground,
    onSurfaceVariant = TextAndIconWhite,
    outline = Color.Transparent,
    outlineVariant = Color.Transparent,
    error = PrimaryButtonColor,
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
