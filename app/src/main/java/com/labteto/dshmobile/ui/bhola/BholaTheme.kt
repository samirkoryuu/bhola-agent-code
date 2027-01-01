package com.labteto.dshmobile.ui.bhola

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BholaColors {
    val Background = Color(0xFF0E1116)
    val Card = Color(0xFF161B22)
    val Border = Color(0xFF262D38)
    val Cyan = Color(0xFF22D3EE)
    val Amber = Color(0xFFF59E0B)
    val TextPrimary = Color(0xFFE6EDF3)
    val TextMuted = Color(0xFF8B949E)
}

private val BholaDarkColorScheme = darkColorScheme(
    primary = BholaColors.Cyan,
    onPrimary = BholaColors.Background,
    secondary = BholaColors.Amber,
    onSecondary = BholaColors.Background,
    background = BholaColors.Background,
    onBackground = BholaColors.TextPrimary,
    surface = BholaColors.Card,
    onSurface = BholaColors.TextPrimary,
    surfaceVariant = BholaColors.Card,
    onSurfaceVariant = BholaColors.TextMuted,
    outline = BholaColors.Border,
)

@Composable
fun BholaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BholaDarkColorScheme,
        content = content,
    )
}
