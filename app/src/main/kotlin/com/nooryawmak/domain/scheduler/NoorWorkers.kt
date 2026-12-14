package com.nooryawmak.domain.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.repository.IslamicContentRepository
import java.util.concurrent.TimeUnit

class MonthlyPrayerSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val db = NoorDatabase.getInstance(applicationContext)
        val prefs = SettingsDataStore(applicationContext)
        val repo = IslamicContentRepository(applicationContext, db)
        val settings = prefs.getSnapshot()
        repo.cacheMonthlyPrayerSchedule(settings)
        NoorSchedulers.rescheduleAll(applicationContext)
        return Result.success()
    }
}

class DhikrScheduleWatchdogWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val settings = SettingsDataStore(applicationContext).getSnapshot()
        if (settings.dhikrRemindersEnabled) {
            NoorSchedulers.scheduleNextDhikrReminder(applicationContext, settings)
        }
        return Result.success()
    }
}

object NoorWorkManager {
    fun enqueuePeriodicMaintenance(context: Context) {
        val wm = WorkManager.getInstance(context)
        val monthlyPrayerWork = PeriodicWorkRequestBuilder<MonthlyPrayerSyncWorker>(
            1, TimeUnit.DAYS
        ).build()
        wm.enqueueUniquePeriodicWork(
            "noor_monthly_prayer_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            monthlyPrayerWork
        )

        val watchdogWork = PeriodicWorkRequestBuilder<DhikrScheduleWatchdogWorker>(
            6, TimeUnit.HOURS
        ).build()
        wm.enqueueUniquePeriodicWork(
            "noor_dhikr_watchdog",
            ExistingPeriodicWorkPolicy.KEEP,
            watchdogWork
        )
    }
}
