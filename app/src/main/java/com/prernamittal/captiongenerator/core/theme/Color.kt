package com.prernamittal.captiongenerator.core.theme

import androidx.compose.ui.graphics.Color

// The app's colours. Every screen reads these names, so a change here restyles the whole app.

// The brand palette. Everything below is built from these five.
val BrandPrimary = Color(0xFFC4452A)
val BrandPrimaryLight = Color(0xFFDE5A3E)
val BrandPrimaryDark = Color(0xFF9E3320)
val BrandSecondary = Color(0xFF444545)
val BrandSecondaryLight = Color(0xFF58595B)

// Page background behind every screen: a darker step of the brand grey
val GlobalBackground = Color(0xFF2B2C2C)

// Cards, sheets and dialogs
val SurfaceCardBackground = Color(0xFF373838)

// Chips, input fields and other controls that sit on a card
val SurfaceRaised = BrandSecondary

// Thin line around cards and controls
val OutlineSubtle = BrandSecondaryLight

// Main action colour as a fill: sliders, switches, selected items
val PrimaryButtonColor = BrandPrimary

// The brand colour for icons, text and thin lines. The lighter step reads better on dark grey.
val AccentOnDark = BrandPrimaryLight

// A calm red for delete actions inside dialogs and menus, where the full red shouts.
val DangerSoft = Color(0xFFE58A8A)

// Fill and content colour of every main action button.
val ButtonFill = BrandPrimary
val OnButtonFill = Color(0xFFFFFFFF)

// A selected chip, tab or tile keeps its normal fill and gets this line around it.
// PrimarySelectedFill is only left for the Material colour scheme.
val PrimarySelectedFill = Color(0xFF5C3730)
val PrimarySelectedOutline = BrandPrimary

// Main text and icons
val TextAndIconWhite = Color(0xFFFFFFFF)

// Supporting text (subtitles, hints) and the least important text (captions, disabled)
val TextMuted = Color(0xFFB4B5B6)
val TextFaint = Color(0xFF8C8D8F)

val DangerRed = Color(0xFFFF5A5F)
val SuccessGreen = Color(0xFF34C77B)
val PremiumGold = Color(0xFFE9B84A)

// Older names, still used by many screens
val VnBackground = GlobalBackground
val VnSurface = SurfaceCardBackground
val VnSurfaceVariant = SurfaceCardBackground
val VnSurfaceElevated = SurfaceRaised

val VnPrimaryViolet = PrimaryButtonColor
val VnPrimaryVioletLight = AccentOnDark
val VnCyanAccent = AccentOnDark
val VnSakuraPink = AccentOnDark
val VnGold = PremiumGold

val VnTextPrimary = TextAndIconWhite
val VnTextSecondary = TextMuted
val VnTextTertiary = TextFaint

val VnOutline = OutlineSubtle
val VnOutlineLuminous = OutlineSubtle

val VnError = DangerRed
val VnSuccess = SuccessGreen
