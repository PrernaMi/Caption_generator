package com.example.offlinecaption.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = VnPrimaryViolet,
    onPrimary = VnTextPrimary,
    primaryContainer = VnSurfaceElevated,
    onPrimaryContainer = VnCyanAccent,
    secondary = VnCyanAccent,
    onSecondary = VnBackground,
    secondaryContainer = VnSurfaceVariant,
    onSecondaryContainer = VnTextPrimary,
    tertiary = VnSakuraPink,
    onTertiary = VnTextPrimary,
    background = VnBackground,
    onBackground = VnTextPrimary,
    surface = VnSurface,
    onSurface = VnTextPrimary,
    surfaceVariant = VnSurfaceVariant,
    onSurfaceVariant = VnTextSecondary,
    outline = VnOutline,
    outlineVariant = VnOutlineLuminous,
    error = VnError,
    onError = VnTextPrimary
)

@Composable
fun OfflineCaptionTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = VnBackground.toArgb()
                window.navigationBarColor = VnBackground.toArgb()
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
