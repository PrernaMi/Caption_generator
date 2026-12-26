package com.prernamittal.captiongenerator.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.prernamittal.captiongenerator.R

/** The font of the app's own interface. Caption fonts are separate, see FontCatalog. */
val AppFontFamily = FontFamily(
    Font(R.font.ui_poppins_regular, FontWeight.Normal),
    Font(R.font.ui_poppins_medium, FontWeight.Medium),
    Font(R.font.ui_poppins_semibold, FontWeight.SemiBold),
    Font(R.font.ui_poppins_bold, FontWeight.Bold)
)

private fun style(weight: FontWeight, size: Int, lineHeight: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = spacing.sp
)

val VnTypography = Typography(
    displayLarge = style(FontWeight.Bold, 44, 52),
    displayMedium = style(FontWeight.Bold, 38, 46),
    displaySmall = style(FontWeight.Bold, 32, 40),
    headlineLarge = style(FontWeight.Bold, 28, 36),
    headlineMedium = style(FontWeight.SemiBold, 24, 32),
    headlineSmall = style(FontWeight.SemiBold, 22, 28),
    titleLarge = style(FontWeight.SemiBold, 20, 26),
    titleMedium = style(FontWeight.SemiBold, 16, 22),
    titleSmall = style(FontWeight.SemiBold, 14, 20),
    bodyLarge = style(FontWeight.Normal, 15, 22),
    bodyMedium = style(FontWeight.Normal, 13, 19),
    bodySmall = style(FontWeight.Normal, 12, 17),
    labelLarge = style(FontWeight.SemiBold, 14, 18, 0.1),
    labelMedium = style(FontWeight.Medium, 12, 16, 0.1),
    labelSmall = style(FontWeight.Medium, 11, 14, 0.1)
)
