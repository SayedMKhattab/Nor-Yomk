package com.nooryawmak.ui

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nooryawmak.R
import com.nooryawmak.data.local.db.DailyStatEntity
import com.nooryawmak.data.local.db.DhikrEntity
import com.nooryawmak.data.local.db.DuaEntity
import com.nooryawmak.data.local.db.HadithFavoriteEntity
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.db.PrayerPreferenceEntity
import com.nooryawmak.data.local.db.QuranBookmarkEntity
import com.nooryawmak.data.local.db.RecentlyPlayedEntity
import com.nooryawmak.data.local.prefs.AppSettings
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.CityOption
import com.nooryawmak.data.model.HadithDto
import com.nooryawmak.data.model.NotificationSoundMode
import com.nooryawmak.data.model.PrayerDaySchedule
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.data.model.QuranSurahDto
import com.nooryawmak.data.repository.IslamicContentRepository
import com.nooryawmak.domain.audio.AudioPlaybackState
import com.nooryawmak.domain.audio.NoorAudioEngine
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.domain.location.LocationHelper
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import com.nooryawmak.domain.scheduler.NoorSchedulers
import com.nooryawmak.domain.scheduler.NotificationChannels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class NoorViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val db = NoorDatabase.getInstance(appContext)
    private val prefs = SettingsDataStore(appContext)
    private val repository = IslamicContentRepository(appContext, db)
    val audioEngine = NoorAudioEngine.getInstance(appContext)

    val settings: StateFlow<AppSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val adhkar: StateFlow<List<DhikrEntity>> = db.dhikrDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duas: StateFlow<List<DuaEntity>> = db.duaDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prayerPreferences: StateFlow<List<PrayerPreferenceEntity>> = db.prayerPreferenceDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quranBookmarks: StateFlow<List<QuranBookmarkEntity>> = db.quranBookmarkDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hadithFavorites: StateFlow<List<HadithFavoriteEntity>> = db.hadithFavoriteDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyStats: StateFlow<List<DailyStatEntity>> = db.dailyStatDao().observeRecentMonth()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<RecentlyPlayedEntity>> = db.recentlyPlayedDao().observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioEngine.state

    private val _surahs = MutableStateFlow<List<QuranSurahDto>>(emptyList())
    val surahs: StateFlow<List<QuranSurahDto>> = _surahs.asStateFlow()

    private val _hadiths = MutableStateFlow<List<HadithDto>>(emptyList())
    val hadiths: StateFlow<List<HadithDto>> = _hadiths.asStateFlow()

    private val _todaySchedule = MutableStateFlow(
        PrayerTimeCalculator.calculateDay(
            LocalDate.now(), 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPTIAN, "القاهرة، مصر"
        )
    )
    val todaySchedule: StateFlow<PrayerDaySchedule> = _todaySchedule.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            db.ensureSeeded()
            _surahs.value = repository.loadQuranSurahs()
            _hadiths.value = repository.loadHadiths()
            val snap = prefs.getSnapshot()
            _todaySchedule.value = repository.cacheMonthlyPrayerSchedule(snap)
            NoorSchedulers.rescheduleAll(appContext)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun incrementDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            val next = dhikr.currentCount + 1
            db.dhikrDao().updateProgress(dhikr.id, next, 1L)
            val todayIso = LocalDate.now().toString()
            val current = db.dailyStatDao().getByDate(todayIso)
            db.dailyStatDao().upsert(
                DailyStatEntity(
                    dateIso = todayIso,
                    dhikrCount = (current?.dhikrCount ?: 0) + 1,
                    quranAyahsRead = current?.quranAyahsRead ?: 0,
                    duaReadCount = current?.duaReadCount ?: 0
                )
            )
        }
    }

    fun resetDhikrCounter(dhikrId: String) {
        viewModelScope.launch { db.dhikrDao().resetCounter(dhikrId) }
    }

    fun updateDhikrTarget(dhikrId: String, newTarget: Int) {
        viewModelScope.launch { db.dhikrDao().updateTarget(dhikrId, newTarget.coerceAtLeast(1)) }
    }

    fun toggleDhikrFavorite(dhikr: DhikrEntity) {
        viewModelScope.launch { db.dhikrDao().setFavorite(dhikr.id, !dhikr.isFavorite) }
    }

    fun toggleDhikrInReminder(dhikr: DhikrEntity) {
        viewModelScope.launch { db.dhikrDao().setReminderIncluded(dhikr.id, !dhikr.includeInRandomReminder) }
    }

    fun toggleDuaFavorite(dua: DuaEntity) {
        viewModelScope.launch { db.duaDao().setFavorite(dua.id, !dua.isFavorite) }
    }

    fun toggleQuranBookmark(surah: QuranSurahDto, ayahNumber: Int, ayahText: String) {
        viewModelScope.launch {
            val id = "${surah.number}:$ayahNumber"
            val existing = quranBookmarks.value.firstOrNull { it.id == id }
            if (existing != null) {
                db.quranBookmarkDao().deleteById(id)
            } else {
                db.quranBookmarkDao().upsert(
                    QuranBookmarkEntity(
                        id = id,
                        surahNumber = surah.number,
                        surahName = surah.name,
                        ayahNumber = ayahNumber,
                        ayahText = ayahText,
                        isFavorite = true,
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun toggleHadithFavorite(hadithId: String) {
        viewModelScope.launch {
            val exists = hadithFavorites.value.any { it.hadithId == hadithId }
            if (exists) db.hadithFavoriteDao().delete(hadithId)
            else db.hadithFavoriteDao().insert(HadithFavoriteEntity(hadithId, System.currentTimeMillis()))
        }
    }

    fun updatePrayerPreference(prayer: PrayerName, mode: PrayerNotificationMode, audioFileName: String) {
        viewModelScope.launch {
            db.prayerPreferenceDao().upsert(
                PrayerPreferenceEntity(prayer.id, mode.name, audioFileName)
            )
            val snap = prefs.getSnapshot()
            NoorSchedulers.scheduleAllPrayers(appContext, db, snap, _todaySchedule.value)
        }
    }

    fun updateQiyamTime(enabled: Boolean, hour: Int, minute: Int, mode: PrayerNotificationMode) {
        viewModelScope.launch {
            val validation = QiyamTimeValidator.validateAgainstSchedule(hour, minute, _todaySchedule.value)
            if (enabled && !validation.isValid) {
                _statusMessage.value = validation.reasonAr
                return@launch
            }
            prefs.update {
                it.copy(
                    qiyamConfig = it.qiyamConfig.copy(
                        enabled = enabled,
                        hour = hour,
                        minute = minute,
                        mode = mode
                    )
                )
            }
            NoorSchedulers.scheduleQiyam(appContext, prefs.getSnapshot(), _todaySchedule.value)
        }
    }

    fun selectManualCity(city: CityOption) {
        viewModelScope.launch {
            prefs.update {
                it.copy(
                    hasCompletedLocationOnboarding = true,
                    cityName = "${city.arabicName}، ${city.countryAr}",
                    latitude = city.latitude,
                    longitude = city.longitude,
                    timeZoneId = city.timeZoneId,
                    calculationMethodId = city.defaultMethod.id
                )
            }
            refreshScheduleAndCheckQiyam()
        }
    }

    fun refreshLocationFromGps() {
        viewModelScope.launch {
            val loc = LocationHelper.fetchOneShotLocation(appContext)
            if (loc == null) {
                _statusMessage.value = "تعذر الحصول على الموقع الحالي. تأكد من تفعيل GPS أو اختر المدينة يدوياً."
                return@launch
            }
            prefs.update {
                it.copy(
                    hasCompletedLocationOnboarding = true,
                    cityName = loc.cityName,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    timeZoneId = loc.timeZoneId,
                    calculationMethodId = if (loc.isEgypt) CalculationMethod.EGYPTIAN.id else it.calculationMethodId
                )
            }
            refreshScheduleAndCheckQiyam()
            _statusMessage.value = "تم تحديث الموقع ومواقيت الصلاة بنجاح (${loc.cityName})."
        }
    }

    fun updateCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefs.update { it.copy(calculationMethodId = method.id) }
            refreshScheduleAndCheckQiyam()
        }
    }

    private suspend fun refreshScheduleAndCheckQiyam() {
        val snap = prefs.getSnapshot()
        val updatedSchedule = repository.cacheMonthlyPrayerSchedule(snap)
        _todaySchedule.value = updatedSchedule

        if (snap.qiyamConfig.enabled) {
            val qiyamCheck = QiyamTimeValidator.validateAgainstSchedule(
                snap.qiyamConfig.hour,
                snap.qiyamConfig.minute,
                updatedSchedule
            )
            if (!qiyamCheck.isValid) {
                prefs.update { it.copy(qiyamConfig = it.qiyamConfig.copy(enabled = false)) }
                _statusMessage.value =
                    "تنبيه قيام الليل أصبح خارج الوقت المسموح بعد تحديث المواقيت. يرجى اختيار وقت جديد بعد العشاء وقبل الفجر."
            }
        }
        NoorSchedulers.rescheduleAll(appContext)
    }

    fun updateDhikrReminderSettings(
        enabled: Boolean,
        intervalMinutes: Int,
        startHour: Int,
        endHour: Int,
        randomMode: Boolean,
        soundMode: NotificationSoundMode
    ) {
        viewModelScope.launch {
            val clamped = DhikrReminderSelector.clampInterval(intervalMinutes)
            prefs.update {
                it.copy(
                    dhikrRemindersEnabled = enabled,
                    dhikrIntervalMinutes = clamped,
                    dhikrActiveStartHour = startHour,
                    dhikrActiveEndHour = endHour,
                    dhikrRandomMode = randomMode,
                    dhikrSoundMode = soundMode
                )
            }
            NoorSchedulers.scheduleNextDhikrReminder(appContext, prefs.getSnapshot())
        }
    }

    fun sendTestDhikrNotification() {
        viewModelScope.launch {
            val snap = prefs.getSnapshot()
            val dhikrPool = db.dhikrDao().getEnabledForReminderOnce()
            val duaPool = db.duaDao().getAllOnce()
                .filter { audioEngine.checkAvailability(AudioCategory.DUA, it.audioFileName) != AudioAvailability.MISSING }

            val combined = buildList {
                dhikrPool.forEach { d -> add(Triple(d.id, d.text, AudioCategory.DHIKR to d.audioFileName)) }
                duaPool.forEach { u -> add(Triple(u.id, u.text, AudioCategory.DUA to u.audioFileName)) }
            }
            if (combined.isEmpty()) return@launch

            val chosen = if (combined.size == 1) {
                combined.first()
            } else if (snap.dhikrRandomMode) {
                val filtered = combined.filterNot { it.first == snap.lastDhikrIdShown }
                (if (filtered.isNotEmpty()) filtered else combined).random()
            } else {
                val idx = combined.indexOfFirst { it.first == snap.lastDhikrIdShown }
                combined[(idx + 1) % combined.size]
            }

            prefs.update { it.copy(lastDhikrIdShown = chosen.first) }

            var startedAudio = false
            if (snap.dhikrSoundMode == NotificationSoundMode.AUDIO) {
                val (cat, file) = chosen.third
                val notifFile = com.nooryawmak.data.model.IslamicConstants.DHIKR_NOTIFICATION_AUDIO_FILE
                val candidateFile = when {
                    audioEngine.checkAvailability(cat, file) != AudioAvailability.MISSING -> file
                    cat == AudioCategory.DHIKR &&
                        audioEngine.checkAvailability(AudioCategory.DHIKR, notifFile) != AudioAvailability.MISSING -> notifFile
                    else -> ""
                }
                if (candidateFile.isNotBlank()) {
                    startedAudio = audioEngine.play(cat, candidateFile, "تذكير: ${chosen.second}")
                }
            }

            val stopIntent = android.content.Intent(appContext, com.nooryawmak.domain.scheduler.StopAudioReceiver::class.java)
            val stopPendingIntent = android.app.PendingIntent.getBroadcast(
                appContext,
                2998,
                stopIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = NotificationCompat.Builder(appContext, NotificationChannels.CHANNEL_DHIKR)
                .setSmallIcon(R.drawable.ic_crescent_logo)
                .setContentTitle("اختبار تذكير نور يومك")
                .setContentText(chosen.second)
                .setStyle(NotificationCompat.BigTextStyle().bigText(chosen.second))
                .setAutoCancel(true)
                .setDeleteIntent(stopPendingIntent)

            if (startedAudio) {
                builder.addAction(0, "إيقاف الصوت", stopPendingIntent)
            }

            nm.notify(2099, builder.build())
            _statusMessage.value = "تم إرسال إشعار تجريبي للذكر بنجاح."
        }
    }

    fun updateWeeklyCreatorDua(enabled: Boolean, dayOfWeek: Int, hour: Int, minute: Int, soundMode: NotificationSoundMode) {
        viewModelScope.launch {
            prefs.update {
                it.copy(
                    weeklyCreatorDuaEnabled = enabled,
                    weeklyCreatorDuaDayOfWeek = dayOfWeek,
                    weeklyCreatorDuaHour = hour,
                    weeklyCreatorDuaMinute = minute,
                    weeklyCreatorDuaSoundMode = soundMode
                )
            }
            NoorSchedulers.scheduleWeeklyCreatorDua(appContext, prefs.getSnapshot())
        }
    }

    fun updateThemeAndFont(darkTheme: Boolean, fontScale: Float) {
        viewModelScope.launch {
            prefs.update { it.copy(isDarkTheme = darkTheme, arabicFontScale = fontScale) }
        }
    }

    fun playAudio(category: AudioCategory, fileName: String, title: String) {
        val played = audioEngine.play(category, fileName, title)
        if (played) {
            viewModelScope.launch {
                db.recentlyPlayedDao().upsert(
                    RecentlyPlayedEntity(
                        key = "${category.name}:$fileName",
                        category = category.name,
                        title = title,
                        fileName = fileName,
                        playedAtEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun audioAvailability(category: AudioCategory, fileName: String): AudioAvailability {
        return audioEngine.checkAvailability(category, fileName)
    }

    fun exportBackup(onResult: (String) -> Unit) {
        viewModelScope.launch {
            onResult(prefs.exportBackupJson())
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            prefs.resetDefaults()
            NoorSchedulers.rescheduleAll(appContext)
            _statusMessage.value = "تمت استعادة الإعدادات الافتراضية."
        }
    }

    override fun onCleared() {
        audioEngine.release()
        super.onCleared()
    }
}
