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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nooryawmak.data.local.prefs.DEFAULT_TAP_SOUND_ID
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.local.prefs.TasbihSkinDefinition
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.drawGemBead(
    center: Offset,
    radius: Float,
    baseColor: Color,
    lightColor: Color,
    darkColor: Color,
    dividerColor: Color,
    isDivider: Boolean,
    isHighlighted: Boolean,
    skinId: String
) {
    // Soft shadow beneath bead
    drawCircle(
        color = Color.Black.copy(alpha = 0.22f),
        radius = radius * 1.05f,
        center = Offset(center.x + radius * 0.14f, center.y + radius * 0.22f)
    )

    if (isHighlighted) {
        drawCircle(
            color = lightColor.copy(alpha = 0.28f),
            radius = radius * 1.48f,
            center = center
        )
    }

    // 3D spherical radial gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.82f),
                lightColor,
                baseColor,
                darkColor
            ),
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = center
    )

    // Subtle material texture details (gold flecks / wood grain / pearl sheen)
    when {
        skinId.contains("wood") || skinId.contains("sandalwood") -> {
            drawArc(
                color = darkColor.copy(alpha = 0.35f),
                startAngle = 15f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.65f, center.y - radius * 0.45f),
                size = Size(radius * 1.3f, radius * 0.9f),
                style = Stroke(width = (radius * 0.14f).coerceAtLeast(1f))
            )
        }
        skinId.contains("lapis") || skinId.contains("kiswa") || skinId.contains("obsidian") -> {
            drawCircle(
                color = dividerColor.copy(alpha = 0.72f),
                radius = radius * 0.14f,
                center = Offset(center.x + radius * 0.28f, center.y + radius * 0.18f)
            )
        }
    }

    // Metallic spacer collar ring on divider beads
    if (isDivider) {
        drawCircle(
            color = dividerColor.copy(alpha = 0.92f),
            radius = radius,
            center = center,
            style = Stroke(width = (radius * 0.22f).coerceAtLeast(1.4f))
        )
    }

    // Specular glossy hotspot
    drawCircle(
        color = Color.White.copy(alpha = 0.78f),
        radius = radius * 0.24f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
    )
}

@Composable
fun TasbihSkinPreviewCanvas(
    skin: TasbihSkinDefinition,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = skin.medallionBg,
        border = BorderStroke(1.2.dp, skin.dividerColor.copy(alpha = 0.5f))
    ) {
        Canvas(modifier = Modifier.padding(6.dp)) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f
            val radius = size.minDimension * 0.35f

            // Ambient tint behind beads
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(skin.beadActive.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius * 1.45f
                ),
                radius = radius * 1.45f,
                center = Offset(cx, cy)
            )

            // Braided cord circle
            drawCircle(
                color = skin.cordColor.copy(alpha = 0.75f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = size.minDimension * 0.028f)
            )

            // Multi-strand top silk tassel & elongated Imam bead
            val topY = cy - radius
            val imamCenterY = topY - size.minDimension * 0.08f
            for (strand in -2..2) {
                drawLine(
                    color = skin.tasselColor.copy(alpha = if (strand == 0) 1f else 0.75f),
                    start = Offset(cx + strand * 1.1f, imamCenterY - size.minDimension * 0.06f),
                    end = Offset(cx + strand * 2.4f, size.minDimension * 0.04f),
                    strokeWidth = size.minDimension * 0.022f,
                    cap = StrokeCap.Round
                )
            }
            drawGemBead(
                center = Offset(cx, imamCenterY),
                radius = size.minDimension * 0.088f,
                baseColor = skin.imamColor,
                lightColor = skin.beadLight,
                darkColor = skin.beadDark,
                dividerColor = skin.dividerColor,
                isDivider = true,
                isHighlighted = false,
                skinId = skin.id
            )

            val count = 12
            val beadR = size.minDimension * 0.084f
            for (i in 1 until count) {
                val angle = -PI / 2.0 + (2.0 * PI * i) / count
                val bx = cx + (radius * cos(angle)).toFloat()
                val by = cy + (radius * sin(angle)).toFloat()
                val isDiv = i == 4 || i == 8
                val isActive = i <= 4
                drawGemBead(
                    center = Offset(bx, by),
                    radius = if (isDiv) beadR * 1.15f else beadR,
                    baseColor = if (isActive) skin.beadActive else if (isDiv) skin.dividerColor else skin.beadBase,
                    lightColor = skin.beadLight,
                    darkColor = skin.beadDark,
                    dividerColor = skin.dividerColor,
                    isDivider = isDiv,
                    isHighlighted = i == 4,
                    skinId = skin.id
                )
            }
        }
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
    onOpenSkinsStore: () -> Unit,
    equippedTapSoundId: String = DEFAULT_TAP_SOUND_ID,
    onToggleMuteTapSound: () -> Unit = {},
    onOpenTapSoundsStore: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val skin = NoorSkinsCatalog.getTasbihSkin(equippedSkinId)
    val tapSoundProfile = NoorSkinsCatalog.getTapSoundProfile(equippedTapSoundId)
    val isTapMuted = tapSoundProfile.id == "tap_silent"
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
        borderColor = skin.dividerColor.copy(alpha = 0.6f),
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Text("المتجر")
                }
            }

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

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleMuteTapSound() }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isTapMuted) Icons.AutoMirrored.Rounded.VolumeOff
                            else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "صوت نقرة التسبيح",
                            tint = if (isTapMuted) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isTapMuted) "صوت التسبيح مكتوم (اضغط للتشغيل)"
                            else "الصوت: ${tapSoundProfile.nameAr}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(onClick = onOpenTapSoundsStore) {
                        Text("أصوات التسبيح", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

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

            // Interactive 3D Sculpted Rosary Bead Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(286.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTapBead()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(286.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.53f
                        val outerArcR = size.minDimension * 0.44f
                        val ringR = size.minDimension * 0.36f

                        // Outer progress ring track
                        drawArc(
                            color = skin.cordColor.copy(alpha = 0.22f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(cx - outerArcR, cy - outerArcR),
                            size = Size(outerArcR * 2f, outerArcR * 2f),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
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

                        // Rosary double cord
                        drawCircle(
                            color = skin.cordColor.copy(alpha = 0.85f),
                            radius = ringR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.6.dp.toPx())
                        )

                        // Sculpted Imam Bead (Shahid) + Gold Cuff + Layered Silk Tassel
                        val imamY = cy - ringR - 17.dp.toPx()
                        drawLine(
                            color = skin.cordColor,
                            start = Offset(cx, cy - ringR),
                            end = Offset(cx, imamY + 7.dp.toPx()),
                            strokeWidth = 3.2.dp.toPx()
                        )
                        for (s in -3..3) {
                            drawLine(
                                color = skin.tasselColor.copy(alpha = if (s == 0) 1f else 0.72f),
                                start = Offset(cx + s * 1.2.dp.toPx(), imamY - 9.dp.toPx()),
                                end = Offset(cx + s * 2.6.dp.toPx(), imamY - 23.dp.toPx()),
                                strokeWidth = (if (s == 0) 3.4f else 2.1f).dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        // Metallic cuff ring above Imam bead
                        drawCircle(
                            color = skin.dividerColor,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, imamY - 10.dp.toPx())
                        )
                        drawGemBead(
                            center = Offset(cx, imamY),
                            radius = 10.dp.toPx(),
                            baseColor = skin.imamColor,
                            lightColor = skin.beadLight,
                            darkColor = skin.beadDark,
                            dividerColor = skin.dividerColor,
                            isDivider = true,
                            isHighlighted = false,
                            skinId = skin.id
                        )

                        // 33 3D Gemstone / Wood Beads
                        val totalBeads = 33
                        for (i in 0 until totalBeads) {
                            val angle = -PI / 2.0 + (2.0 * PI * i) / totalBeads
                            val bx = cx + (ringR * cos(angle)).toFloat()
                            val by = cy + (ringR * sin(angle)).toFloat()
                            val isDivider = i == 11 || i == 22
                            val isCurrentHead = activeBeadIndex > 0 && i == activeBeadIndex - 1
                            val isCounted = i < activeBeadIndex
                            val beadRadius = when {
                                isCurrentHead -> 9.6.dp.toPx()
                                isDivider -> 8.4.dp.toPx()
                                else -> 7.0.dp.toPx()
                            }
                            val baseColor = when {
                                isCurrentHead -> skin.beadActive
                                isCounted -> skin.beadLight
                                isDivider -> skin.dividerColor
                                else -> skin.beadBase
                            }
                            drawGemBead(
                                center = Offset(bx, by),
                                radius = beadRadius,
                                baseColor = baseColor,
                                lightColor = skin.beadLight,
                                darkColor = skin.beadDark,
                                dividerColor = skin.dividerColor,
                                isDivider = isDivider,
                                isHighlighted = isCurrentHead,
                                skinId = skin.id
                            )
                        }

                        // Decorative 12-petal bezel ring framing center medallion
                        val bezelR = 65.dp.toPx()
                        for (p in 0 until 12) {
                            val a = p * PI / 6.0
                            drawCircle(
                                color = skin.dividerColor.copy(alpha = 0.72f),
                                radius = 3.2.dp.toPx(),
                                center = Offset(cx + (bezelR * cos(a)).toFloat(), cy + (bezelR * sin(a)).toFloat())
                            )
                        }
                    }

                    // Center Interactive Medallion
                    Surface(
                        shape = CircleShape,
                        color = skin.medallionBg,
                        border = BorderStroke(2.6.dp, skin.dividerColor),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .size(124.dp)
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
