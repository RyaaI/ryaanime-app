package com.ryaanime.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TempestAbyss = Color(0xFF0A0F1C)
val TempestSurface = Color(0xFF131B2E)
val TempestCard = Color(0xFF1A2540)
val RimuruSlimeCyan = Color(0xFF29C5F6)
val JuraForestGreen = Color(0xFF22C55E)
val OctagramGold = Color(0xFFFBBF24)
val MilimCrimson = Color(0xFFF43F5E)
val VeldoraStormViolet = Color(0xFF8B5CF6)
val TempestTextPrimary = Color(0xFFF8FAFC)
val TempestTextSecondary = Color(0xFF94A3B8)

private val TempestDarkScheme: ColorScheme = darkColorScheme(
    primary = RimuruSlimeCyan,
    onPrimary = Color(0xFF04131C),
    primaryContainer = Color(0xFF0E3A52),
    onPrimaryContainer = Color(0xFFD6F3FF),
    secondary = OctagramGold,
    onSecondary = Color(0xFF1F1600),
    tertiary = MilimCrimson,
    background = TempestAbyss,
    onBackground = TempestTextPrimary,
    surface = TempestSurface,
    onSurface = TempestTextPrimary,
    surfaceVariant = TempestCard,
    onSurfaceVariant = TempestTextSecondary
)

@Composable
fun TempestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TempestDarkScheme,
        content = content
    )
}
