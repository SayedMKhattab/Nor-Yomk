package com.nooryawmak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nooryawmak.data.local.prefs.DEFAULT_PAGE_SKIN_ID
import com.nooryawmak.data.local.prefs.PageCoverSkinDefinition
import com.nooryawmak.data.local.prefs.PagePatternStyle
import com.nooryawmak.ui.theme.QuranicFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.drawCornerOrnament(
    origin: Offset,
    sx: Float,
    sy: Float,
    pattern: PagePatternStyle,
    borderColor: Color,
    accentColor: Color,
    cornerLen: Float
) {
    val lineStroke = Stroke(width = 1.6.dp.toPx())
    val fineStroke = Stroke(width = 1.dp.toPx())
    val primary = borderColor.copy(alpha = 0.78f)
    val jewel = accentColor.copy(alpha = 0.85f)

    // Stepped outer corner bracket
    val bracket = Path().apply {
        moveTo(origin.x + sx * cornerLen, origin.y)
        lineTo(origin.x, origin.y)
        lineTo(origin.x, origin.y + sy * cornerLen)
    }
    drawPath(bracket, color = primary, style = lineStroke)

    val center = Offset(origin.x + sx * cornerLen * 0.44f, origin.y + sy * cornerLen * 0.44f)
    val r = cornerLen * 0.34f

    when (pattern) {
        PagePatternStyle.MADINAH, PagePatternStyle.KISWA, PagePatternStyle.SAFFRON -> {
            // Rub al-Hizb 8-pointed interlocking star rosette
            val r1 = Size(r * 1.15f, r * 1.15f)
            drawRect(
                color = jewel.copy(alpha = 0.22f),
                topLeft = Offset(center.x - r1.width / 2f, center.y - r1.height / 2f),
                size = r1
            )
            drawRect(
                color = jewel,
                topLeft = Offset(center.x - r1.width / 2f, center.y - r1.height / 2f),
                size = r1,
                style = fineStroke
            )
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = primary,
                    topLeft = Offset(center.x - r1.width / 2f, center.y - r1.height / 2f),
                    size = r1,
                    style = fineStroke
                )
            }
            drawCircle(color = jewel, radius = r * 0.22f, center = center)
        }
        PagePatternStyle.ANDALUS, PagePatternStyle.ZELLIGE, PagePatternStyle.SAMARKAND -> {
            // Maghrebi Zellige diamond + stepped corner filigree
            val diamond = Path().apply {
                moveTo(center.x, center.y - r * 0.85f)
                lineTo(center.x + r * 0.85f, center.y)
                lineTo(center.x, center.y + r * 0.85f)
                lineTo(center.x - r * 0.85f, center.y)
                close()
            }
            drawPath(diamond, color = jewel.copy(alpha = 0.22f))
            drawPath(diamond, color = jewel, style = fineStroke)
            drawCircle(color = primary, radius = r * 0.26f, center = center)
            drawCircle(
                color = jewel,
                radius = 2.dp.toPx(),
                center = Offset(origin.x + sx * cornerLen * 0.92f, origin.y + sy * 4.dp.toPx())
            )
            drawCircle(
                color = jewel,
                radius = 2.dp.toPx(),
                center = Offset(origin.x + sx * 4.dp.toPx(), origin.y + sy * cornerLen * 0.92f)
            )
        }
        PagePatternStyle.OTTOMAN, PagePatternStyle.DAMASCUS -> {
            // Ottoman tulip / palmette petal fan
            val fan = Path().apply {
                moveTo(origin.x + sx * 3.dp.toPx(), origin.y + sy * 3.dp.toPx())
                quadraticTo(
                    origin.x + sx * cornerLen * 0.72f,
                    origin.y + sy * 4.dp.toPx(),
                    origin.x + sx * cornerLen * 0.6f,
                    origin.y + sy * cornerLen * 0.6f
                )
                quadraticTo(
                    origin.x + sx * 4.dp.toPx(),
                    origin.y + sy * cornerLen * 0.72f,
                    origin.x + sx * 3.dp.toPx(),
                    origin.y + sy * 3.dp.toPx()
                )
            }
            drawPath(fan, color = jewel.copy(alpha = 0.22f))
            drawPath(fan, color = jewel, style = fineStroke)
            drawCircle(color = primary, radius = r * 0.24f, center = center)
        }
        PagePatternStyle.QUDS, PagePatternStyle.NIGHT, PagePatternStyle.PEARL, PagePatternStyle.CLASSIC -> {
            // Scalloped octagonal dome medallion
            val octagon = Path()
            for (k in 0 until 8) {
                val a = k * PI / 4.0
                val px = center.x + (r * 0.72f * cos(a)).toFloat()
                val py = center.y + (r * 0.72f * sin(a)).toFloat()
                if (k == 0) octagon.moveTo(px, py) else octagon.lineTo(px, py)
            }
            octagon.close()
            drawPath(octagon, color = jewel.copy(alpha = 0.18f))
            drawPath(octagon, color = primary, style = fineStroke)
            drawCircle(color = jewel, radius = r * 0.22f, center = center)
        }
    }
}

@Composable
fun MushafOrnamentOverlay(
    skin: PageCoverSkinDefinition,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    insetDp: Float = 8f,
    cornerSizeDp: Float = 26f
) {
    val borderColor = if (isDarkTheme) skin.borderDark else skin.borderLight
    val accentColor = if (isDarkTheme) skin.accentDark else skin.accentLight

    Canvas(modifier = modifier) {
        val inset = insetDp.dp.toPx()
        val innerInset = inset + 4.dp.toPx()
        val cornerLen = cornerSizeDp.dp.toPx()
        val w = size.width
        val h = size.height
        if (w <= innerInset * 2 || h <= innerInset * 2) return@Canvas

        // Outer luminous frame
        drawRoundRect(
            color = borderColor.copy(alpha = 0.52f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Inner fine golden/accent hairline
        drawRoundRect(
            color = accentColor.copy(alpha = 0.28f),
            topLeft = Offset(innerInset, innerInset),
            size = Size(w - innerInset * 2f, h - innerInset * 2f),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 0.9.dp.toPx())
        )

        // Subtle mid-edge jewel beads along left/right/top/bottom rails
        val railBeadR = 2.dp.toPx()
        drawCircle(color = accentColor.copy(alpha = 0.45f), radius = railBeadR, center = Offset(w / 2f, inset))
        drawCircle(color = accentColor.copy(alpha = 0.45f), radius = railBeadR, center = Offset(w / 2f, h - inset))
        drawCircle(color = accentColor.copy(alpha = 0.45f), radius = railBeadR, center = Offset(inset, h / 2f))
        drawCircle(color = accentColor.copy(alpha = 0.45f), radius = railBeadR, center = Offset(w - inset, h / 2f))

        val corners = listOf(
            Triple(Offset(innerInset, innerInset), 1f, 1f),
            Triple(Offset(w - innerInset, innerInset), -1f, 1f),
            Triple(Offset(innerInset, h - innerInset), 1f, -1f),
            Triple(Offset(w - innerInset, h - innerInset), -1f, -1f)
        )
        corners.forEach { (origin, sx, sy) ->
            drawCornerOrnament(
                origin = origin,
                sx = sx,
                sy = sy,
                pattern = skin.pattern,
                borderColor = borderColor,
                accentColor = accentColor,
                cornerLen = cornerLen
            )
        }
    }
}

@Composable
fun PageCoverFrame(
    skin: PageCoverSkinDefinition,
    isDarkTheme: Boolean,
    onOpenPageSkins: () -> Unit,
    modifier: Modifier = Modifier,
    frameVisible: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val canvasColor = if (isDarkTheme) skin.canvasDark else skin.canvasLight
    val borderColor = if (isDarkTheme) skin.borderDark else skin.borderLight
    val accentColor = if (isDarkTheme) skin.accentDark else skin.accentLight
    val headerBg = if (isDarkTheme) skin.headerBgDark else skin.headerBgLight
    val isCustom = skin.id != DEFAULT_PAGE_SKIN_ID
    val showVisualFrame = frameVisible && isCustom

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (frameVisible) Modifier.background(canvasColor) else Modifier)
            .padding(
                horizontal = if (showVisualFrame) 6.dp else 0.dp,
                vertical = if (showVisualFrame) 4.dp else 0.dp
            )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = if (showVisualFrame) RoundedCornerShape(22.dp) else RectangleShape,
            color = if (frameVisible) canvasColor else Color.Transparent,
            border = if (showVisualFrame) BorderStroke(1.8.dp, borderColor.copy(alpha = 0.78f)) else null
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (showVisualFrame) {
                    MushafOrnamentOverlay(
                        skin = skin,
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.fillMaxSize(),
                        insetDp = 7f,
                        cornerSizeDp = 24f
                    )
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    if (showVisualFrame) {
                        Surface(
                            onClick = onOpenPageSkins,
                            color = headerBg.copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "غلاف الصفحة: ${skin.nameAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تغيير الغلاف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun PageSkinPreviewBox(
    skin: PageCoverSkinDefinition,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val canvasColor = if (isDarkTheme) skin.canvasDark else skin.canvasLight
    val borderColor = if (isDarkTheme) skin.borderDark else skin.borderLight
    val accentColor = if (isDarkTheme) skin.accentDark else skin.accentLight
    val headerBg = if (isDarkTheme) skin.headerBgDark else skin.headerBgLight
    val mushafPaper = if (isDarkTheme) skin.mushafPaperDark else skin.mushafPaperLight

    Box(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(canvasColor, headerBg.copy(alpha = 0.9f), canvasColor)
                )
            )
            .padding(6.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(14.dp),
            color = mushafPaper,
            border = BorderStroke(1.8.dp, borderColor.copy(alpha = 0.85f)),
            shadowElevation = 2.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                MushafOrnamentOverlay(
                    skin = skin,
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.fillMaxSize(),
                    insetDp = 5f,
                    cornerSizeDp = 18f
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = headerBg,
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = skin.editionAr,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = QuranicFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(0.75f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor.copy(alpha = 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.35f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(borderColor.copy(alpha = 0.7f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }
    }
}
