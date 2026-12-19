package com.nooryawmak.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.NotificationSoundMode
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.data.model.QiyamConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.time.DayOfWeek

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_settings")

@Serializable
data class AppSettings(
    val language: String = "ar",
    val isDarkTheme: Boolean = false,
    val arabicFontScale: Float = 1.0f,
    val hasCompletedLocationOnboarding: Boolean = false,
    val cityName: String = "القاهرة، مصر",
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val timeZoneId: String = "Africa/Cairo",
    val calculationMethodId: String = CalculationMethod.EGYPTIAN.id,
    val dhikrRemindersEnabled: Boolean = true,
    val dhikrIntervalMinutes: Int = 15,
    val dhikrActive24Hours: Boolean = false,
    val dhikrActiveStartHour: Int = 6,
    val dhikrActiveStartMinute: Int = 0,
    val dhikrActiveEndHour: Int = 22,
    val dhikrActiveEndMinute: Int = 0,
    val nextDhikrTriggerEpochMs: Long = 0L,
    val dhikrRandomMode: Boolean = true,
    val lastDhikrIdShown: String = "",
    val dhikrSoundMode: NotificationSoundMode = NotificationSoundMode.AUDIO,
    val dailyDhikrGoal: Int = 100,
    val qiyamConfig: QiyamConfig = QiyamConfig(),
    val quranDailyEnabled: Boolean = true,
    val quranDailyHour: Int = 9,
    val quranDailyMinute: Int = 0,
    val quranSoundMode: NotificationSoundMode = NotificationSoundMode.AUDIO,
    val includeQuranInRandomReminders: Boolean = false,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val weeklyCreatorDuaEnabled: Boolean = true,
    val weeklyCreatorDuaDayOfWeek: Int = DayOfWeek.FRIDAY.value,
    val weeklyCreatorDuaHour: Int = 14,
    val weeklyCreatorDuaMinute: Int = 0,
    val weeklyCreatorDuaSoundMode: NotificationSoundMode = NotificationSoundMode.AUDIO,
    val lastWeeklyCreatorDuaSentEpochWeek: Long = -1L,
    val duaSoundMode: NotificationSoundMode = NotificationSoundMode.AUDIO,
    val lockScreenCardEnabled: Boolean = true,
    val lockScreenFullScreenEnabled: Boolean = false,
    val lockScreenContentMode: String = "both", // "both", "quran", "dhikr"
    val lastLockScreenItemId: String = "",
    val morningAdhkarEnabled: Boolean = true,
    val morningAdhkarHour: Int = 6,
    val morningAdhkarMinute: Int = 0,
    val eveningAdhkarEnabled: Boolean = true,
    val eveningAdhkarHour: Int = 18,
    val eveningAdhkarMinute: Int = 0
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ONBOARDED = booleanPreferencesKey("location_onboarded")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE = stringPreferencesKey("timezone")
        val CALC_METHOD = stringPreferencesKey("calc_method")

        val DHIKR_ENABLED = booleanPreferencesKey("dhikr_enabled")
        val DHIKR_INTERVAL = intPreferencesKey("dhikr_interval")
        val DHIKR_ACTIVE_24H = booleanPreferencesKey("dhikr_active_24h")
        val DHIKR_START_HOUR = intPreferencesKey("dhikr_start_hour")
        val DHIKR_START_MINUTE = intPreferencesKey("dhikr_start_minute")
        val DHIKR_END_HOUR = intPreferencesKey("dhikr_end_hour")
        val DHIKR_END_MINUTE = intPreferencesKey("dhikr_end_minute")
        val DHIKR_NEXT_TRIGGER_MS = longPreferencesKey("dhikr_next_trigger_ms")
        val DHIKR_RANDOM = booleanPreferencesKey("dhikr_random")
        val LAST_DHIKR_ID = stringPreferencesKey("last_dhikr_id")
        val DHIKR_SOUND = stringPreferencesKey("dhikr_sound")
        val DAILY_DHIKR_GOAL = intPreferencesKey("daily_dhikr_goal")

        val QIYAM_ENABLED = booleanPreferencesKey("qiyam_enabled")
        val QIYAM_HOUR = intPreferencesKey("qiyam_hour")
        val QIYAM_MINUTE = intPreferencesKey("qiyam_minute")
        val QIYAM_MODE = stringPreferencesKey("qiyam_mode")

        val QURAN_DAILY_ENABLED = booleanPreferencesKey("quran_daily_enabled")
        val QURAN_DAILY_HOUR = intPreferencesKey("quran_daily_hour")
        val QURAN_DAILY_MINUTE = intPreferencesKey("quran_daily_minute")
        val QURAN_SOUND = stringPreferencesKey("quran_sound")
        val QURAN_IN_RANDOM = booleanPreferencesKey("quran_in_random")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")

        val WEEKLY_CREATOR_ENABLED = booleanPreferencesKey("weekly_creator_enabled")
        val WEEKLY_CREATOR_DAY = intPreferencesKey("weekly_creator_day")
        val WEEKLY_CREATOR_HOUR = intPreferencesKey("weekly_creator_hour")
        val WEEKLY_CREATOR_MINUTE = intPreferencesKey("weekly_creator_minute")
        val WEEKLY_CREATOR_SOUND = stringPreferencesKey("weekly_creator_sound")
        val WEEKLY_CREATOR_LAST_WEEK = longPreferencesKey("weekly_creator_last_week")
        val DUA_SOUND = stringPreferencesKey("dua_sound")

        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
        val LOCK_SCREEN_FULLSCREEN = booleanPreferencesKey("lock_screen_fullscreen")
        val LOCK_SCREEN_MODE = stringPreferencesKey("lock_screen_mode")
        val LOCK_SCREEN_LAST_ID = stringPreferencesKey("lock_screen_last_id")

        val MORNING_ADHKAR_ENABLED = booleanPreferencesKey("morning_adhkar_enabled")
        val MORNING_ADHKAR_HOUR = intPreferencesKey("morning_adhkar_hour")
        val MORNING_ADHKAR_MINUTE = intPreferencesKey("morning_adhkar_minute")
        val EVENING_ADHKAR_ENABLED = booleanPreferencesKey("evening_adhkar_enabled")
        val EVENING_ADHKAR_HOUR = intPreferencesKey("evening_adhkar_hour")
        val EVENING_ADHKAR_MINUTE = intPreferencesKey("evening_adhkar_minute")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            language = prefs[Keys.LANGUAGE] ?: "ar",
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            arabicFontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.55f),
            hasCompletedLocationOnboarding = prefs[Keys.ONBOARDED] ?: false,
            cityName = prefs[Keys.CITY_NAME] ?: "القاهرة، مصر",
            latitude = prefs[Keys.LATITUDE] ?: 30.0444,
            longitude = prefs[Keys.LONGITUDE] ?: 31.2357,
            timeZoneId = prefs[Keys.TIMEZONE] ?: "Africa/Cairo",
            calculationMethodId = prefs[Keys.CALC_METHOD] ?: CalculationMethod.EGYPTIAN.id,
            dhikrRemindersEnabled = prefs[Keys.DHIKR_ENABLED] ?: true,
            dhikrIntervalMinutes = (prefs[Keys.DHIKR_INTERVAL] ?: 15).coerceIn(1, 60),
            dhikrActive24Hours = prefs[Keys.DHIKR_ACTIVE_24H] ?: false,
            dhikrActiveStartHour = (prefs[Keys.DHIKR_START_HOUR] ?: 6).coerceIn(0, 23),
            dhikrActiveStartMinute = (prefs[Keys.DHIKR_START_MINUTE] ?: 0).coerceIn(0, 59),
            dhikrActiveEndHour = (prefs[Keys.DHIKR_END_HOUR] ?: 22).coerceIn(0, 23),
            dhikrActiveEndMinute = (prefs[Keys.DHIKR_END_MINUTE] ?: 0).coerceIn(0, 59),
            nextDhikrTriggerEpochMs = prefs[Keys.DHIKR_NEXT_TRIGGER_MS] ?: 0L,
            dhikrRandomMode = prefs[Keys.DHIKR_RANDOM] ?: true,
            lastDhikrIdShown = prefs[Keys.LAST_DHIKR_ID] ?: "",
            dhikrSoundMode = parseSound(prefs[Keys.DHIKR_SOUND]),
            dailyDhikrGoal = prefs[Keys.DAILY_DHIKR_GOAL] ?: 100,
            qiyamConfig = QiyamConfig(
                enabled = prefs[Keys.QIYAM_ENABLED] ?: false,
                hour = prefs[Keys.QIYAM_HOUR] ?: 3,
                minute = prefs[Keys.QIYAM_MINUTE] ?: 30,
                mode = parsePrayerMode(prefs[Keys.QIYAM_MODE])
            ),
            quranDailyEnabled = prefs[Keys.QURAN_DAILY_ENABLED] ?: true,
            quranDailyHour = prefs[Keys.QURAN_DAILY_HOUR] ?: 9,
            quranDailyMinute = prefs[Keys.QURAN_DAILY_MINUTE] ?: 0,
            quranSoundMode = parseSound(prefs[Keys.QURAN_SOUND]),
            includeQuranInRandomReminders = prefs[Keys.QURAN_IN_RANDOM] ?: false,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            weeklyCreatorDuaEnabled = prefs[Keys.WEEKLY_CREATOR_ENABLED] ?: true,
            weeklyCreatorDuaDayOfWeek = prefs[Keys.WEEKLY_CREATOR_DAY] ?: DayOfWeek.FRIDAY.value,
            weeklyCreatorDuaHour = prefs[Keys.WEEKLY_CREATOR_HOUR] ?: 14,
            weeklyCreatorDuaMinute = prefs[Keys.WEEKLY_CREATOR_MINUTE] ?: 0,
            weeklyCreatorDuaSoundMode = parseSound(prefs[Keys.WEEKLY_CREATOR_SOUND]),
            lastWeeklyCreatorDuaSentEpochWeek = prefs[Keys.WEEKLY_CREATOR_LAST_WEEK] ?: -1L,
            duaSoundMode = parseSound(prefs[Keys.DUA_SOUND]),
            lockScreenCardEnabled = prefs[Keys.LOCK_SCREEN_ENABLED] ?: true,
            lockScreenFullScreenEnabled = prefs[Keys.LOCK_SCREEN_FULLSCREEN] ?: false,
            lockScreenContentMode = parseLockMode(prefs[Keys.LOCK_SCREEN_MODE]),
            lastLockScreenItemId = prefs[Keys.LOCK_SCREEN_LAST_ID] ?: "",
            morningAdhkarEnabled = prefs[Keys.MORNING_ADHKAR_ENABLED] ?: true,
            morningAdhkarHour = (prefs[Keys.MORNING_ADHKAR_HOUR] ?: 6).coerceIn(0, 23),
            morningAdhkarMinute = (prefs[Keys.MORNING_ADHKAR_MINUTE] ?: 0).coerceIn(0, 59),
            eveningAdhkarEnabled = prefs[Keys.EVENING_ADHKAR_ENABLED] ?: true,
            eveningAdhkarHour = (prefs[Keys.EVENING_ADHKAR_HOUR] ?: 18).coerceIn(0, 23),
            eveningAdhkarMinute = (prefs[Keys.EVENING_ADHKAR_MINUTE] ?: 0).coerceIn(0, 59)
        )
    }

    suspend fun getSnapshot(): AppSettings = settingsFlow.first()

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(getSnapshot())
        writeSnapshot(updated)
    }

    suspend fun writeSnapshot(s: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = s.language
            prefs[Keys.DARK_THEME] = s.isDarkTheme
            prefs[Keys.FONT_SCALE] = s.arabicFontScale.coerceIn(0.85f, 1.55f)
            prefs[Keys.ONBOARDED] = s.hasCompletedLocationOnboarding
            prefs[Keys.CITY_NAME] = s.cityName
            prefs[Keys.LATITUDE] = s.latitude
            prefs[Keys.LONGITUDE] = s.longitude
            prefs[Keys.TIMEZONE] = s.timeZoneId
            prefs[Keys.CALC_METHOD] = s.calculationMethodId
            prefs[Keys.DHIKR_ENABLED] = s.dhikrRemindersEnabled
            prefs[Keys.DHIKR_INTERVAL] = s.dhikrIntervalMinutes.coerceIn(1, 60)
            prefs[Keys.DHIKR_ACTIVE_24H] = s.dhikrActive24Hours
            prefs[Keys.DHIKR_START_HOUR] = s.dhikrActiveStartHour.coerceIn(0, 23)
            prefs[Keys.DHIKR_START_MINUTE] = s.dhikrActiveStartMinute.coerceIn(0, 59)
            prefs[Keys.DHIKR_END_HOUR] = s.dhikrActiveEndHour.coerceIn(0, 23)
            prefs[Keys.DHIKR_END_MINUTE] = s.dhikrActiveEndMinute.coerceIn(0, 59)
            prefs[Keys.DHIKR_NEXT_TRIGGER_MS] = s.nextDhikrTriggerEpochMs
            prefs[Keys.DHIKR_RANDOM] = s.dhikrRandomMode
            prefs[Keys.LAST_DHIKR_ID] = s.lastDhikrIdShown
            prefs[Keys.DHIKR_SOUND] = s.dhikrSoundMode.name
            prefs[Keys.DAILY_DHIKR_GOAL] = s.dailyDhikrGoal.coerceAtLeast(10)
            prefs[Keys.QIYAM_ENABLED] = s.qiyamConfig.enabled
            prefs[Keys.QIYAM_HOUR] = s.qiyamConfig.hour
            prefs[Keys.QIYAM_MINUTE] = s.qiyamConfig.minute
            prefs[Keys.QIYAM_MODE] = s.qiyamConfig.mode.name
            prefs[Keys.QURAN_DAILY_ENABLED] = s.quranDailyEnabled
            prefs[Keys.QURAN_DAILY_HOUR] = s.quranDailyHour
            prefs[Keys.QURAN_DAILY_MINUTE] = s.quranDailyMinute
            prefs[Keys.QURAN_SOUND] = s.quranSoundMode.name
            prefs[Keys.QURAN_IN_RANDOM] = s.includeQuranInRandomReminders
            prefs[Keys.LAST_READ_SURAH] = s.lastReadSurah
            prefs[Keys.LAST_READ_AYAH] = s.lastReadAyah
            prefs[Keys.WEEKLY_CREATOR_ENABLED] = s.weeklyCreatorDuaEnabled
            prefs[Keys.WEEKLY_CREATOR_DAY] = s.weeklyCreatorDuaDayOfWeek
            prefs[Keys.WEEKLY_CREATOR_HOUR] = s.weeklyCreatorDuaHour
            prefs[Keys.WEEKLY_CREATOR_MINUTE] = s.weeklyCreatorDuaMinute
            prefs[Keys.WEEKLY_CREATOR_SOUND] = s.weeklyCreatorDuaSoundMode.name
            prefs[Keys.WEEKLY_CREATOR_LAST_WEEK] = s.lastWeeklyCreatorDuaSentEpochWeek
            prefs[Keys.DUA_SOUND] = s.duaSoundMode.name
            prefs[Keys.LOCK_SCREEN_ENABLED] = s.lockScreenCardEnabled
            prefs[Keys.LOCK_SCREEN_FULLSCREEN] = s.lockScreenFullScreenEnabled
            prefs[Keys.LOCK_SCREEN_MODE] = parseLockMode(s.lockScreenContentMode)
            prefs[Keys.LOCK_SCREEN_LAST_ID] = s.lastLockScreenItemId
            prefs[Keys.MORNING_ADHKAR_ENABLED] = s.morningAdhkarEnabled
            prefs[Keys.MORNING_ADHKAR_HOUR] = s.morningAdhkarHour.coerceIn(0, 23)
            prefs[Keys.MORNING_ADHKAR_MINUTE] = s.morningAdhkarMinute.coerceIn(0, 59)
            prefs[Keys.EVENING_ADHKAR_ENABLED] = s.eveningAdhkarEnabled
            prefs[Keys.EVENING_ADHKAR_HOUR] = s.eveningAdhkarHour.coerceIn(0, 23)
            prefs[Keys.EVENING_ADHKAR_MINUTE] = s.eveningAdhkarMinute.coerceIn(0, 59)
        }
    }

    suspend fun resetDefaults() {
        writeSnapshot(AppSettings())
    }

    private fun parseSound(raw: String?): NotificationSoundMode {
        return NotificationSoundMode.entries.firstOrNull { it.name == raw } ?: NotificationSoundMode.AUDIO
    }

    private fun parsePrayerMode(raw: String?): PrayerNotificationMode {
        return PrayerNotificationMode.entries.firstOrNull { it.name == raw }
            ?: PrayerNotificationMode.NORMAL_SOUND
    }

    private fun parseLockMode(raw: String?): String {
        return when (raw) {
            "quran", "dhikr", "both" -> raw
            else -> "both"
        }
    }
}
