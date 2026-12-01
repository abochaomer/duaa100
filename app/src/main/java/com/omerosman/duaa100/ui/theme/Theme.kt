package com.omerosman.duaa100.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.omerosman.duaa100.R

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
)

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

object Palette {
    val Gold = Color(0xFFF6C76B)
    val GoldSoft = Color(0xFFFFE3A6)
    val Quran = Color(0xFFBDF5CF)
    val QuranOrnament = Color(0xFFF6C76B)
    val Text = Color(0xFFFFFFFF)
    val TextDim = Color(0xCCFFFFFF)
    val TextFaint = Color(0x99FFFFFF)
    val Heart = Color(0xFFFF8A9A)
}

private val scheme = darkColorScheme(
    primary = Palette.Gold,
    onPrimary = Color(0xFF2A1E05),
    secondary = Palette.Quran,
    onSecondary = Color(0xFF06301A),
    background = Color(0xFF0E1630),
    onBackground = Color.White,
    surface = Color(0xFF1A2448),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A3560),
    onSurfaceVariant = Palette.TextDim,
    outline = Color(0x66FFFFFF),
)

private fun TextStyle.tj() = copy(fontFamily = Tajawal)

private val base = Typography()
private val typography = Typography(
    displayLarge = base.displayLarge.tj(), displayMedium = base.displayMedium.tj(), displaySmall = base.displaySmall.tj(),
    headlineLarge = base.headlineLarge.tj(), headlineMedium = base.headlineMedium.tj(), headlineSmall = base.headlineSmall.tj(),
    titleLarge = base.titleLarge.tj().copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.tj().copy(fontWeight = FontWeight.Bold),
    titleSmall = base.titleSmall.tj(),
    bodyLarge = base.bodyLarge.tj(), bodyMedium = base.bodyMedium.tj(), bodySmall = base.bodySmall.tj(),
    labelLarge = base.labelLarge.tj(), labelMedium = base.labelMedium.tj(), labelSmall = base.labelSmall.tj(),
)

@Composable
fun DuaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
