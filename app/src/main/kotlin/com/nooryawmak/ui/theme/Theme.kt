package com.nooryawmak.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val QuranicFontFamily = FontFamily.Serif

val EmeraldDeep = Color(0xFF0B3D2E)
val EmeraldMedium = Color(0xFF135E46)
val EmeraldSoft = Color(0xFFE6F1EC)
val IvoryCanvas = Color(0xFFFBF8F1)
val IvorySurface = Color(0xFFFFFFFF)
val SoftGold = Color(0xFFC9A23F)
val SoftGoldBright = Color(0xFFE2BE62)
val SoftGoldLight = Color(0xFFF3E7C4)
val CardBorderLight = Color(0xFFE2DAC7)
val CardBorderDark = Color(0xFF234136)
val MutedTextLight = Color(0xFF556960)
val DarkCanvas = Color(0xFF0A1914)
val DarkSurface = Color(0xFF10231C)
val DarkTextPrimary = Color(0xFFF3EFE6)
val DarkTextMuted = Color(0xFFA9BEB4)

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
    surfaceVariant = Color(0xFFF3EDE0),
    onSurfaceVariant = MutedTextLight,
    outline = CardBorderLight,
    outlineVariant = Color(0xFFEBE4D4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF34B288),
    onPrimary = Color(0xFF06231A),
    primaryContainer = Color(0xFF134836),
    onPrimaryContainer = Color(0xFFD5F2E6),
    secondary = SoftGoldBright,
    onSecondary = Color(0xFF231902),
    secondaryContainer = Color(0xFF3E300B),
    onSecondaryContainer = Color(0xFFF8E7B4),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF19332A),
    onSurfaceVariant = DarkTextMuted,
    outline = CardBorderDark,
    outlineVariant = Color(0xFF1D382E)
)

private val NoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun NoorSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    elevation: Dp = 2.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun NoorYawmakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val scale = fontScale.coerceIn(0.85f, 1.55f)
    val typography = Typography(
        headlineMedium = TextStyle(fontSize = (23 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (33 * scale).sp),
        titleLarge = TextStyle(fontSize = (19 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (28 * scale).sp),
        titleMedium = TextStyle(fontSize = (16 * scale).sp, fontWeight = FontWeight.SemiBold, lineHeight = (25 * scale).sp),
        bodyLarge = TextStyle(fontSize = (16 * scale).sp, lineHeight = (27 * scale).sp),
        bodyMedium = TextStyle(fontSize = (14 * scale).sp, lineHeight = (22 * scale).sp),
        labelMedium = TextStyle(fontSize = (12 * scale).sp, fontWeight = FontWeight.Medium)
    )

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = typography,
        shapes = NoorShapes,
        content = content
    )
}
