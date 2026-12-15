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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nooryawmak.data.local.prefs.DEFAULT_PAGE_SKIN_ID
import com.nooryawmak.data.local.prefs.PageCoverSkinDefinition

@Composable
fun PageCoverFrame(
    skin: PageCoverSkinDefinition,
    isDarkTheme: Boolean,
    onOpenPageSkins: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val canvasColor = if (isDarkTheme) skin.canvasDark else skin.canvasLight
    val borderColor = if (isDarkTheme) skin.borderDark else skin.borderLight
    val accentColor = if (isDarkTheme) skin.accentDark else skin.accentLight
    val headerBg = if (isDarkTheme) skin.headerBgDark else skin.headerBgLight
    val isCustom = skin.id != DEFAULT_PAGE_SKIN_ID

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor)
            .padding(horizontal = if (isCustom) 6.dp else 0.dp, vertical = if (isCustom) 4.dp else 0.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(if (isCustom) 22.dp else 0.dp),
            color = canvasColor,
            border = if (isCustom) BorderStroke(1.5.dp, borderColor.copy(alpha = 0.72f)) else null
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Ornamental Islamic corner flourishes when a custom page skin is active
                if (isCustom) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val inset = 10.dp.toPx()
                        val cornerLen = 22.dp.toPx()
                        val w = size.width
                        val h = size.height
                        val stroke = Stroke(width = 1.6.dp.toPx())
                        val flourishColor = borderColor.copy(alpha = 0.55f)

                        // Inner hairline frame
                        drawRect(
                            color = borderColor.copy(alpha = 0.25f),
                            topLeft = Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(w - inset * 2, h - inset * 2),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Top-left & Top-right & Bottom-left & Bottom-right brackets
                        val corners = listOf(
                            Triple(Offset(inset, inset), 1f, 1f),
                            Triple(Offset(w - inset, inset), -1f, 1f),
                            Triple(Offset(inset, h - inset), 1f, -1f),
                            Triple(Offset(w - inset, h - inset), -1f, -1f)
                        )
                        corners.forEach { (origin, sx, sy) ->
                            val path = Path().apply {
                                moveTo(origin.x + sx * cornerLen, origin.y)
                                lineTo(origin.x, origin.y)
                                lineTo(origin.x, origin.y + sy * cornerLen)
                            }
                            drawPath(path, color = flourishColor, style = stroke)
                            drawCircle(
                                color = accentColor.copy(alpha = 0.65f),
                                radius = 3.dp.toPx(),
                                center = Offset(origin.x + sx * 6.dp.toPx(), origin.y + sy * 6.dp.toPx())
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    if (isCustom) {
                        Surface(
                            onClick = onOpenPageSkins,
                            color = headerBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 5.dp),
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
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(canvasColor)
            .padding(5.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(10.dp),
            color = mushafPaper,
            border = BorderStroke(1.8.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = skin.editionAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor.copy(alpha = 0.45f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(borderColor.copy(alpha = 0.45f))
                        )
                    }
                }
            }
        }
    }
}
