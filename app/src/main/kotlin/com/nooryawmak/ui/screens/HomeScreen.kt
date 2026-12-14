package com.nooryawmak.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.NoorTab
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldLight
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: NoorViewModel,
    onNavigateTab: (NoorTab) -> Unit,
    onOpenMissions: () -> Unit,
    onOpenHadith: () -> Unit,
    onOpenCreatorSupport: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val schedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val hadiths by viewModel.hadiths.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()

    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            delay(1000L)
        }
    }

    val today = LocalDate.now()
    val nowSeconds = nowTime.hour * 3600 + nowTime.minute * 60 + nowTime.second
    val orderedPrayers = listOf(
        PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
        PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
    )
    val nextPrayerPair = orderedPrayers.firstOrNull {
        schedule.minutesFor(it) * 60 > nowSeconds
    }?.let { it to (schedule.minutesFor(it) * 60 - nowSeconds) }
        ?: (PrayerName.FAJR to (24 * 3600 - nowSeconds + schedule.fajrMinutes * 60))

    val countdownText = String.format(
        "%02d:%02d:%02d",
        nextPrayerPair.second / 3600,
        (nextPrayerPair.second % 3600) / 60,
        nextPrayerPair.second % 60
    )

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
        // 1. Compact Top Header: App identity, Hijri/Gregorian dates, and quick controls
        item {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard(contentPadding = 14.dp) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        Surface(
                            onClick = onOpenMissions,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Stars,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = SoftGold
                                )
                                Text(
                                    text = "${missionsState.pointsBalance} ن",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Premium Next Prayer Card with time + countdown timer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                    .padding(20.dp)
            ) {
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
                        Text(dua.text, style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${dua.source} · ${dua.reference}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (hasDuaAudio) {
                                    OutlinedButton(onClick = {
                                        if (isDuaPlaying) viewModel.audioEngine.stop()
                                        else viewModel.playAudio(AudioCategory.DUA, dua.audioFileName, dua.title)
                                    }) {
                                        Icon(
                                            if (isDuaPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(if (isDuaPlaying) "إيقاف" else "استماع")
                                    }
                                }
                                OutlinedButton(onClick = { onNavigateTab(NoorTab.DUA) }) {
                                    Text("الأدعية")
                                }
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
                        Text(dhikr.text, style = MaterialTheme.typography.titleLarge)
                        Text(dhikr.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = { viewModel.incrementDhikr(dhikr) }) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("تسبيح")
                            }
                            if (hasDhikrAudio) {
                                OutlinedButton(onClick = {
                                    if (isDhikrPlaying) viewModel.audioEngine.stop()
                                    else viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text)
                                }) {
                                    Icon(
                                        if (isDhikrPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(if (isDhikrPlaying) "إيقاف" else "استماع")
                                }
                            }
                            OutlinedButton(onClick = { onNavigateTab(NoorTab.ADHKAR) }) {
                                Text("الأذكار")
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
                            style = MaterialTheme.typography.titleLarge
                        )
                        OutlinedButton(onClick = { onNavigateTab(NoorTab.QURAN) }) {
                            Text("فتح المصحف الشريف")
                        }
                    }
                }
            }
        }

        // 7. Remaining Widgets: Daily Missions & Points, Daily Hadith, Creator Support, Active Audio Strip
        item {
            val doneToday = missionsState.awardedMissionIdsToday.size
            val totalMissions = NoorMissionsCatalog.dailyMissions.size
            NoorSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            ) {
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
                            Text("مهماتي اليومية ومتجر الأصوات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "أنجزت اليوم $doneToday من $totalMissions مهام · رصيدك ${missionsState.pointsBalance} نقطة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(onClick = onOpenMissions) {
                        Text("فتح المهام")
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
