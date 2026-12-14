package com.nooryawmak.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.NoorTab
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.SoftGold
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: NoorViewModel,
    onNavigateTab: (NoorTab) -> Unit,
    onOpenHadith: () -> Unit,
    onOpenCreatorSupport: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val schedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val hadiths by viewModel.hadiths.collectAsStateWithLifecycle()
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
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = PrayerTimeCalculator.hijriDateArabic(today),
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = PrayerTimeCalculator.gregorianDateArabic(today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryCanvas.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("الصلاة القادمة", color = IvoryCanvas.copy(alpha = 0.78f), style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = nextPrayerPair.first.arabicName,
                                color = IvoryCanvas,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = PrayerTimeCalculator.formatMinutesArabic(schedule.minutesFor(nextPrayerPair.first)),
                                color = SoftGold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("المتبقي", color = IvoryCanvas.copy(alpha = 0.78f), style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = countdownText,
                                color = IvoryCanvas,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(schedule.cityName, color = IvoryCanvas.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (audioState.activeTitle.isNotBlank()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(audioState.activeCategory?.displayNameAr.orEmpty(), style = MaterialTheme.typography.labelMedium)
                            Text(audioState.activeTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { viewModel.audioEngine.stop() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الأذان")
                        }
                    }
                }
            }
        }

        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مواقيت الصلاة اليوم", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (settings.dhikrRemindersEnabled) "تذكير الذكر: كل ${settings.dhikrIntervalMinutes} د" else "تذكير الذكر متوقف",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        orderedPrayers.forEach { prayer ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onNavigateTab(NoorTab.PRAYER) }
                            ) {
                                Text(prayer.arabicName, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = PrayerTimeCalculator.formatMinutesArabic(schedule.minutesFor(prayer)).replace(" ص", "").replace(" م", ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        dailyDhikr?.let { dhikr ->
            val hasDhikrAudio = viewModel.audioAvailability(AudioCategory.DHIKR, dhikr.audioFileName) !=
                com.nooryawmak.data.model.AudioAvailability.MISSING
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ذكر اليوم", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(dhikr.text, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onNavigateTab(NoorTab.ADHKAR) }) {
                                Text("الانتقال للأذكار")
                            }
                            if (hasDhikrAudio) {
                                OutlinedButton(onClick = { viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Text("استماع")
                                }
                            }
                        }
                    }
                }
            }
        }

        dailyAyahInfo?.let { (surahName, ayahNum, ayahText) ->
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("آية اليوم · $surahName ($ayahNum)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(ayahText, style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { onNavigateTab(NoorTab.QURAN) }) {
                            Text("فتح المصحف")
                        }
                    }
                }
            }
        }

        dailyDua?.let { dua ->
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("دعاء اليوم · ${dua.category}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(dua.text, style = MaterialTheme.typography.bodyLarge)
                        Text("${dua.source} - ${dua.reference}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        dailyHadith?.let { hadith ->
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("حديث اليوم · ${hadith.collectionName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(hadith.text, style = MaterialTheme.typography.bodyMedium, maxLines = 4)
                        Text("الراوي: ${hadith.narrator} · المصنف: ${hadith.compiler}", style = MaterialTheme.typography.labelMedium)
                        OutlinedButton(onClick = onOpenHadith) {
                            Text("مكتبة الحديث الشريف")
                        }
                    }
                }
            }
        }

        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("دعم صاحب التطبيق", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "دعاء لصانع التطبيق ولوالديه وأهله وإخوته مع التلاوة الصوتية الكاملة.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onOpenCreatorSupport) {
                        Text("فتح صفحة دعم صاحب التطبيق")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
