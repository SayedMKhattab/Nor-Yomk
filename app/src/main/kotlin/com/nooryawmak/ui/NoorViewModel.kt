package com.nooryawmak.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nooryawmak.data.local.db.DailyStatEntity
import com.nooryawmak.data.local.db.DhikrEntity
import com.nooryawmak.data.local.db.DuaEntity
import com.nooryawmak.data.local.db.HadithFavoriteEntity
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.db.PrayerPreferenceEntity
import com.nooryawmak.data.local.db.QuranBookmarkEntity
import com.nooryawmak.data.local.db.RecentlyPlayedEntity
import com.nooryawmak.data.local.prefs.AppSettings
import com.nooryawmak.data.local.prefs.AudioStoreItem
import com.nooryawmak.data.local.prefs.DEFAULT_TAP_SOUND_ID
import com.nooryawmak.data.local.prefs.MissionKind
import com.nooryawmak.data.local.prefs.MissionsDataStore
import com.nooryawmak.data.local.prefs.MissionsState
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.local.prefs.PageCoverSkinDefinition
import com.nooryawmak.data.local.prefs.SECRET_POINTS_AMOUNT
import com.nooryawmak.data.local.prefs.SECRET_POINTS_CODE
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.local.prefs.SunnahChallengeState
import com.nooryawmak.data.local.prefs.TasbihSkinDefinition
import com.nooryawmak.data.local.prefs.TasbihTapSoundDefinition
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
import com.nooryawmak.data.seed.MorningEveningKey
import com.nooryawmak.data.seed.PostPrayerAdhkarCatalog
import com.nooryawmak.data.seed.PostPrayerDhikrItem
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.audio.AudioPlaybackState
import com.nooryawmak.domain.audio.NoorAudioEngine
import com.nooryawmak.domain.audio.NoorBackgroundAudioService
import com.nooryawmak.domain.audio.TasbihTapSoundEngine
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.domain.lockscreen.LockScreenContentService
import com.nooryawmak.domain.location.LocationHelper
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import com.nooryawmak.domain.prayer.SunnahChallengeEvaluator
import com.nooryawmak.domain.scheduler.DhikrChannelAudit
import com.nooryawmak.domain.scheduler.NoorSchedulers
import com.nooryawmak.domain.scheduler.NotificationChannels
import com.nooryawmak.domain.scheduler.dispatchDhikrNotificationWithoutOverlap
import com.nooryawmak.widget.NoorPrayerWidgetProvider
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
    private val missionsStore = MissionsDataStore(appContext)
    private val repository = IslamicContentRepository(appContext, db)
    val audioEngine = NoorAudioEngine.getInstance(appContext)

    val settings: StateFlow<AppSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val missionsState: StateFlow<MissionsState> = missionsStore.stateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MissionsState())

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

    private val _tafsirs = MutableStateFlow<List<String>>(emptyList())
    val tafsirs: StateFlow<List<String>> = _tafsirs.asStateFlow()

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
            missionsStore.ensureDailyReset()
            _surahs.value = repository.loadQuranSurahs()
            _tafsirs.value = repository.loadQuranTafsirs()
            _hadiths.value = repository.loadHadiths()
            val snap = prefs.getSnapshot()
            _todaySchedule.value = repository.cacheMonthlyPrayerSchedule(snap)
            NoorSchedulers.rescheduleAll(appContext)
            NoorPrayerWidgetProvider.updateAll(appContext)
            LockScreenContentService.syncWithSettings(appContext, snap.lockScreenCardEnabled)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun incrementDhikr(dhikr: DhikrEntity) {
        val next = dhikr.currentCount + 1
        TasbihTapSoundEngine.playTap(
            soundId = missionsState.value.equippedTapSoundId,
            isCycleComplete = next == dhikr.customTarget
        )
        viewModelScope.launch {
            db.dhikrDao().updateProgress(dhikr.id, next, 1L)
            recordDailyDhikrStat(1)

            val linkedMission = NoorMissionsCatalog.dailyMissions.firstOrNull { it.linkedDhikrId == dhikr.id }
            if (linkedMission != null) {
                val awarded = missionsStore.advanceMission(linkedMission.id, 1)
                if (awarded != null) {
                    _statusMessage.value =
                        "تقبل الله ذكرك! أتممت \"${awarded.titleAr}\" وحصلت على ${awarded.rewardPoints} نقطة."
                }
            }
        }
    }

    fun incrementMission(missionId: String) {
        val def = NoorMissionsCatalog.dailyMissions.firstOrNull { it.id == missionId } ?: return
        if (missionsState.value.pausedMissionIds.contains(missionId)) {
            _statusMessage.value = "هذه المهمة متوقفة مؤقتاً، اضغط استئناف للمتابعة."
            return
        }
        if (def.kind == MissionKind.DHIKR) {
            val prevCount = missionsState.value.progressByMissionId[missionId] ?: 0
            TasbihTapSoundEngine.playTap(
                soundId = missionsState.value.equippedTapSoundId,
                isCycleComplete = prevCount + 1 == def.targetCount
            )
        }
        viewModelScope.launch {
            if (def.linkedDhikrId != null) {
                val matchingDhikr = adhkar.value.firstOrNull { it.id == def.linkedDhikrId }
                if (matchingDhikr != null) {
                    db.dhikrDao().updateProgress(matchingDhikr.id, matchingDhikr.currentCount + 1, 1L)
                }
                recordDailyDhikrStat(1)
            }
            val awarded = missionsStore.advanceMission(missionId, 1)
            if (awarded != null) {
                _statusMessage.value =
                    "بارك الله فيك! أتممت \"${awarded.titleAr}\" وحصلت على ${awarded.rewardPoints} نقطة."
            }
        }
    }

    fun completeDailyQuranMission() {
        viewModelScope.launch {
            val awarded = missionsStore.advanceMission("mission_quran_daily", 1)
            if (awarded != null) {
                _statusMessage.value =
                    "تقبل الله تلاوتك! أتممت ورد القرآن وحصلت على ${awarded.rewardPoints} نقطة."
            }
        }
    }

    fun toggleMissionPause(missionId: String) {
        viewModelScope.launch {
            missionsStore.togglePause(missionId)
        }
    }

    fun unlockStoreItem(item: AudioStoreItem) {
        viewModelScope.launch {
            val (_, msg) = missionsStore.unlockStoreItem(item)
            _statusMessage.value = msg
        }
    }

    fun tapTasbih() {
        val snapshot = missionsState.value
        val target = if (snapshot.tasbihMode == 99) 99 else 33
        val willComplete = snapshot.tasbihCount + 1 >= target
        TasbihTapSoundEngine.playTap(
            soundId = snapshot.equippedTapSoundId,
            isCycleComplete = willComplete
        )
        viewModelScope.launch {
            val completedMode = missionsStore.tapTasbih()
            recordDailyDhikrStat(1)
            val phrase = NoorSkinsCatalog.tasbihPhrases.firstOrNull {
                it.id == missionsState.value.tasbihPhraseId
            }
            phrase?.linkedMissionId?.let { missionId ->
                val awarded = missionsStore.advanceMission(missionId, 1)
                if (awarded != null) {
                    _statusMessage.value =
                        "تقبل الله ذكرك! أتممت \"${awarded.titleAr}\" وحصلت على ${awarded.rewardPoints} نقطة."
                }
            }
            if (completedMode == 99) {
                _statusMessage.value = "ما شاء الله! أتممت دورة ٩٩ تسبيحة وعاد العداد للصفر."
            } else if (completedMode == 33) {
                _statusMessage.value = "تقبل الله ذكرك! أتممت ٣٣ تسبيحة وعاد العداد للصفر."
            }
        }
    }

    fun setTasbihMode(mode: Int) {
        viewModelScope.launch {
            missionsStore.setTasbihMode(mode)
        }
    }

    fun setTasbihPhrase(phraseId: String) {
        viewModelScope.launch {
            missionsStore.setTasbihPhrase(phraseId)
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            missionsStore.resetTasbihCurrent()
            _statusMessage.value = "تم تصفير عداد السبحة الحالي."
        }
    }

    fun unlockTasbihSkin(skin: TasbihSkinDefinition) {
        viewModelScope.launch {
            val (_, msg) = missionsStore.unlockTasbihSkin(skin)
            _statusMessage.value = msg
        }
    }

    fun equipTasbihSkin(skinId: String) {
        viewModelScope.launch {
            missionsStore.equipTasbihSkin(skinId)
            _statusMessage.value = "تم تفعيل شكل السبحة."
        }
    }

    fun unlockPageSkin(skin: PageCoverSkinDefinition) {
        viewModelScope.launch {
            val (_, msg) = missionsStore.unlockPageSkin(skin)
            _statusMessage.value = msg
        }
    }

    fun equipPageSkin(skinId: String) {
        viewModelScope.launch {
            missionsStore.equipPageSkin(skinId)
            _statusMessage.value = "تم تفعيل غلاف الصفحات."
        }
    }

    fun previewTapSound(soundId: String) {
        if (soundId == "tap_silent") {
            _statusMessage.value = "هذا الخيار يكتم صوت نقرة التسبيح ويبقي الاهتزاز الخفيف."
            return
        }
        TasbihTapSoundEngine.playTap(soundId = soundId, isCycleComplete = false)
    }

    fun unlockTapSound(sound: TasbihTapSoundDefinition) {
        viewModelScope.launch {
            val (ok, msg) = missionsStore.unlockTapSound(sound)
            _statusMessage.value = msg
            if (ok && sound.id != "tap_silent") {
                TasbihTapSoundEngine.playTap(soundId = sound.id, isCycleComplete = false)
            }
        }
    }

    fun equipTapSound(soundId: String) {
        viewModelScope.launch {
            missionsStore.equipTapSound(soundId)
            if (soundId == "tap_silent") {
                _statusMessage.value = "تم كتم صوت نقرة التسبيح."
            } else {
                TasbihTapSoundEngine.playTap(soundId = soundId, isCycleComplete = false)
                _statusMessage.value = "تم تفعيل صوت التسبيح."
            }
        }
    }

    fun toggleMuteTapSound() {
        val current = missionsState.value.equippedTapSoundId
        val next = if (current == "tap_silent") DEFAULT_TAP_SOUND_ID else "tap_silent"
        equipTapSound(next)
    }

    fun checkSecretSearchCode(rawQuery: String): Boolean {
        if (rawQuery.trim() == SECRET_POINTS_CODE) {
            viewModelScope.launch {
                missionsStore.grantSecretPoints(SECRET_POINTS_AMOUNT)
                _statusMessage.value = "تمت إضافة ١,٠٠٠,٠٠٠ نقطة إلى رصيدك بنجاح!"
            }
            return true
        }
        return false
    }

    fun calculateScheduleForDate(date: LocalDate): PrayerDaySchedule {
        val snap = settings.value
        val method = CalculationMethod.entries.firstOrNull { it.id == snap.calculationMethodId }
            ?: CalculationMethod.EGYPTIAN
        return PrayerTimeCalculator.calculateDay(
            date = date,
            latitude = snap.latitude,
            longitude = snap.longitude,
            timeZoneId = snap.timeZoneId,
            method = method,
            cityName = snap.cityName
        )
    }

    fun incrementPostPrayerDhikr(prayer: PostPrayerKey, item: PostPrayerDhikrItem) {
        val key = PostPrayerAdhkarCatalog.progressKey(prayer, item.id)
        val curr = missionsState.value.postPrayerCounts[key] ?: 0
        val target = item.targetFor(prayer)
        if (curr < target) {
            TasbihTapSoundEngine.playTap(
                soundId = missionsState.value.equippedTapSoundId,
                isCycleComplete = curr + 1 >= target
            )
        }
        viewModelScope.launch {
            missionsStore.incrementPostPrayerDhikr(prayer, item)
            recordDailyDhikrStat(1)
        }
    }

    fun resetPostPrayer(prayer: PostPrayerKey) {
        viewModelScope.launch {
            missionsStore.resetPostPrayer(prayer)
        }
    }

    fun updateLastReadQuran(surahNumber: Int, ayahNumber: Int = 1) {
        viewModelScope.launch {
            prefs.update {
                it.copy(
                    lastReadSurah = surahNumber.coerceIn(1, 114),
                    lastReadAyah = ayahNumber.coerceAtLeast(1)
                )
            }
            missionsStore.advanceMission("mission_quran_daily", 1)
        }
    }

    fun acceptSunnahChallenge(targetDateIso: String, targetDayNameAr: String) {
        viewModelScope.launch {
            missionsStore.updateSunnahChallenge(targetDateIso, targetDayNameAr) {
                it.copy(accepted = true)
            }
            _statusMessage.value = "بارك الله فيك! تم تفعيل تحدي صيام $targetDayNameAr — نسأل الله لك القبول والإعانة."
        }
    }

    fun toggleSunnahPrayer(targetDateIso: String, targetDayNameAr: String, prayer: PostPrayerKey) {
        viewModelScope.launch {
            val awarded = missionsStore.updateSunnahChallenge(targetDateIso, targetDayNameAr) { state ->
                val updatedPrayers = state.prayersDone.toMutableMap().apply {
                    put(prayer.id, !(this[prayer.id] ?: false))
                }
                state.copy(accepted = true, prayersDone = updatedPrayers)
            }
            if (awarded) {
                _statusMessage.value = "ما شاء الله! أتممت تحدي $targetDayNameAr وحصلت على +${SunnahChallengeEvaluator.REWARD_POINTS} نقطة!"
            }
        }
    }

    fun toggleSunnahMorningEvening(targetDateIso: String, targetDayNameAr: String) {
        viewModelScope.launch {
            val awarded = missionsStore.updateSunnahChallenge(targetDateIso, targetDayNameAr) { state ->
                state.copy(accepted = true, morningEveningAdhkarDone = !state.morningEveningAdhkarDone)
            }
            if (awarded) {
                _statusMessage.value = "ما شاء الله! أتممت تحدي $targetDayNameAr وحصلت على +${SunnahChallengeEvaluator.REWARD_POINTS} نقطة!"
            }
        }
    }

    fun toggleSunnahPostPrayer(targetDateIso: String, targetDayNameAr: String) {
        viewModelScope.launch {
            val awarded = missionsStore.updateSunnahChallenge(targetDateIso, targetDayNameAr) { state ->
                state.copy(accepted = true, postPrayerAdhkarDone = !state.postPrayerAdhkarDone)
            }
            if (awarded) {
                _statusMessage.value = "ما شاء الله! أتممت تحدي $targetDayNameAr وحصلت على +${SunnahChallengeEvaluator.REWARD_POINTS} نقطة!"
            }
        }
    }

    fun toggleSunnahFasting(targetDateIso: String, targetDayNameAr: String) {
        viewModelScope.launch {
            val awarded = missionsStore.updateSunnahChallenge(targetDateIso, targetDayNameAr) { state ->
                state.copy(accepted = true, fastingDone = !state.fastingDone)
            }
            if (awarded) {
                _statusMessage.value = "ما شاء الله! أتممت تحدي $targetDayNameAr وحصلت على +${SunnahChallengeEvaluator.REWARD_POINTS} نقطة!"
            }
        }
    }

    private suspend fun recordDailyDhikrStat(delta: Int) {
        val todayIso = LocalDate.now().toString()
        val current = db.dailyStatDao().getByDate(todayIso)
        db.dailyStatDao().upsert(
            DailyStatEntity(
                dateIso = todayIso,
                dhikrCount = (current?.dhikrCount ?: 0) + delta,
                quranAyahsRead = current?.quranAyahsRead ?: 0,
                duaReadCount = current?.duaReadCount ?: 0
            )
        )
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
        NoorPrayerWidgetProvider.updateAll(appContext)
    }

    fun updateDhikrReminderSettings(
        enabled: Boolean,
        intervalMinutes: Int,
        startHour: Int,
        endHour: Int,
        randomMode: Boolean,
        soundMode: NotificationSoundMode,
        is24Hours: Boolean = settings.value.dhikrActive24Hours,
        startMinute: Int = settings.value.dhikrActiveStartMinute,
        endMinute: Int = settings.value.dhikrActiveEndMinute
    ) {
        viewModelScope.launch {
            val clamped = DhikrReminderSelector.clampInterval(intervalMinutes)
            val safeStartH = startHour.coerceIn(0, 23)
            val safeStartM = startMinute.coerceIn(0, 59)
            val safeEndH = endHour.coerceIn(0, 23)
            val safeEndM = endMinute.coerceIn(0, 59)
            prefs.update {
                it.copy(
                    dhikrRemindersEnabled = enabled,
                    dhikrIntervalMinutes = clamped,
                    dhikrActive24Hours = is24Hours,
                    dhikrActiveStartHour = safeStartH,
                    dhikrActiveStartMinute = safeStartM,
                    dhikrActiveEndHour = safeEndH,
                    dhikrActiveEndMinute = safeEndM,
                    dhikrRandomMode = randomMode,
                    dhikrSoundMode = soundMode
                )
            }
            val nextMs = NoorSchedulers.scheduleNextDhikrReminder(appContext, prefs.getSnapshot())
            if (enabled && nextMs > 0L) {
                val windowDesc = if (is24Hours) {
                    "طوال اليوم (24 ساعة)"
                } else {
                    "من ${DhikrReminderSelector.formatTimeArabic12h(safeStartH, safeStartM)} إلى ${DhikrReminderSelector.formatTimeArabic12h(safeEndH, safeEndM)}"
                }
                _statusMessage.value = "تم تحديث التذكير كل $clamped دقيقة ($windowDesc)."
            }
        }
    }

    fun updateLockScreenSettings(
        enabled: Boolean,
        fullScreenEnabled: Boolean,
        contentMode: String
    ) {
        viewModelScope.launch {
            val safeMode = when (contentMode) {
                "quran", "dhikr", "both" -> contentMode
                else -> "both"
            }
            prefs.update {
                it.copy(
                    lockScreenCardEnabled = enabled,
                    lockScreenFullScreenEnabled = fullScreenEnabled,
                    lockScreenContentMode = safeMode
                )
            }
            LockScreenContentService.syncWithSettings(appContext, enabled)
            _statusMessage.value = if (enabled) {
                "تم تفعيل عرض الآية أو الذكر كنص فقط فوق شاشة القفل دون أي خلفية أو إشعار."
            } else {
                "تم إيقاف عرض النص على شاشة القفل."
            }
        }
    }

    fun scheduleTestAdhan(prayer: PrayerName = PrayerName.FAJR) {
        viewModelScope.launch {
            val pref = db.prayerPreferenceDao().getAllOnce().firstOrNull { it.prayerId == prayer.id }
            val audioFile = pref?.audioFileName ?: prayer.defaultAdhanFile
            NoorSchedulers.scheduleTestAdhanInSeconds(
                context = appContext,
                prayer = prayer,
                audioFile = audioFile,
                delaySeconds = 10
            )
            _statusMessage.value = "سيُشغَّل اختبار الأذان في الخلفية بعد 10 ثوانٍ — يمكنك قفل الشاشة للتجربة."
        }
    }

    fun stopAllAudio() {
        NoorBackgroundAudioService.stopPlayback(appContext)
        audioEngine.stop()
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

            val (cat, file) = chosen.third
            dispatchDhikrNotificationWithoutOverlap(
                context = appContext,
                title = "اختبار تذكير نور يومك",
                bodyText = chosen.second,
                category = cat,
                audioFileName = file,
                soundMode = if (snap.dhikrSoundMode == NotificationSoundMode.DISABLED) NotificationSoundMode.AUDIO else snap.dhikrSoundMode,
                notificationId = 2099
            )
            _statusMessage.value = "تم إرسال إشعار تجريبي للذكر بصوت مخصص دون تداخل."
        }
    }

    fun inspectNotificationChannels(): DhikrChannelAudit {
        return NotificationChannels.inspectDhikrChannelState(appContext)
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

    fun updateMorningAdhkarSchedule(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val safeH = hour.coerceIn(0, 23)
            val safeM = minute.coerceIn(0, 59)
            prefs.update {
                it.copy(
                    morningAdhkarEnabled = enabled,
                    morningAdhkarHour = safeH,
                    morningAdhkarMinute = safeM
                )
            }
            NoorSchedulers.scheduleMorningEveningAdhkar(appContext, prefs.getSnapshot())
            _statusMessage.value = if (enabled) {
                "سيتم تشغيل أذكار الصباح تلقائياً الساعة ${DhikrReminderSelector.formatTimeArabic12h(safeH, safeM)}."
            } else {
                "تم إيقاف التشغيل التلقائي لأذكار الصباح."
            }
        }
    }

    fun updateEveningAdhkarSchedule(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val safeH = hour.coerceIn(0, 23)
            val safeM = minute.coerceIn(0, 59)
            prefs.update {
                it.copy(
                    eveningAdhkarEnabled = enabled,
                    eveningAdhkarHour = safeH,
                    eveningAdhkarMinute = safeM
                )
            }
            NoorSchedulers.scheduleMorningEveningAdhkar(appContext, prefs.getSnapshot())
            _statusMessage.value = if (enabled) {
                "سيتم تشغيل أذكار المساء تلقائياً الساعة ${DhikrReminderSelector.formatTimeArabic12h(safeH, safeM)}."
            } else {
                "تم إيقاف التشغيل التلقائي لأذكار المساء."
            }
        }
    }

    fun playMorningEveningAudio(key: MorningEveningKey) {
        playAudio(AudioCategory.DHIKR, key.audioFileName, key.labelAr)
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            val current = settings.value
            prefs.update { it.copy(isDarkTheme = !current.isDarkTheme) }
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
