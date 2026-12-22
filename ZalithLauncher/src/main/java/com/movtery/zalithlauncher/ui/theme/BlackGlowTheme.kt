package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Siyah zeminli, kenarları hafif saydam parlak beyaz tema.
 * [ENABLED] false yapılırsa eski renk temaları (Embermire vb.) aynen çalışmaya devam eder.
 */
object BlackGlowTheme {
    const val ENABLED: Boolean = true

    /** Kenarlık rengi: hafif saydam beyaz */
    val EdgeColor: Color = Color.White.copy(alpha = 0.32f)

    /** Kartlar ve paneller için varsayılan kenarlık */
    val EdgeBorder: BorderStroke = BorderStroke(1.dp, EdgeColor)

    /** İkonların ve ışımanın temel rengi */
    val GlowColor: Color = Color.White
}

val BlackGlowColorScheme: ColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1A1A1A),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFE6E6E6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF141414),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFBDBDBD),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF141414),
    onTertiaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFE6E6E6),
    outline = Color.White.copy(alpha = 0.45f),
    outlineVariant = Color.White.copy(alpha = 0.20f),
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF0D0D0D),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF050505),
    surfaceContainer = Color.Black,
    surfaceContainerHigh = Color(0xFF111111),
    surfaceContainerHighest = Color(0xFF181818),
)
