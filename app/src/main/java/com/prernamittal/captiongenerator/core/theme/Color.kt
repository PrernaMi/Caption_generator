package com.prernamittal.captiongenerator.core.theme

import androidx.compose.ui.graphics.Color

// Strict Custom Design System Palette (STRICTLY 4 HEX CODES ONLY)
// Global Background (all screens): #17191d
val GlobalBackground = Color(0xFF17191D)

// Surface/Cards Background: #313339
val SurfaceCardBackground = Color(0xFF313339)

// Primary Buttons: #2a5ed0
val PrimaryButtonColor = Color(0xFF2A5ED0)

// All Text and Icons: #ffffff (White)
val TextAndIconWhite = Color(0xFFFFFFFF)

// Strict Design System Mappings:
// All surfaces, buttons, text, and icons strictly resolve to the 4 hex codes above.
// No purple, no teal. Zero borders, zero strokes, zero shadow.
val VnBackground = GlobalBackground
val VnSurface = SurfaceCardBackground
val VnSurfaceVariant = SurfaceCardBackground
val VnSurfaceElevated = SurfaceCardBackground

val VnPrimaryViolet = PrimaryButtonColor
val VnPrimaryVioletLight = PrimaryButtonColor
val VnCyanAccent = PrimaryButtonColor
val VnSakuraPink = PrimaryButtonColor
val VnGold = PrimaryButtonColor

val VnTextPrimary = TextAndIconWhite
val VnTextSecondary = TextAndIconWhite
val VnTextTertiary = TextAndIconWhite

// NO borders/strokes (transparent)
val VnOutline = Color.Transparent
val VnOutlineLuminous = Color.Transparent

val VnError = PrimaryButtonColor
val VnSuccess = PrimaryButtonColor
