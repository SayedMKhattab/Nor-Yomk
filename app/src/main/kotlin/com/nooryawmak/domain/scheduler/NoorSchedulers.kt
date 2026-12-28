package com.nooryawmak.domain.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.nooryawmak.MainActivity
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.prefs.AppSettings
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.PrayerDaySchedule
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import kotlinx.coroutines.runBlocking
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

object NoorSchedulers {

    private const val REQ_ADHAN_BASE = 1000
    private const val REQ_ADHAN_TEST = 1099
    private const val REQ_DHIKR = 2001
    private const val REQ_QIYAM = 3001
    private const val REQ_QURAN = 4001
    private const val REQ_WEEKLY_CREATOR = 5001
    private const val REQ_MORNING_ADHKAR = 6001
    private const val REQ_EVENING_ADHKAR = 6002

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_PRAYER_MODE = "extra_prayer_mode"
    const val EXTRA_AUDIO_FILE = "extra_audio_file"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_ME_TYPE = "extra_me_type"

    fun resolveZone(settings: AppSettings): ZoneId {
        return runCatching { ZoneId.of(settings.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
    }

    fun rescheduleAll(context: Context) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val zone = resolveZone(settings)
        val schedule = getOrCalculateSchedule(context, db, settings, LocalDate.now(zone))

        scheduleAllPrayers(context, db, settings, schedule)
        scheduleNextDhikrReminder(context, settings)
        scheduleQiyam(context, settings, schedule)
        scheduleDailyQuranVerse(context, settings)
        scheduleWeeklyCreatorDua(context, settings)
        scheduleMorningEveningAdhkar(context, settings)
    }

    fun ensureAlarmsHealthy(context: Context) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val zone = resolveZone(settings)
        val schedule = getOrCalculateSchedule(context, db, settings, LocalDate.now(zone))

        // Always keep prayer alarms fresh against exact-alarm permission changes or DST/timezone drift
        scheduleAllPrayers(context, db, settings, schedule)

        if (settings.dhikrRemindersEnabled) {
            val nowMs = System.currentTimeMillis()
            val nextMs = settings.nextDhikrTriggerEpochMs
            // Reschedule immediately if missing or overdue (e.g., killed by OEM battery manager)
            if (nextMs <= nowMs) {
                scheduleNextDhikrReminder(context, settings)
            }
        }
        scheduleQiyam(context, settings, schedule)
        scheduleDailyQuranVerse(context, settings)
        scheduleWeeklyCreatorDua(context, settings)
        scheduleMorningEveningAdhkar(context, settings)
    }

    fun getOrCalculateSchedule(
        context: Context,
        db: NoorDatabase,
        settings: AppSettings,
        date: LocalDate
    ): PrayerDaySchedule {
        val cached = runBlocking { db.prayerScheduleDao().getByDate(date.toString()) }
        if (cached != null &&
            cached.calculationMethodId == settings.calculationMethodId &&
            cached.cityName == settings.cityName
        ) {
            return PrayerDaySchedule(
                dateIso = cached.dateIso,
                fajrMinutes = cached.fajrMinutes,
                sunriseMinutes = cached.sunriseMinutes,
                dhuhrMinutes = cached.dhuhrMinutes,
                asrMinutes = cached.asrMinutes,
                maghribMinutes = cached.maghribMinutes,
                ishaMinutes = cached.ishaMinutes,
                calculationMethodId = cached.calculationMethodId,
                cityName = cached.cityName
            )
        }
        val method = CalculationMethod.entries.firstOrNull { it.id == settings.calculationMethodId }
            ?: CalculationMethod.EGYPTIAN
        return PrayerTimeCalculator.calculateDay(
            date = date,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneId = settings.timeZoneId,
            method = method,
            cityName = settings.cityName
        )
    }

    fun isDhikrPausedByPrayer(
        context: Context,
        settings: AppSettings,
        epochMs: Long = System.currentTimeMillis()
    ): Boolean {
        val db = NoorDatabase.getInstance(context)
        val zone = resolveZone(settings)
        return PrayerDhikrPausePolicy.isDhikrPausedAt(epochMs, zone) { date ->
            getOrCalculateSchedule(context, db, settings, date)
        }
    }

    fun scheduleAllPrayers(
        context: Context,
        db: NoorDatabase,
        settings: AppSettings,
        todaySchedule: PrayerDaySchedule
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val zone = resolveZone(settings)
        val now = ZonedDateTime.now(zone)
        val prefsMap = runBlocking { db.prayerPreferenceDao().getAllOnce().associateBy { it.prayerId } }
        val method = CalculationMethod.entries.firstOrNull { it.id == settings.calculationMethodId }
            ?: CalculationMethod.EGYPTIAN

        PrayerName.entries.forEachIndexed { index, prayer ->
            val pref = prefsMap[prayer.id]
            val mode = pref?.let {
                PrayerNotificationMode.entries.firstOrNull { m -> m.name == it.mode }
            } ?: prayer.defaultMode
            val audioFile = pref?.audioFileName ?: prayer.defaultAdhanFile

            val requestCode = REQ_ADHAN_BASE + index
            val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_ID, prayer.id)
                putExtra(EXTRA_PRAYER_MODE, mode.name)
                putExtra(EXTRA_AUDIO_FILE, audioFile)
                putExtra(EXTRA_IS_TEST, false)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pi)
            if (mode == PrayerNotificationMode.DISABLED) return@forEachIndexed

            val todayMins = todaySchedule.minutesFor(prayer)
            var triggerTime = now.toLocalDate()
                .atTime(todayMins / 60, todayMins % 60)
                .atZone(zone)

            if (!triggerTime.isAfter(now)) {
                val tomorrow = now.toLocalDate().plusDays(1)
                val tomorrowSchedule = PrayerTimeCalculator.calculateDay(
                    tomorrow, settings.latitude, settings.longitude, settings.timeZoneId, method, settings.cityName
                )
                val tomorrowMins = tomorrowSchedule.minutesFor(prayer)
                triggerTime = tomorrow.atTime(tomorrowMins / 60, tomorrowMins % 60).atZone(zone)
            }

            setAlarmClockCompat(context, alarmManager, triggerTime.toInstant().toEpochMilli(), pi)
        }
    }

    fun scheduleTestAdhanInSeconds(
        context: Context,
        prayer: PrayerName = PrayerName.FAJR,
        audioFile: String = prayer.defaultAdhanFile,
        delaySeconds: Int = 10
    ): Long {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + delaySeconds.coerceIn(5, 60) * 1000L
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayer.id)
            putExtra(EXTRA_PRAYER_MODE, PrayerNotificationMode.FULL_ADHAN.name)
            putExtra(EXTRA_AUDIO_FILE, audioFile)
            putExtra(EXTRA_IS_TEST, true)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_ADHAN_TEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        setAlarmClockCompat(context, alarmManager, triggerAt, pi)
        return triggerAt
    }

    fun scheduleNextDhikrReminder(context: Context, settings: AppSettings): Long {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = SettingsDataStore(context)
        val intent = Intent(context, DhikrAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DHIKR,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Always cancel previous PendingIntent first to guarantee zero duplicate Dhikr alarms
        alarmManager.cancel(pi)
        if (!settings.dhikrRemindersEnabled) {
            runBlocking { prefs.update { it.copy(nextDhikrTriggerEpochMs = 0L) } }
            return 0L
        }

        val db = NoorDatabase.getInstance(context)
        val zone = resolveZone(settings)
        val intervalMins = DhikrReminderSelector.clampInterval(settings.dhikrIntervalMinutes)
        val nextPlan = PrayerDhikrPausePolicy.computeNextEligibleTrigger(
            nowEpochMs = System.currentTimeMillis(),
            intervalMinutes = intervalMins,
            zone = zone,
            scheduleProvider = { date -> getOrCalculateSchedule(context, db, settings, date) },
            activeWindowAdjuster = { candidateMs ->
                val zdt = Instant.ofEpochMilli(candidateMs).atZone(zone)
                val adjusted = DhikrReminderSelector.advanceToNextActiveWindow(
                    candidate = zdt,
                    startHour = settings.dhikrActiveStartHour,
                    startMinute = settings.dhikrActiveStartMinute,
                    endHour = settings.dhikrActiveEndHour,
                    endMinute = settings.dhikrActiveEndMinute,
                    is24Hours = settings.dhikrActive24Hours
                )
                adjusted.toInstant().toEpochMilli()
            }
        )

        // Use AlarmClock scheduling so Dhikr reminders fire reliably with the screen OFF
        // even during deep Doze or aggressive OEM battery optimization (Oppo/Realme/Xiaomi/Samsung).
        setAlarmClockCompat(context, alarmManager, nextPlan.triggerAtEpochMs, pi)
        runBlocking { prefs.update { it.copy(nextDhikrTriggerEpochMs = nextPlan.triggerAtEpochMs) } }
        return nextPlan.triggerAtEpochMs
    }

    fun scheduleQiyam(context: Context, settings: AppSettings, schedule: PrayerDaySchedule) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, QiyamAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_QIYAM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)

        val qiyam = settings.qiyamConfig
        if (!qiyam.enabled || qiyam.mode == PrayerNotificationMode.DISABLED) return

        val validation = QiyamTimeValidator.validateAgainstSchedule(qiyam.hour, qiyam.minute, schedule)
        if (!validation.isValid) return

        val zone = resolveZone(settings)
        val now = ZonedDateTime.now(zone)
        var target = now.toLocalDate().atTime(qiyam.hour, qiyam.minute).atZone(zone)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        setAlarmClockCompat(context, alarmManager, target.toInstant().toEpochMilli(), pi)
    }

    fun scheduleDailyQuranVerse(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, QuranDailyReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_QURAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        if (!settings.quranDailyEnabled) return

        val zone = resolveZone(settings)
        val now = ZonedDateTime.now(zone)
        var target = now.toLocalDate().atTime(settings.quranDailyHour, settings.quranDailyMinute).atZone(zone)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        setExactAlarmCompat(alarmManager, target.toInstant().toEpochMilli(), pi)
    }

    fun scheduleWeeklyCreatorDua(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WeeklyCreatorDuaReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_WEEKLY_CREATOR,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        if (!settings.weeklyCreatorDuaEnabled) return

        val zone = resolveZone(settings)
        val now = ZonedDateTime.now(zone)
        val desiredDay = DayOfWeek.of(settings.weeklyCreatorDuaDayOfWeek.coerceIn(1, 7))
        val desiredTime = LocalTime.of(
            settings.weeklyCreatorDuaHour.coerceIn(0, 23),
            settings.weeklyCreatorDuaMinute.coerceIn(0, 59)
        )
        var nextTrigger = now.with(TemporalAdjusters.nextOrSame(desiredDay))
            .withHour(desiredTime.hour)
            .withMinute(desiredTime.minute)
            .withSecond(0)
            .withNano(0)
        if (!nextTrigger.isAfter(now)) {
            nextTrigger = nextTrigger.plusWeeks(1)
        }
        setExactAlarmCompat(alarmManager, nextTrigger.toInstant().toEpochMilli(), pi)
    }

    fun scheduleMorningEveningAdhkar(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val zone = resolveZone(settings)
        val now = ZonedDateTime.now(zone)

        scheduleSingleDailyAdhkar(
            context = context,
            alarmManager = alarmManager,
            requestCode = REQ_MORNING_ADHKAR,
            type = "morning",
            enabled = settings.morningAdhkarEnabled,
            hour = settings.morningAdhkarHour.coerceIn(0, 23),
            minute = settings.morningAdhkarMinute.coerceIn(0, 59),
            now = now,
            zone = zone
        )
        scheduleSingleDailyAdhkar(
            context = context,
            alarmManager = alarmManager,
            requestCode = REQ_EVENING_ADHKAR,
            type = "evening",
            enabled = settings.eveningAdhkarEnabled,
            hour = settings.eveningAdhkarHour.coerceIn(0, 23),
            minute = settings.eveningAdhkarMinute.coerceIn(0, 59),
            now = now,
            zone = zone
        )
    }

    private fun scheduleSingleDailyAdhkar(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        type: String,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        now: ZonedDateTime,
        zone: ZoneId
    ) {
        val intent = Intent(context, MorningEveningAdhkarReceiver::class.java).apply {
            putExtra(EXTRA_ME_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        if (!enabled) return

        var target = now.toLocalDate().atTime(hour, minute).atZone(zone)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        setAlarmClockCompat(context, alarmManager, target.toInstant().toEpochMilli(), pi)
    }

    private fun setAlarmClockCompat(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pi: PendingIntent
    ) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            val showIntent = PendingIntent.getActivity(
                context,
                REQ_ADHAN_BASE + 90,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            val scheduled = runCatching {
                alarmManager.setAlarmClock(info, pi)
                true
            }.getOrDefault(false)
            if (scheduled) return
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    private fun setExactAlarmCompat(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            val scheduled = runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                true
            }.getOrDefault(false)
            if (scheduled) return
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }
}
