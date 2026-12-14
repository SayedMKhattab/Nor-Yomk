package com.nooryawmak.domain.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

object NoorSchedulers {

    private const val REQ_ADHAN_BASE = 1000
    private const val REQ_DHIKR = 2001
    private const val REQ_QIYAM = 3001
    private const val REQ_QURAN = 4001
    private const val REQ_WEEKLY_CREATOR = 5001

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_PRAYER_MODE = "extra_prayer_mode"
    const val EXTRA_AUDIO_FILE = "extra_audio_file"

    fun resolveZone(settings: AppSettings): ZoneId {
        return runCatching { ZoneId.of(settings.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
    }

    fun rescheduleAll(context: Context) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val schedule = getOrCalculateSchedule(context, db, settings, LocalDate.now())

        scheduleAllPrayers(context, db, settings, schedule)
        scheduleNextDhikrReminder(context, settings)
        scheduleQiyam(context, settings, schedule)
        scheduleDailyQuranVerse(context, settings)
        scheduleWeeklyCreatorDua(context, settings)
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

            setExactAlarmCompat(alarmManager, triggerTime.toInstant().toEpochMilli(), pi)
        }
    }

    fun scheduleNextDhikrReminder(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DhikrAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DHIKR,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Always cancel previous PendingIntent first to guarantee zero duplicate Dhikr alarms
        alarmManager.cancel(pi)
        if (!settings.dhikrRemindersEnabled) return

        val db = NoorDatabase.getInstance(context)
        val zone = resolveZone(settings)
        val intervalMins = DhikrReminderSelector.clampInterval(settings.dhikrIntervalMinutes)
        val nextPlan = PrayerDhikrPausePolicy.computeNextEligibleTrigger(
            nowEpochMs = System.currentTimeMillis(),
            intervalMinutes = intervalMins,
            zone = zone,
            scheduleProvider = { date -> getOrCalculateSchedule(context, db, settings, date) }
        )

        setExactAlarmCompat(alarmManager, nextPlan.triggerAtEpochMs, pi)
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
        setExactAlarmCompat(alarmManager, target.toInstant().toEpochMilli(), pi)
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

        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val desiredDay = DayOfWeek.of(settings.weeklyCreatorDuaDayOfWeek.coerceIn(1, 7))
        val desiredTime = LocalTime.of(settings.weeklyCreatorDuaHour.coerceIn(0, 23), settings.weeklyCreatorDuaMinute.coerceIn(0, 59))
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

    private fun setExactAlarmCompat(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
