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

// لوحة ألوان ليلية بنفسجية + عنبري + نعناعي (مختلفة عن نسخة الويب)
val Gold = Color(0xFFF7C873)          // عنبري
val GoldDeep = Color(0xFFE0A94F)
val Ink = Color(0xFFF6F1E7)
val InkSoft = Color(0xFFB6BAD6)
val InkDim = Color(0xFF8B90B4)
val Emerald = Color(0xFF6EE7C8)       // نعناعي
val Bg = Color(0xFF07081A)
val Bg2 = Color(0xFF0E1030)
val CardBg = Color(0xFF171A38)
val CardBg2 = Color(0xFF1E2247)
val Violet = Color(0xFF8B7BF7)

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
