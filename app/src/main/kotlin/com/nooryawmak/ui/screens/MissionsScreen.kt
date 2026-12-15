package com.nooryawmak.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.local.prefs.MissionKind
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.local.prefs.SunnahChallengeState
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.prayer.SunnahChallengeEvaluator
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.SunnahChallengeCard
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldLight
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private fun formatPoints(value: Int): String = NumberFormat.getNumberInstance(Locale.US).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionsScreen(
    viewModel: NoorViewModel,
    onOpenQuran: () -> Unit,
    onOpenStore: () -> Unit = {},
    onOpenMorningEveningAdhkar: () -> Unit = {},
    onOpenPostPrayerAdhkar: (PostPrayerKey) -> Unit = {},
    onBack: () -> Unit
) {
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val todaySchedule by viewModel.todaySchedule.collectAsStateWithLifecycle()

    val totalMissions = NoorMissionsCatalog.dailyMissions.size
    val completedToday = missionsState.awardedMissionIdsToday.size
    val badges = remember(missionsState) { NoorMissionsCatalog.badgesFor(missionsState) }

    val encouragingBanner = when {
        completedToday >= totalMissions ->
            "ما شاء الله! أتممت جميع مهامك اليومية، تقبّل الله طاعتك وجعلها نورًا في ميزان حسناتك."
        completedToday >= 3 ->
            "أحسنتَ وبارك الله في همّتك! القليل الدائم أحب الأعمال إلى الله."
        else ->
            "ألا بذكر الله تطمئن القلوب — كل تسبيحةٍ ترفعك درجة وتزيد نقاطك لتشتري من المتجر."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مهماتي اليومية") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = onOpenStore,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" المتجر")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emerald + Gold Points Balance Hero Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "رصيد النقاط المتاح",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftGoldLight
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Stars, contentDescription = null, tint = SoftGold)
                                    Text(
                                        text = "${formatPoints(missionsState.pointsBalance)} نقطة",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IvoryCanvas,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = IvoryCanvas.copy(alpha = 0.14f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$completedToday / $totalMissions",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "إنجاز اليوم",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryCanvas.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }

                        Text(
                            text = encouragingBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryCanvas.copy(alpha = 0.9f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المواظبة: ${missionsState.currentStreak} يوم (الأفضل ${missionsState.bestStreak})",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                            Surface(
                                onClick = onOpenStore,
                                shape = RoundedCornerShape(12.dp),
                                color = SoftGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "افتح المتجر",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryCanvas,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val today = LocalDate.now()
                val nowTime = LocalTime.now()
                val sunnahWindow = remember(todaySchedule, today.toString(), nowTime.hour, nowTime.minute) {
                    SunnahChallengeEvaluator.evaluate(
                        today = today,
                        nowTime = nowTime,
                        todaySchedule = todaySchedule,
                        resolveScheduleForDate = { d -> viewModel.calculateScheduleForDate(d) }
                    )
                }
                val challengeState = missionsState.sunnahChallenge
                    ?.takeIf { it.targetDateIso == sunnahWindow.targetDateIso }
                    ?: SunnahChallengeState(targetDateIso = sunnahWindow.targetDateIso)

                SunnahChallengeCard(
                    windowInfo = sunnahWindow,
                    challengeState = challengeState,
                    onAcceptChallenge = {
                        viewModel.acceptSunnahChallenge(sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr)
                    },
                    onTogglePrayer = { p ->
                        viewModel.toggleSunnahPrayer(sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr, p)
                    },
                    onToggleMorningEvening = {
                        viewModel.toggleSunnahMorningEvening(sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr)
                    },
                    onTogglePostPrayer = {
                        viewModel.toggleSunnahPostPrayer(sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr)
                    },
                    onToggleFasting = {
                        viewModel.toggleSunnahFasting(sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr)
                    },
                    onOpenMorningEveningAdhkar = onOpenMorningEveningAdhkar,
                    onOpenPostPrayerAdhkar = onOpenPostPrayerAdhkar
                )
            }

            items(NoorMissionsCatalog.dailyMissions, key = { it.id }) { mission ->
                val current = missionsState.progressByMissionId[mission.id] ?: 0
                val isDone = missionsState.awardedMissionIdsToday.contains(mission.id)
                val isPaused = missionsState.pausedMissionIds.contains(mission.id)
                val remaining = (mission.targetCount - current).coerceAtLeast(0)
                val progress = (current.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)

                NoorSurfaceCard(
                    borderColor = if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mission.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mission.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDone) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (isDone) "مكتملة ✓" else "+${mission.rewardPoints} نقطة",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDone) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mission.dhikrPhraseAr,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$current / ${mission.targetCount} · باقي $remaining",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isPaused && !isDone) {
                                Text(
                                    text = "متوقفة مؤقتاً",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftGold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isDone) {
                                OutlinedButton(onClick = { viewModel.toggleMissionPause(mission.id) }) {
                                    Icon(
                                        if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(if (isPaused) "استئناف" else "إيقاف مؤقت")
                                }
                            }

                            if (mission.kind == MissionKind.QURAN) {
                                OutlinedButton(onClick = onOpenQuran) {
                                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("فتح المصحف")
                                }
                                if (!isDone) {
                                    Button(
                                        enabled = !isPaused,
                                        onClick = { viewModel.completeDailyQuranMission() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text("أتممت وردي")
                                    }
                                }
                            } else if (!isDone) {
                                Button(
                                    enabled = !isPaused,
                                    onClick = { viewModel.incrementMission(mission.id) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("تسبيح +1")
                                }
                            }
                        }
                    }
                }
            }

            // Badges section
            item {
                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("الأوسمة والإنجازات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        badges.forEach { badge ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(badge.titleAr, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        badge.descriptionAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (badge.unlocked) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                        Text(
                            text = "تتجدد المهام يومياً تلقائياً عند منتصف الليل بالتوقيت المحلي، بينما تبقى نقاطك وإنجازاتك محفوظة.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
