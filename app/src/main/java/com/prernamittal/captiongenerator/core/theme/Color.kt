package com.prernamittal.captiongenerator.core.theme

import androidx.compose.ui.graphics.Color

// The app's colours. Every screen reads these names, so a change here restyles the whole app.

// Page background behind every screen
val GlobalBackground = Color(0xFF26282B)

// Cards, sheets and dialogs
val SurfaceCardBackground = Color(0xFF2E3033)

// Chips, input fields and other controls that sit on a card
val SurfaceRaised = Color(0xFF383A3E)

// Thin line around cards and controls
val OutlineSubtle = Color(0xFF3E3F43)

// Main action colour: primary buttons, sliders, switches, selected items
val PrimaryButtonColor = Color(0xFF2F80ED)

// A calm red for delete actions inside dialogs and menus, where the full red shouts.
val DangerSoft = Color(0xFFE58A8A)

// Fill and content colour of every main action button.
val ButtonFill = Color(0xFF9FBBD6)
val OnButtonFill = Color(0xFF111418)

// Fill and line of a selected chip
val PrimarySelectedFill = Color(0xFF39485B)
val PrimarySelectedOutline = Color(0xFF5375A1)

// Main text and icons
val TextAndIconWhite = Color(0xFFFFFFFF)

// Supporting text (subtitles, hints) and the least important text (captions, disabled)
val TextMuted = Color(0xFFA6A9AF)
val TextFaint = Color(0xFF7C7F86)

val DangerRed = Color(0xFFFF5A5F)
val SuccessGreen = Color(0xFF34C77B)
val PremiumGold = Color(0xFFE9B84A)

// Older names, still used by many screens
val VnBackground = GlobalBackground
val VnSurface = SurfaceCardBackground
val VnSurfaceVariant = SurfaceCardBackground
val VnSurfaceElevated = SurfaceRaised

val VnPrimaryViolet = PrimaryButtonColor
val VnPrimaryVioletLight = PrimaryButtonColor
val VnCyanAccent = PrimaryButtonColor
val VnSakuraPink = PrimaryButtonColor
val VnGold = PremiumGold

val VnTextPrimary = TextAndIconWhite
val VnTextSecondary = TextMuted
val VnTextTertiary = TextFaint

val VnOutline = OutlineSubtle
val VnOutlineLuminous = OutlineSubtle

val VnError = DangerRed
val VnSuccess = SuccessGreen
