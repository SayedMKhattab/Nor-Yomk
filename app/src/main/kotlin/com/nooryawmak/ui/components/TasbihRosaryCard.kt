package com.nooryawmak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.local.prefs.TasbihSkinDefinition
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbihSkinPreviewCanvas(
    skin: TasbihSkinDefinition,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.36f
        drawCircle(
            color = skin.cordColor.copy(alpha = 0.7f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = size.minDimension * 0.025f)
        )
        val count = 11
        val beadR = size.minDimension * 0.09f
        for (i in 0 until count) {
            val angle = -PI / 2.0 + (2.0 * PI * i) / count
            val bx = cx + (radius * cos(angle)).toFloat()
            val by = cy + (radius * sin(angle)).toFloat()
            val isImam = i == 0
            val r = if (isImam) beadR * 1.28f else beadR
            val base = if (isImam) skin.imamColor else if (i % 4 == 0) skin.dividerColor else skin.beadBase
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(skin.beadLight.copy(alpha = 0.9f), base, skin.beadDark),
                    center = Offset(bx - r * 0.3f, by - r * 0.3f),
                    radius = r * 1.35f
                ),
                radius = r,
                center = Offset(bx, by)
            )
        }
        // Small tassel drop from Imam bead at top
        drawLine(
            color = skin.tasselColor,
            start = Offset(cx, cy - radius - beadR),
            end = Offset(cx, cy - radius - beadR * 2.2f),
            strokeWidth = size.minDimension * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun TasbihRosaryCard(
    mode: Int,
    currentCount: Int,
    rounds33: Int,
    rounds99: Int,
    totalTaps: Long,
    activePhraseId: String,
    equippedSkinId: String,
    unlockedSkinIds: List<String>,
    onTapBead: () -> Unit,
    onChangeMode: (Int) -> Unit,
    onChangePhrase: (String) -> Unit,
    onResetCurrent: () -> Unit,
    onEquipSkin: (String) -> Unit,
    onOpenSkinsStore: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val skin = NoorSkinsCatalog.getTasbihSkin(equippedSkinId)
    val activePhrase = NoorSkinsCatalog.tasbihPhrases.firstOrNull { it.id == activePhraseId }
        ?: NoorSkinsCatalog.tasbihPhrases.first()
    val target = if (mode == 99) 99 else 33
    val safeCurrent = currentCount.coerceIn(0, target - 1)
    val activeBeadIndex = safeCurrent % 33
    val cycleProgress = safeCurrent.toFloat() / target.toFloat()
    val ownedSkins = NoorSkinsCatalog.tasbihSkins.filter {
        unlockedSkinIds.contains(it.id) || it.costPoints == 0
    }

    NoorSurfaceCard(
        borderColor = skin.dividerColor.copy(alpha = 0.55f),
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header + Store Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "السبحة الإلكترونية التفاعلية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "المظهر الحالي: ${skin.nameAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(onClick = onOpenSkinsStore) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("الأسكنات")
                }
            }

            // 33 / 99 Mode Toggle Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = mode == 33,
                    onClick = { onChangeMode(33) },
                    label = { Text("سبحة 33 (ثم يعود لصفر)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == 99,
                    onClick = { onChangeMode(99) },
                    label = { Text("سبحة 99 (ثم يعود لصفر)") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Phrase selector strip
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoorSkinsCatalog.tasbihPhrases.forEach { phrase ->
                    FilterChip(
                        selected = phrase.id == activePhrase.id,
                        onClick = { onChangePhrase(phrase.id) },
                        label = { Text(phrase.textAr, maxLines = 1) }
                    )
                }
            }

            // Phrase Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = activePhrase.textAr,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = QuranicFontFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = activePhrase.virtueAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Interactive Rosary Bead Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(276.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTapBead()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(276.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerArcR = size.minDimension * 0.46f
                        val ringR = size.minDimension * 0.37f

                        // Outer progress ring track
                        drawArc(
                            color = skin.cordColor.copy(alpha = 0.25f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(cx - outerArcR, cy - outerArcR),
                            size = Size(outerArcR * 2f, outerArcR * 2f),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Outer progress fill
                        if (cycleProgress > 0f) {
                            drawArc(
                                color = skin.beadActive,
                                startAngle = -90f,
                                sweepAngle = 360f * cycleProgress,
                                useCenter = false,
                                topLeft = Offset(cx - outerArcR, cy - outerArcR),
                                size = Size(outerArcR * 2f, outerArcR * 2f),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Rosary cord circle
                        drawCircle(
                            color = skin.cordColor.copy(alpha = 0.85f),
                            radius = ringR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5.dp.toPx())
                        )

                        // Top Imam bead & braided tassel
                        val imamY = cy - ringR - 20.dp.toPx()
                        drawLine(
                            color = skin.cordColor,
                            start = Offset(cx, cy - ringR),
                            end = Offset(cx, imamY + 6.dp.toPx()),
                            strokeWidth = 3.dp.toPx()
                        )
                        drawLine(
                            color = skin.tasselColor,
                            start = Offset(cx, imamY - 7.dp.toPx()),
                            end = Offset(cx, imamY - 19.dp.toPx()),
                            strokeWidth = 5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = skin.tasselColor.copy(alpha = 0.78f),
                            start = Offset(cx - 4.dp.toPx(), imamY - 10.dp.toPx()),
                            end = Offset(cx - 7.dp.toPx(), imamY - 19.dp.toPx()),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = skin.tasselColor.copy(alpha = 0.78f),
                            start = Offset(cx + 4.dp.toPx(), imamY - 10.dp.toPx()),
                            end = Offset(cx + 7.dp.toPx(), imamY - 19.dp.toPx()),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(skin.beadLight, skin.imamColor, skin.beadDark),
                                center = Offset(cx - 3.dp.toPx(), imamY - 3.dp.toPx()),
                                radius = 14.dp.toPx()
                            ),
                            radius = 9.dp.toPx(),
                            center = Offset(cx, imamY)
                        )

                        // 33 sculpted beads around the circle
                        val totalBeads = 33
                        for (i in 0 until totalBeads) {
                            val angle = -PI / 2.0 + (2.0 * PI * i) / totalBeads
                            val bx = cx + (ringR * cos(angle)).toFloat()
                            val by = cy + (ringR * sin(angle)).toFloat()
                            val isDivider = i == 11 || i == 22
                            val isCurrentHead = activeBeadIndex > 0 && i == activeBeadIndex - 1
                            val isCounted = i < activeBeadIndex
                            val beadRadius = when {
                                isCurrentHead -> 9.2.dp.toPx()
                                isDivider -> 8.0.dp.toPx()
                                else -> 6.8.dp.toPx()
                            }
                            val baseColor = when {
                                isCurrentHead -> skin.beadActive
                                isCounted -> skin.beadLight
                                isDivider -> skin.dividerColor
                                else -> skin.beadBase
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isCurrentHead) 0.85f else 0.45f),
                                        baseColor,
                                        skin.beadDark
                                    ),
                                    center = Offset(bx - beadRadius * 0.32f, by - beadRadius * 0.32f),
                                    radius = beadRadius * 1.45f
                                ),
                                radius = beadRadius,
                                center = Offset(bx, by)
                            )
                        }
                    }

                    // Center Interactive Medallion
                    Surface(
                        shape = CircleShape,
                        color = skin.medallionBg,
                        border = BorderStroke(2.5.dp, skin.dividerColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(126.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$safeCurrent",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = skin.medallionText
                            )
                            Text(
                                text = "من $target",
                                style = MaterialTheme.typography.labelLarge,
                                color = skin.medallionText.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اضغط للتسبيح",
                                style = MaterialTheme.typography.labelSmall,
                                color = skin.imamColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Round Completion Counters (33 & 99 cycles + Total)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TasbihStatTile(
                    label = "مرات إتمام 99",
                    value = "$rounds99",
                    highlighted = mode == 99,
                    accent = skin.imamColor,
                    modifier = Modifier.weight(1f)
                )
                TasbihStatTile(
                    label = "مرات إتمام 33",
                    value = "$rounds33",
                    highlighted = mode == 33,
                    accent = skin.imamColor,
                    modifier = Modifier.weight(1f)
                )
                TasbihStatTile(
                    label = "إجمالي التسبيحات",
                    value = "$totalTaps",
                    highlighted = false,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Primary Tap & Reset Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onResetCurrent) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تصفير")
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTapBead()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = skin.beadBase,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "سبّح الآن ($safeCurrent / $target)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Quick Switcher for Owned Tasbih Skins
            if (ownedSkins.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "سبحاتك المملوكة (${ownedSkins.size}):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ownedSkins.forEach { owned ->
                            val selected = owned.id == skin.id
                            Surface(
                                onClick = { onEquipSkin(owned.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(owned.beadBase)
                                    )
                                    Text(
                                        text = owned.nameAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihStatTile(
    label: String,
    value: String,
    highlighted: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(
            1.dp,
            if (highlighted) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlighted) accent else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
