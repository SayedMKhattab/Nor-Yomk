package com.nooryawmak.domain.scheduler

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.nooryawmak.MainActivity
import com.nooryawmak.R
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.IslamicConstants
import com.nooryawmak.data.model.NotificationSoundMode
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.domain.audio.NoorAudioEngine
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.WeekFields
import java.util.Locale

private fun buildContentIntent(context: Context): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_ID) ?: return
        val modeRaw = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_MODE) ?: PrayerNotificationMode.FULL_ADHAN.name
        val audioFile = intent.getStringExtra(NoorSchedulers.EXTRA_AUDIO_FILE).orEmpty()

        val prayer = PrayerName.entries.firstOrNull { it.id == prayerId } ?: return
        val mode = PrayerNotificationMode.entries.firstOrNull { it.name == modeRaw } ?: prayer.defaultMode
        if (mode == PrayerNotificationMode.DISABLED) return

        val channelId = if (mode == PrayerNotificationMode.SILENT) {
            NotificationChannels.CHANNEL_ADHAN_SILENT
        } else {
            NotificationChannels.CHANNEL_ADHAN
        }

        // Independent Adhan audio pipeline — never touches Dhikr/Quran/Dua folders
        var missingAudioNote = ""
        var startedPlaying = false
        if (mode == PrayerNotificationMode.FULL_ADHAN && audioFile.isNotBlank()) {
            val engine = NoorAudioEngine.getInstance(context)
            val played = engine.play(AudioCategory.ADHAN, audioFile, "أذان ${prayer.arabicName}")
            startedPlaying = played
            if (!played) {
                missingAudioNote = " (ملف الأذان $audioFile غير مرفق بعد — تم عرض الإشعار)"
            }
        }

        val stopIntent = Intent(context, StopAudioReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            1999,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("حان الآن موعد صلاة ${prayer.arabicName}")
            .setContentText("نور يومك — أقم صلاتك يبارك الله لك في يومك$missingAudioNote")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildContentIntent(context))
            .setDeleteIntent(stopPendingIntent)

        if (startedPlaying) {
            builder.addAction(0, "إيقاف الأذان", stopPendingIntent)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(1000 + prayer.ordinal, builder.build())

        // Reschedule next day's prayer alarms
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val schedule = NoorSchedulers.getOrCalculateSchedule(context, db, settings, LocalDate.now())
        NoorSchedulers.scheduleAllPrayers(context, db, settings, schedule)
    }
}

private data class DhikrEntityCompat(
    val id: String,
    val text: String,
    val category: AudioCategory,
    val audioFileName: String
)

private fun selectRandomReminderCandidate(
    pool: List<DhikrEntityCompat>,
    lastShownId: String,
    randomMode: Boolean
): DhikrEntityCompat? {
    if (pool.isEmpty()) return null
    if (pool.size == 1) return pool.first()
    return if (randomMode) {
        val candidates = pool.filterNot { it.id == lastShownId }
        (if (candidates.isNotEmpty()) candidates else pool).random()
    } else {
        val lastIdx = pool.indexOfFirst { it.id == lastShownId }
        val nextIdx = if (lastIdx == -1 || lastIdx + 1 >= pool.size) 0 else lastIdx + 1
        pool[nextIdx]
    }
}

class DhikrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }

        if (!settings.dhikrRemindersEnabled) return

        val currentHour = LocalTime.now().hour
        if (DhikrReminderSelector.isWithinActiveHours(
                currentHour,
                settings.dhikrActiveStartHour,
                settings.dhikrActiveEndHour
            )
        ) {
            val engine = NoorAudioEngine.getInstance(context)
            val dhikrPool = runBlocking { db.dhikrDao().getEnabledForReminderOnce() }
            val duaPool = runBlocking { db.duaDao().getAllOnce() }
                .filter {
                    engine.checkAvailability(AudioCategory.DUA, it.audioFileName) !=
                        com.nooryawmak.data.model.AudioAvailability.MISSING
                }

            val combinedPool = buildList {
                dhikrPool.forEach { d ->
                    add(
                        DhikrEntityCompat(
                            id = d.id,
                            text = d.text,
                            category = AudioCategory.DHIKR,
                            audioFileName = d.audioFileName
                        )
                    )
                }
                duaPool.forEach { dua ->
                    add(
                        DhikrEntityCompat(
                            id = dua.id,
                            text = dua.text,
                            category = AudioCategory.DUA,
                            audioFileName = dua.audioFileName
                        )
                    )
                }
            }

            val chosen = selectRandomReminderCandidate(
                pool = combinedPool,
                lastShownId = settings.lastDhikrIdShown,
                randomMode = settings.dhikrRandomMode
            )

            if (chosen != null && settings.dhikrSoundMode != NotificationSoundMode.DISABLED) {
                runBlocking { prefs.update { it.copy(lastDhikrIdShown = chosen.id) } }

                var startedDhikrAudio = false
                if (settings.dhikrSoundMode == NotificationSoundMode.AUDIO) {
                    val candidateFile = when {
                        engine.checkAvailability(
                            chosen.category,
                            chosen.audioFileName
                        ) != com.nooryawmak.data.model.AudioAvailability.MISSING ->
                            chosen.audioFileName
                        chosen.category == AudioCategory.DHIKR && engine.checkAvailability(
                            AudioCategory.DHIKR,
                            IslamicConstants.DHIKR_NOTIFICATION_AUDIO_FILE
                        ) != com.nooryawmak.data.model.AudioAvailability.MISSING ->
                            IslamicConstants.DHIKR_NOTIFICATION_AUDIO_FILE
                        else -> ""
                    }
                    if (candidateFile.isNotBlank()) {
                        startedDhikrAudio = engine.play(
                            chosen.category,
                            candidateFile,
                            "تذكير: ${chosen.text}"
                        )
                    }
                }

                val channelId = if (settings.dhikrSoundMode == NotificationSoundMode.SILENT) {
                    NotificationChannels.CHANNEL_DHIKR_SILENT
                } else {
                    NotificationChannels.CHANNEL_DHIKR
                }

                val stopIntent = Intent(context, StopAudioReceiver::class.java)
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    2999,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_crescent_logo)
                    .setContentTitle("اذكر الله.. تطمئن روحك")
                    .setContentText(chosen.text)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(chosen.text))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(buildContentIntent(context))
                    .setDeleteIntent(stopPendingIntent)

                if (startedDhikrAudio) {
                    builder.addAction(0, "إيقاف الصوت", stopPendingIntent)
                }

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(2001, builder.build())
            }
        }

        // Schedule the next interval even if currently in sleep hours
        NoorSchedulers.scheduleNextDhikrReminder(context, settings)
    }
}

class QiyamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val qiyam = settings.qiyamConfig
        if (!qiyam.enabled || qiyam.mode == PrayerNotificationMode.DISABLED) return

        if (qiyam.mode == PrayerNotificationMode.FULL_ADHAN && qiyam.audioFileName.isNotBlank()) {
            NoorAudioEngine.getInstance(context).play(
                AudioCategory.ADHAN,
                qiyam.audioFileName,
                "تنبيه قيام الليل"
            )
        }

        val channelId = if (qiyam.mode == PrayerNotificationMode.SILENT) {
            NotificationChannels.CHANNEL_ADHAN_SILENT
        } else {
            NotificationChannels.CHANNEL_QIYAM
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("موعد قيام الليل")
            .setContentText("قم صلِّ ركعتين في جوف الليل واذكر الله في السحر")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildContentIntent(context))
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(3001, notification)

        val schedule = NoorSchedulers.getOrCalculateSchedule(context, db, settings, LocalDate.now())
        NoorSchedulers.scheduleQiyam(context, settings, schedule)
    }
}

class QuranDailyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        if (!settings.quranDailyEnabled || settings.quranSoundMode == NotificationSoundMode.DISABLED) return

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_QURAN)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("وردك اليومي من القرآن الكريم")
            .setContentText("افتح نور يومك لقراءة الآية اليومية وتدبر معانيها")
            .setAutoCancel(true)
            .setContentIntent(buildContentIntent(context))
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(4001, notification)
        NoorSchedulers.scheduleDailyQuranVerse(context, settings)
    }
}

class WeeklyCreatorDuaReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        if (!settings.weeklyCreatorDuaEnabled ||
            settings.weeklyCreatorDuaSoundMode == NotificationSoundMode.DISABLED
        ) {
            return
        }

        // Duplicate prevention guard for the current ISO week
        val today = LocalDate.now()
        val weekNumber = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear()).toLong()
        val yearWeekKey = today.year * 100L + weekNumber
        if (settings.lastWeeklyCreatorDuaSentEpochWeek == yearWeekKey) {
            NoorSchedulers.scheduleWeeklyCreatorDua(context, settings)
            return
        }

        runBlocking {
            prefs.update { it.copy(lastWeeklyCreatorDuaSentEpochWeek = yearWeekKey) }
        }

        var startedAudio = false
        if (settings.weeklyCreatorDuaSoundMode == NotificationSoundMode.AUDIO) {
            val engine = NoorAudioEngine.getInstance(context)
            if (engine.checkAvailability(AudioCategory.DUA, IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE) !=
                com.nooryawmak.data.model.AudioAvailability.MISSING
            ) {
                startedAudio = engine.play(
                    AudioCategory.DUA,
                    IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE,
                    "دعاء لصانع التطبيق"
                )
            }
        }

        val openSupportIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_CREATOR_SUPPORT, true)
        }
        val openSupportPi = PendingIntent.getActivity(
            context,
            5002,
            openSupportIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, StopAudioReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            5999,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_WEEKLY_CREATOR)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("دعم صاحب التطبيق")
            .setContentText(IslamicConstants.CREATOR_SUPPLICATION_AR)
            .setStyle(NotificationCompat.BigTextStyle().bigText(IslamicConstants.CREATOR_SUPPLICATION_AR))
            .setAutoCancel(true)
            .setContentIntent(openSupportPi)
            .setDeleteIntent(stopPendingIntent)

        if (startedAudio) {
            builder.addAction(0, "إيقاف الصوت", stopPendingIntent)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(5001, builder.build())
        NoorSchedulers.scheduleWeeklyCreatorDua(context, settings)
    }
}

class StopAudioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NoorAudioEngine.getInstance(context).stop()
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                NotificationChannels.createAll(context)
                NoorSchedulers.rescheduleAll(context)
            }
        }
    }
}
