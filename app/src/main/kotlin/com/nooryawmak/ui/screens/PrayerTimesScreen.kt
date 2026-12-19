package com.nooryawmak.ui.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import com.nooryawmak.requestIgnoreBatteryOptimizationsForApp
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold

@Composable
fun PrayerTimesScreen(
    viewModel: NoorViewModel,
    onOpenPostPrayerAdhkar: (PostPrayerKey) -> Unit = {}
) {
    val schedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val prayerPrefs by viewModel.prayerPreferences.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    var canExactAlarms by remember {
        mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms())
    }
    var batteryUnrestricted by remember {
        mutableStateOf(powerManager.isIgnoringBatteryOptimizations(context.packageName))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canExactAlarms = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
                batteryUnrestricted = powerManager.isIgnoringBatteryOptimizations(context.packageName)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showCityMenu by remember { mutableStateOf(false) }

    val qiyam = settings.qiyamConfig
    var qiyamHour by remember(qiyam.hour) { mutableIntStateOf(qiyam.hour) }
    var qiyamMinute by remember(qiyam.minute) { mutableIntStateOf(qiyam.minute) }

    val qiyamValidation = QiyamTimeValidator.validateAgainstSchedule(qiyamHour, qiyamMinute, schedule)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (audioState.isPlaying && audioState.activeCategory == AudioCategory.ADHAN) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                NoorSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("جاري تشغيل ${audioState.activeTitle}", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { viewModel.stopAllAudio() }) {
                            Text("إيقاف الأذان")
                        }
                    }
                }
            }
        }

        // Adhan Background Reliability & 10-second Lock-Screen Test Card
        item {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard(
                containerColor = if (!canExactAlarms || !batteryUnrestricted) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                },
                borderColor = if (!canExactAlarms || !batteryUnrestricted) SoftGold.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "حالة تشغيل الأذان في الخلفية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• المنبه الدقيق: ${if (canExactAlarms) "مفعل ✓" else "يحتاج تفعيل !"}\n• توفير البطارية: ${if (batteryUnrestricted) "غير مقيد ✓" else "مقيد (قد يؤخر الأذان)"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!canExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تفعيل إذن المنبه الدقيق الآن")
                        }
                    }
                    if (!batteryUnrestricted) {
                        OutlinedButton(
                            onClick = { requestIgnoreBatteryOptimizationsForApp(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("استثناء التطبيق من تحسين البطارية")
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.scheduleTestAdhan(PrayerName.FAJR) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("اختبار الأذان في الخلفية (بعد 10 ثوانٍ)")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مواقيت الصلاة والأذان", style = MaterialTheme.typography.headlineMedium)
                    Text("المدينة الحالية: ${schedule.cityName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.refreshLocationFromGps() }) {
                            Text("تحديث الموقع")
                        }
                        OutlinedButton(onClick = { showCityMenu = true }) {
                            Text("اختيار مدينة")
                        }
                        DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                            IslamicContentSeed.supportedCities.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text("${city.arabicName}، ${city.countryAr}") },
                                    onClick = {
                                        showCityMenu = false
                                        viewModel.selectManualCity(city)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        items(PrayerName.entries) { prayer ->
            val pref = prayerPrefs.firstOrNull { it.prayerId == prayer.id }
            val mode = pref?.let {
                PrayerNotificationMode.entries.firstOrNull { m -> m.name == it.mode }
            } ?: prayer.defaultMode
            val audioFile = pref?.audioFileName ?: prayer.defaultAdhanFile
            val availability = viewModel.audioAvailability(AudioCategory.ADHAN, audioFile)

            var showModeMenu by remember { mutableStateOf(false) }

            NoorSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prayer.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            PrayerTimeCalculator.formatMinutesArabic(schedule.minutesFor(prayer)),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (availability != AudioAvailability.MISSING) {
                            val isThisPlaying = audioState.isPlaying &&
                                audioState.activeCategory == AudioCategory.ADHAN &&
                                audioState.activeTitle == "أذان ${prayer.arabicName}"
                            if (isThisPlaying) {
                                Button(onClick = { viewModel.stopAllAudio() }) {
                                    Text("إيقاف الأذان")
                                }
                            } else {
                                OutlinedButton(onClick = {
                                    viewModel.playAudio(AudioCategory.ADHAN, audioFile, "أذان ${prayer.arabicName}")
                                }) {
                                    Text("تشغيل الأذان")
                                }
                            }
                        }

                        OutlinedButton(onClick = { showModeMenu = true }) {
                            Text(mode.arabicLabel)
                        }
                        DropdownMenu(expanded = showModeMenu, onDismissRequest = { showModeMenu = false }) {
                            PrayerNotificationMode.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.arabicLabel) },
                                    onClick = {
                                        showModeMenu = false
                                        viewModel.updatePrayerPreference(prayer, option, audioFile)
                                    }
                                )
                            }
                        }

                        if (prayer != PrayerName.SUNRISE) {
                            val postKey = PostPrayerKey.entries.firstOrNull { it.id == prayer.id }
                            if (postKey != null) {
                                OutlinedButton(onClick = { onOpenPostPrayerAdhkar(postKey) }) {
                                    Text("أذكار بعد ${prayer.arabicName}")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Independent Qiyam Al-Layl section with strict Isha..Fajr window
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير قيام الليل", style = MaterialTheme.typography.titleLarge)
                        Switch(
                            checked = qiyam.enabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateQiyamTime(enabled, qiyamHour, qiyamMinute, qiyam.mode)
                            }
                        )
                    }
                    Text(
                        "النطاق المسموح: بعد العشاء (${PrayerTimeCalculator.formatMinutesArabic(schedule.ishaMinutes)}) وقبل الفجر (${PrayerTimeCalculator.formatMinutesArabic(schedule.fajrMinutes)})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الوقت المختار: %02d:%02d".format(qiyamHour, qiyamMinute),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { qiyamHour = (qiyamHour + 23) % 24 }) { Text("- ساعة") }
                            OutlinedButton(onClick = { qiyamHour = (qiyamHour + 1) % 24 }) { Text("+ ساعة") }
                            OutlinedButton(onClick = { qiyamMinute = (qiyamMinute + 15) % 60 }) { Text("+15 د") }
                        }
                    }
                    if (!qiyamValidation.isValid) {
                        Text(
                            text = qiyamValidation.reasonAr.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        enabled = qiyamValidation.isValid,
                        onClick = { viewModel.updateQiyamTime(true, qiyamHour, qiyamMinute, qiyam.mode) }
                    ) {
                        Text("حفظ موعد قيام الليل")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
