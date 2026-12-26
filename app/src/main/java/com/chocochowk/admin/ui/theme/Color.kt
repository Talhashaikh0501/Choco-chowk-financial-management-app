package com.chocochowk.admin.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val BrandYellow = Color(0xFFF2C94C)
val BrandYellowSoft = Color(0xFFFFE9A8)
val BrandRed = Color(0xFFB94737)
val BrandRedSoft = Color(0xFFF5DDD8)

val WarmBackground = Color(0xFFFAF7F0)
val PureWhite = Color(0xFFFFFFFF)
val Ink = Color(0xFF24211D)
val MutedInk = Color(0xFF766E64)
val SoftOutline = Color(0xFFE7DED1)
val SuccessGreen = Color(0xFF287A55)

val CCAdminColorScheme = lightColorScheme(
    primary = BrandYellow,
    onPrimary = Ink,
    primaryContainer = BrandYellowSoft,
    onPrimaryContainer = Ink,
    secondary = BrandRed,
    onSecondary = PureWhite,
    secondaryContainer = BrandRedSoft,
    onSecondaryContainer = Ink,
    background = WarmBackground,
    onBackground = Ink,
    surface = PureWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF2EEE6),
    onSurfaceVariant = MutedInk,
    outline = SoftOutline,
    outlineVariant = Color(0xFFECE5DA),
    error = Color(0xFFB3261E),
    onError = PureWhite
)

val CCAdminDarkColorScheme = darkColorScheme(
    primary = BrandYellow,
    onPrimary = Ink,
    primaryContainer = Color(0xFF574719),
    onPrimaryContainer = Color(0xFFFFF1C5),
    secondary = Color(0xFFE58A78),
    onSecondary = Color(0xFF35130E),
    secondaryContainer = Color(0xFF5A2C24),
    onSecondaryContainer = Color(0xFFFFDAD2),
    background = Color(0xFF151512),
    onBackground = Color(0xFFF1EEE6),
    surface = Color(0xFF201F1B),
    onSurface = Color(0xFFF1EEE6),
    surfaceVariant = Color(0xFF2D2B25),
    onSurfaceVariant = Color(0xFFC5BFB2),
    outline = Color(0xFF575247),
    outlineVariant = Color(0xFF403D35),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)
