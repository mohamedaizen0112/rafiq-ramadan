package com.rafiq.ramadan.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.rafiq.ramadan.R

val Gold = Color(0xFFE3C37A)
val GoldDeep = Color(0xFFC9A44F)
val Bg = Color(0xFF04120D)
val Bg2 = Color(0xFF071C15)
val Ink = Color(0xFFF3ECDC)
val InkSoft = Color(0xFFB9C8BF)
val InkDim = Color(0xFF8FA199)
val Emerald = Color(0xFF12A37A)
val CardBg = Color(0xFF0B261C)
val CardBg2 = Color(0xFF0E3326)

val Amiri = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

private val scheme = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF1B1206),
    secondary = Emerald,
    onSecondary = Color(0xFF04120D),
    background = Bg,
    onBackground = Ink,
    surface = CardBg,
    onSurface = Ink,
    surfaceVariant = CardBg2,
    onSurfaceVariant = InkSoft
)

@Composable
fun RafiqTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}
