package com.nooryawmak.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.NoorTab
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.local.prefs.SunnahChallengeState
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.SunnahChallengeEvaluator
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.SunnahChallengeCard
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldBright
import com.nooryawmak.ui.theme.SoftGoldLight
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: NoorViewModel,
    onNavigateTab: (NoorTab) -> Unit,
    onOpenMissions: () -> Unit,
    onOpenStore: () -> Unit = {},
    onOpenHadith: () -> Unit,
    onOpenCreatorSupport: () -> Unit,
    onOpenMorningEveningAdhkar: () -> Unit = { onNavigateTab(NoorTab.DUA) },
    onOpenPostPrayerAdhkar: (PostPrayerKey) -> Unit = { onNavigateTab(NoorTab.ADHKAR) },
    onOpenSurah: (Int) -> Unit = { onNavigateTab(NoorTab.QURAN) }
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val schedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val hadiths by viewModel.hadiths.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            delay(1000L)
        }
    }

    val today = LocalDate.now()
    val nowSeconds = nowTime.hour * 3600 + nowTime.minute * 60 + nowTime.second
    val nowMinutes = nowTime.hour * 60 + nowTime.minute
    val orderedPrayers = listOf(
        PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
        PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
    )
    val nextIdx = orderedPrayers.indexOfFirst { schedule.minutesFor(it) * 60 > nowSeconds }
    val nextPrayerPair = if (nextIdx >= 0) {
        val p = orderedPrayers[nextIdx]
        p to (schedule.minutesFor(p) * 60 - nowSeconds)
    } else {
        PrayerName.FAJR to (24 * 3600 - nowSeconds + schedule.fajrMinutes * 60)
    }

    val prevPrayerSec = if (nextIdx > 0) {
        schedule.minutesFor(orderedPrayers[nextIdx - 1]) * 60
    } else if (nextIdx == 0) {
        schedule.ishaMinutes * 60 - 24 * 3600
    } else {
        schedule.ishaMinutes * 60
    }
    val nextPrayerAbsSec = if (nextIdx >= 0) {
        schedule.minutesFor(orderedPrayers[nextIdx]) * 60
    } else {
        schedule.fajrMinutes * 60 + 24 * 3600
    }
    val intervalTotalSec = (nextPrayerAbsSec - prevPrayerSec).coerceAtLeast(1)
    val intervalProgress = ((nowSeconds - prevPrayerSec).toFloat() / intervalTotalSec).coerceIn(0f, 1f)

    val countdownText = String.format(
        "%02d:%02d:%02d",
        nextPrayerPair.second / 3600,
        (nextPrayerPair.second % 3600) / 60,
        nextPrayerPair.second % 60
    )

    val sunnahWindow = remember(schedule, today.toString(), nowTime.hour, nowTime.minute) {
        SunnahChallengeEvaluator.evaluate(
            today = today,
            nowTime = nowTime,
            todaySchedule = schedule,
            resolveScheduleForDate = { d -> viewModel.calculateScheduleForDate(d) }
        )
    }
    val challengeState = missionsState.sunnahChallenge
        ?.takeIf { it.targetDateIso == sunnahWindow.targetDateIso }
        ?: SunnahChallengeState(targetDateIso = sunnahWindow.targetDateIso)

    // Most recent passed fard prayer for Post-Prayer shortcut
    val recentFardPrayer = remember(schedule, nowMinutes) {
        val fard = listOf(
            PrayerName.FAJR to PostPrayerKey.FAJR,
            PrayerName.DHUHR to PostPrayerKey.DHUHR,
            PrayerName.ASR to PostPrayerKey.ASR,
            PrayerName.MAGHRIB to PostPrayerKey.MAGHRIB,
            PrayerName.ISHA to PostPrayerKey.ISHA
        )
        fard.lastOrNull { (p, _) -> nowMinutes >= schedule.minutesFor(p) }?.second ?: PostPrayerKey.FAJR
    }
    val isMorningWindow = nowMinutes in (schedule.fajrMinutes - 30)..(schedule.dhuhrMinutes)
    val isFriday = today.dayOfWeek == DayOfWeek.FRIDAY
    val lastReadSurahName = surahs.firstOrNull { it.number == settings.lastReadSurah }?.name ?: "الفاتحة"

    val daySeed = today.dayOfYear
    val dailyDhikr = adhkar.getOrNull(daySeed % adhkar.size.coerceAtLeast(1))
    val dailyDua = duas.getOrNull(daySeed % duas.size.coerceAtLeast(1))
    val dailyHadith = hadiths.getOrNull(daySeed % hadiths.size.coerceAtLeast(1))
    val dailyAyahInfo = remember(surahs, daySeed) {
        val allAyahs = surahs.flatMap { s -> s.ayahs.map { a -> Triple(s.name, a.n, a.t) } }
        allAyahs.getOrNull((daySeed * 17) % allAyahs.size.coerceAtLeast(1))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Compact Top Header: App identity, Hijri/Gregorian dates, Streak, and quick controls
        item {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard(contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = PrayerTimeCalculator.hijriDateArabic(today),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = PrayerTimeCalculator.gregorianDateArabic(today),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = { onNavigateTab(NoorTab.PRAYER) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = schedule.cityName.substringBefore("،"),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onOpenMissions,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = SoftGold
                                )
                                Text(
                                    text = "مواظبة: ${missionsState.currentStreak} يوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenMissions,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Stars,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = SoftGold
                                )
                                Text(
                                    text = "رصيدك: ${missionsState.pointsBalance} نقطة",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Premium Next Prayer Card with time + countdown timer + progress bar
        item {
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
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "الصلاة القادمة",
                                color = SoftGoldLight,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = nextPrayerPair.first.arabicName,
                                color = IvoryCanvas,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = PrayerTimeCalculator.formatMinutesArabic(schedule.minutesFor(nextPrayerPair.first)),
                                color = SoftGold,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = IvoryCanvas.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "الوقت المتبقي",
                                    color = IvoryCanvas.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = countdownText,
                                    color = IvoryCanvas,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { intervalProgress },
                            color = SoftGoldBright,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "انقضى ${(intervalProgress * 100).toInt()}% من الوقت إلى ${nextPrayerPair.first.arabicName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryCanvas.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // 2b. Monday/Thursday Sunnah Fasting Challenge (shown on Sun/Wed >= Isha+1h and all Mon/Thu)
        if (sunnahWindow.isVisibleOnHome) {
            item {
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
        }

        // 2c. Smart Time-Aware & Friday Quick Shortcuts
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = onOpenMorningEveningAdhkar,
                    leadingIcon = { Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp), tint = SoftGold) },
                    label = { Text(if (isMorningWindow) "أذكار الصباح" else "أذكار المساء") }
                )
                FilterChip(
                    selected = false,
                    onClick = { onOpenPostPrayerAdhkar(recentFardPrayer) },
                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("أذكار ${recentFardPrayer.labelAr}") }
                )
                FilterChip(
                    selected = false,
                    onClick = { onOpenSurah(settings.lastReadSurah) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("تابع: $lastReadSurahName") }
                )
                if (isFriday) {
                    FilterChip(
                        selected = true,
                        onClick = { onOpenSurah(18) },
                        label = { Text("نور الجمعة: سورة الكهف") }
                    )
                }
            }
        }

        // 3. Compact Daily Dua & Audio Reminder Card
        dailyDua?.let { dua ->
            val hasDuaAudio = viewModel.audioAvailability(AudioCategory.DUA, dua.audioFileName) != AudioAvailability.MISSING
            val isDuaPlaying = audioState.isPlaying &&
                audioState.activeCategory == AudioCategory.DUA &&
                audioState.activeFileName == dua.audioFileName

            item {
                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "دعاء وتذكير اليوم · ${dua.category}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = SoftGold
                                )
                                Text(
                                    text = if (settings.dhikrRemindersEnabled) "كل ${settings.dhikrIntervalMinutes} د" else "متوقف",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            dua.text,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = QuranicFontFamily
                        )
                        Text(
                            text = "${dua.source} · ${dua.reference}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (hasDuaAudio) {
                                OutlinedButton(
                                    onClick = {
                                        if (isDuaPlaying) viewModel.audioEngine.stop()
                                        else viewModel.playAudio(AudioCategory.DUA, dua.audioFileName, dua.title)
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        if (isDuaPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isDuaPlaying) "إيقاف" else "استماع", maxLines = 1, softWrap = false)
                                }
                            }
                            OutlinedButton(
                                onClick = { onNavigateTab(NoorTab.DUA) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("الأدعية", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // 4. Equal-Spaced 6-Prayer Timetable
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مواقيت الصلاة اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "عرض الجدول الكامل",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onNavigateTab(NoorTab.PRAYER) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        orderedPrayers.forEach { prayer ->
                            val isNext = prayer == nextPrayerPair.first
                            Surface(
                                onClick = { onNavigateTab(NoorTab.PRAYER) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isNext) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = if (isNext) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = prayer.arabicName,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = PrayerTimeCalculator.formatMinutesArabic(schedule.minutesFor(prayer))
                                            .replace(" ص", "")
                                            .replace(" م", ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Full-width Daily Dhikr Card
        dailyDhikr?.let { dhikr ->
            val hasDhikrAudio = viewModel.audioAvailability(AudioCategory.DHIKR, dhikr.audioFileName) != AudioAvailability.MISSING
            val isDhikrPlaying = audioState.isPlaying &&
                audioState.activeCategory == AudioCategory.DHIKR &&
                audioState.activeFileName == dhikr.audioFileName

            item {
                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ذكر اليوم", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text("العداد: ${dhikr.currentCount} / ${dhikr.customTarget}", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            dhikr.text,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = QuranicFontFamily
                        )
                        Text(dhikr.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.incrementDhikr(dhikr)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تسبيح", maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                            }
                            if (hasDhikrAudio) {
                                OutlinedButton(
                                    onClick = {
                                        if (isDhikrPlaying) viewModel.audioEngine.stop()
                                        else viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text)
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        if (isDhikrPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isDhikrPlaying) "إيقاف" else "استماع", maxLines = 1, softWrap = false)
                                }
                            }
                            OutlinedButton(
                                onClick = { onNavigateTab(NoorTab.ADHKAR) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text("الأذكار", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // 6. Full-width Verse of the Day Card
        dailyAyahInfo?.let { (surahName, ayahNum, ayahText) ->
            item {
                NoorSurfaceCard(
                    borderColor = SoftGold.copy(alpha = 0.45f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "آية اليوم · $surahName (الآية $ayahNum)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$ayahText ﴿$ayahNum﴾",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = QuranicFontFamily
                        )
                        OutlinedButton(onClick = { onNavigateTab(NoorTab.QURAN) }) {
                            Text("فتح المصحف الشريف")
                        }
                    }
                }
            }
        }

        // 7. Remaining Widgets: Daily Missions, Standalone Store, Daily Hadith, Creator Support
        item {
            val doneToday = missionsState.awardedMissionIdsToday.size
            val totalMissions = NoorMissionsCatalog.dailyMissions.size
            NoorSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                                Text("مهماتي اليومية والمتجر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "أنجزت اليوم $doneToday من $totalMissions مهام · رصيدك ${missionsState.pointsBalance} نقطة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenMissions,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("فتح المهام")
                        }
                        OutlinedButton(
                            onClick = onOpenStore,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("فتح المتجر")
                        }
                    }
                }
            }
        }

        dailyHadith?.let { hadith ->
            item {
                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("حديث اليوم · ${hadith.collectionName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(hadith.text, style = MaterialTheme.typography.bodyMedium, maxLines = 4)
                        Text(
                            text = "الراوي: ${hadith.narrator} · المصنف: ${hadith.compiler}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = onOpenHadith) {
                            Text("مكتبة الحديث الشريف")
                        }
                    }
                }
            }
        }

        item {
            NoorSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                            Text("دعم صاحب التطبيق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "دعاء لصانع التطبيق ولوالديه وأهله وإخوته مع التلاوة الصوتية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onOpenCreatorSupport) {
                        Text("فتح الدعاء")
                    }
                }
            }
        }

        if (audioState.activeTitle.isNotBlank()) {
            item {
                NoorSurfaceCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(audioState.activeCategory?.displayNameAr.orEmpty(), style = MaterialTheme.typography.labelMedium)
                            Text(audioState.activeTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        }
                        IconButton(onClick = { viewModel.audioEngine.stop() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الصوت")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
