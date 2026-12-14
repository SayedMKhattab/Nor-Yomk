package com.nooryawmak.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldDeep = Color(0xFF0B3D2E)
val EmeraldMedium = Color(0xFF135E46)
val EmeraldSoft = Color(0xFFE6F1EC)
val IvoryCanvas = Color(0xFFFBF8F1)
val IvorySurface = Color(0xFFFFFFFF)
val SoftGold = Color(0xFFC9A23F)
val SoftGoldLight = Color(0xFFF3E7C4)
val DarkCanvas = Color(0xFF0A1914)
val DarkSurface = Color(0xFF12261F)
val DarkTextPrimary = Color(0xFFF3EFE6)
val DarkTextMuted = Color(0xFFB5C4BD)

private val LightColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = SoftGold,
    onSecondary = Color(0xFF1D1604),
    secondaryContainer = SoftGoldLight,
    onSecondaryContainer = Color(0xFF3A2B04),
    background = IvoryCanvas,
    onBackground = Color(0xFF14241E),
    surface = IvorySurface,
    onSurface = Color(0xFF14241E),
    surfaceVariant = Color(0xFFF2ECE0),
    onSurfaceVariant = Color(0xFF4A5B53),
    outline = Color(0xFFDCD5C5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4DB893),
    onPrimary = Color(0xFF06231A),
    primaryContainer = Color(0xFF134836),
    onPrimaryContainer = Color(0xFFD5F2E6),
    secondary = Color(0xFFE2BE62),
    onSecondary = Color(0xFF231902),
    secondaryContainer = Color(0xFF3E300B),
    onSecondaryContainer = Color(0xFFF8E7B4),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF19332A),
    onSurfaceVariant = DarkTextMuted,
    outline = Color(0xFF294A3E)
)

@Composable
fun NoorYawmakTheme(
    darkTheme: Boolean,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val scale = fontScale.coerceIn(0.85f, 1.55f)
    val typography = Typography(
        headlineMedium = TextStyle(fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (34 * scale).sp),
        titleLarge = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (28 * scale).sp),
        titleMedium = TextStyle(fontSize = (17 * scale).sp, fontWeight = FontWeight.SemiBold, lineHeight = (25 * scale).sp),
        bodyLarge = TextStyle(fontSize = (16 * scale).sp, lineHeight = (27 * scale).sp),
        bodyMedium = TextStyle(fontSize = (14 * scale).sp, lineHeight = (22 * scale).sp),
        labelMedium = TextStyle(fontSize = (12 * scale).sp, fontWeight = FontWeight.Medium)
    )

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = typography,
        content = content
    )
}
