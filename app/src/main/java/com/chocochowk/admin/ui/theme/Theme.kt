package com.chocochowk.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BrandYellow = Color(0xFFF4C542)
private val BrandYellowSoft = Color(0xFFFFEDB5)
private val BrandRed = Color(0xFFC84739)
private val BrandRedSoft = Color(0xFFF8DDD7)
private val WarmBackground = Color(0xFFFFF9ED)
private val PureWhite = Color(0xFFFFFFFF)
private val Ink = Color(0xFF251F1A)
private val MutedInk = Color(0xFF756C61)
private val SoftOutline = Color(0xFFE9DFCF)

private val CCAdminColorScheme = lightColorScheme(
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
    surfaceVariant = PureWhite,
    onSurfaceVariant = MutedInk,
    outline = SoftOutline
)

private val CCAdminTypography = Typography()

@Composable
fun CCAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CCAdminColorScheme,
        typography = CCAdminTypography,
        content = content
    )
}
