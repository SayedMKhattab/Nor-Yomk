package com.nooryawmak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.local.prefs.MissionKind
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.local.prefs.SunnahChallengeState
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.prayer.SunnahChallengeEvaluator
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.PageSkinPreviewBox
import com.nooryawmak.ui.components.SunnahChallengeCard
import com.nooryawmak.ui.components.TasbihSkinPreviewCanvas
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
    onOpenMorningEveningAdhkar: () -> Unit = {},
    onOpenPostPrayerAdhkar: (PostPrayerKey) -> Unit = {},
    requestedSection: String = "missions",
    requestKey: Int = 0,
    onBack: () -> Unit
) {
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val todaySchedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var activeSection by remember { mutableStateOf(requestedSection) }

    LaunchedEffect(requestKey, requestedSection) {
        activeSection = requestedSection
    }

    val totalMissions = NoorMissionsCatalog.dailyMissions.size
    val completedToday = missionsState.awardedMissionIdsToday.size
    val badges = remember(missionsState) { NoorMissionsCatalog.badgesFor(missionsState) }

    val encouragingBanner = when {
        completedToday >= totalMissions ->
            "ما شاء الله! أتممت جميع مهامك اليومية، تقبّل الله طاعتك وجعلها نورًا في ميزان حسناتك."
        completedToday >= 3 ->
            "أحسنتَ وبارك الله في همّتك! القليل الدائم أحب الأعمال إلى الله."
        else ->
            "ألا بذكر الله تطمئن القلوب — كل تسبيحةٍ ترفعك درجة وتقرّبك من النقاط لفتح تسجيلات جديدة."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المهام والمتجر والأسكنات") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "المواظبة: ${missionsState.currentStreak} يوم (الأفضل ${missionsState.bestStreak})",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                            Text(
                                text = "إجمالي المكتسب: ${formatPoints(missionsState.totalPointsEarned)} نقطة",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryCanvas.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Switch between Missions, Tasbih Skins, Page Cover Skins, and Audio Store
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeSection == "missions",
                        onClick = { activeSection = "missions" },
                        leadingIcon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("مهماتي ($completedToday/$totalMissions)") }
                    )
                    FilterChip(
                        selected = activeSection == "tasbih_skins",
                        onClick = { activeSection = "tasbih_skins" },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("أسكنات السبحة (${NoorSkinsCatalog.tasbihSkins.size})") }
                    )
                    FilterChip(
                        selected = activeSection == "page_skins",
                        onClick = { activeSection = "page_skins" },
                        leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("أغلفة الصفحات (${NoorSkinsCatalog.pageCoverSkins.size})") }
                    )
                    FilterChip(
                        selected = activeSection == "store",
                        onClick = { activeSection = "store" },
                        leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("متجر الأصوات") }
                    )
                }
            }

            if (activeSection == "missions") {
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
            } else if (activeSection == "tasbih_skins") {
                item {
                    val ownedCount = NoorSkinsCatalog.tasbihSkins.count {
                        it.costPoints == 0 || missionsState.unlockedTasbihSkinIds.contains(it.id)
                    }
                    NoorSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "متجر أسكنات السبحة (${ownedCount}/${NoorSkinsCatalog.tasbihSkins.size} مملوك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اختر من بين 12 خامة فاخرة من الأحجار الكريمة والأخشاب المباركة لتزيين سبحتك اليومية.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(NoorSkinsCatalog.tasbihSkins, key = { it.id }) { skin ->
                    val owned = skin.costPoints == 0 || missionsState.unlockedTasbihSkinIds.contains(skin.id)
                    val equipped = missionsState.equippedTasbihSkinId == skin.id
                    val canAfford = missionsState.pointsBalance >= skin.costPoints

                    NoorSurfaceCard(
                        borderColor = if (equipped) MaterialTheme.colorScheme.primary
                        else if (owned) SoftGold.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TasbihSkinPreviewCanvas(
                                skin = skin,
                                modifier = Modifier.size(72.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = skin.materialAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (equipped) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = when {
                                                equipped -> "مُفعّل ✓"
                                                owned -> "مملوك"
                                                else -> "${formatPoints(skin.costPoints)} نقطة"
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(skin.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = skin.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (equipped) {
                                    OutlinedButton(
                                        enabled = false,
                                        onClick = {},
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("السبحة مفعّلة حالياً")
                                    }
                                } else if (owned) {
                                    Button(
                                        onClick = { viewModel.equipTasbihSkin(skin.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("تفعيل هذا المظهر")
                                    }
                                } else {
                                    Button(
                                        enabled = canAfford,
                                        onClick = { viewModel.unlockTasbihSkin(skin) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldDeep,
                                            contentColor = IvoryCanvas
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (canAfford) "شراء مقابل ${formatPoints(skin.costPoints)} نقطة"
                                            else "ينقصك ${formatPoints(skin.costPoints - missionsState.pointsBalance)} نقطة"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeSection == "page_skins") {
                item {
                    val ownedCount = NoorSkinsCatalog.pageCoverSkins.count {
                        it.costPoints == 0 || missionsState.unlockedPageSkinIds.contains(it.id)
                    }
                    NoorSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "متجر أغلفة الصفحات (${ownedCount}/${NoorSkinsCatalog.pageCoverSkins.size} مملوك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أغلفة إسلامية مزخرفة تحيط بجميع صفحات التطبيق وتُضفي طابع المصحف الشريف على القراءة.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(NoorSkinsCatalog.pageCoverSkins, key = { it.id }) { skin ->
                    val owned = skin.costPoints == 0 || missionsState.unlockedPageSkinIds.contains(skin.id)
                    val equipped = missionsState.equippedPageSkinId == skin.id
                    val canAfford = missionsState.pointsBalance >= skin.costPoints

                    NoorSurfaceCard(
                        borderColor = if (equipped) MaterialTheme.colorScheme.primary
                        else if (owned) SoftGold.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PageSkinPreviewBox(
                                skin = skin,
                                isDarkTheme = settings.isDarkTheme,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skin.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(skin.editionAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (equipped) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "مُفعّل ✓"
                                            owned -> "مملوك"
                                            else -> "${formatPoints(skin.costPoints)} نقطة"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = skin.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (equipped) {
                                OutlinedButton(
                                    enabled = false,
                                    onClick = {},
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("الغلاف مفعّل حالياً")
                                }
                            } else if (owned) {
                                Button(
                                    onClick = { viewModel.equipPageSkin(skin.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("تفعيل الغلاف")
                                }
                            } else {
                                Button(
                                    enabled = canAfford,
                                    onClick = { viewModel.unlockPageSkin(skin) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldDeep,
                                        contentColor = IvoryCanvas
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (canAfford) "شراء مقابل ${formatPoints(skin.costPoints)} نقطة"
                                        else "ينقصك ${formatPoints(skin.costPoints - missionsState.pointsBalance)} نقطة"
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Audio Store
                items(NoorMissionsCatalog.audioStoreItems, key = { it.id }) { item ->
                    val isUnlocked = missionsState.unlockedAudioIds.contains(item.id)
                    val canAfford = missionsState.pointsBalance >= item.costPoints
                    val isPlayingThis = audioState.isPlaying &&
                        audioState.activeCategory == item.audioCategory &&
                        audioState.activeFileName == item.audioFileName

                    NoorSurfaceCard(
                        borderColor = if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.categoryLabelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = when {
                                            !item.isBundled -> "قريباً"
                                            isUnlocked -> "مفتوح ✓"
                                            else -> "${item.costPoints} نقطة"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(item.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = item.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!item.isBundled) {
                                Text(
                                    text = "قريباً — غير متوفر حالياً",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftGold
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isPlayingThis) {
                                                viewModel.audioEngine.stop()
                                            } else {
                                                viewModel.playAudio(item.audioCategory, item.audioFileName, item.titleAr)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(if (isPlayingThis) "إيقاف" else if (isUnlocked) "تشغيل" else "معاينة")
                                    }

                                    if (!isUnlocked) {
                                        Button(
                                            enabled = canAfford,
                                            onClick = { viewModel.unlockStoreItem(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldDeep,
                                                contentColor = IvoryCanvas
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (canAfford) "فتح مقابل ${item.costPoints} نقطة"
                                                else "ينقصك ${item.costPoints - missionsState.pointsBalance} نقطة"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
