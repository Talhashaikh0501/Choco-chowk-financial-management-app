package com.chocochowk.admin.ui.theme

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
