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
import com.nooryawmak.data.model.AudioAvailability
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
        NotificationChannels.createAll(context)
        val prayerId = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_ID) ?: return
        val modeRaw = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_MODE) ?: PrayerNotificationMode.FULL_ADHAN.name
        val audioFile = intent.getStringExtra(NoorSchedulers.EXTRA_AUDIO_FILE).orEmpty()

        val prayer = PrayerName.entries.firstOrNull { it.id == prayerId } ?: return
        val mode = PrayerNotificationMode.entries.firstOrNull { it.name == modeRaw } ?: prayer.defaultMode
        if (mode == PrayerNotificationMode.DISABLED) return

        val engine = NoorAudioEngine.getInstance(context)
        var missingAudioNote = ""
        var startedPlaying = false

        val channelId = when (mode) {
            PrayerNotificationMode.SILENT -> NotificationChannels.CHANNEL_ADHAN_SILENT_V2
            PrayerNotificationMode.NORMAL_SOUND -> NotificationChannels.CHANNEL_ADHAN_NORMAL_V2
            PrayerNotificationMode.FULL_ADHAN -> {
                if (audioFile.isNotBlank()) {
                    startedPlaying = engine.play(
                        AudioCategory.ADHAN,
                        audioFile,
                        "أذان ${prayer.arabicName}",
                        useAlarmUsage = true
                    )
                    if (!startedPlaying) {
                        missingAudioNote = " (ملف الأذان $audioFile غير مرفق بعد — تم عرض الإشعار)"
                    }
                }
                // Channel sound is setSound(null, null) so system ringtone never overlaps Adhan MP3
                if (startedPlaying) {
                    NotificationChannels.CHANNEL_ADHAN_ENGINE_V2
                } else {
                    NotificationChannels.CHANNEL_ADHAN_NORMAL_V2
                }
            }
            PrayerNotificationMode.DISABLED -> return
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

        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val schedule = NoorSchedulers.getOrCalculateSchedule(context, db, settings, LocalDate.now())
        NoorSchedulers.scheduleAllPrayers(context, db, settings, schedule)
        if (settings.dhikrRemindersEnabled) {
            NoorSchedulers.scheduleNextDhikrReminder(context, settings)
        }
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

internal fun dispatchDhikrNotificationWithoutOverlap(
    context: Context,
    title: String,
    bodyText: String,
    category: AudioCategory,
    audioFileName: String,
    soundMode: NotificationSoundMode,
    notificationId: Int
) {
    if (soundMode == NotificationSoundMode.DISABLED) return
    NotificationChannels.createAll(context)
    val engine = NoorAudioEngine.getInstance(context)

    val stopIntent = Intent(context, StopAudioReceiver::class.java)
    val stopPendingIntent = PendingIntent.getBroadcast(
        context,
        2999,
        stopIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    var startedViaEngine = false
    val channelId: String

    if (soundMode == NotificationSoundMode.SILENT) {
        channelId = NotificationChannels.CHANNEL_DHIKR_SILENT_V2
    } else {
        val availability = engine.checkAvailability(category, audioFileName)
        val rawChannel = NotificationChannels.dhikrChannelForAudioFile(audioFileName)

        when {
            // Play user-imported or bundled asset via LoudnessEnhancer-boosted NoorAudioEngine
            // and post on silent engine channel so system notification sound never overlaps.
            availability == AudioAvailability.AVAILABLE_USER_FILE ||
                availability == AudioAvailability.AVAILABLE_ASSET -> {
                startedViaEngine = engine.play(category, audioFileName, "تذكير: $bodyText")
                channelId = if (startedViaEngine) {
                    NotificationChannels.CHANNEL_DHIKR_ENGINE_SILENT_V2
                } else {
                    rawChannel?.channelId ?: NotificationChannels.CHANNEL_DHIKR_SILENT_V2
                }
            }
            // Fallback to raw notification channel sound if file is only mapped via rawChannel
            rawChannel != null -> {
                channelId = rawChannel.channelId
            }
            // Missing audio -> NEVER play Android default notification ringtone; notify silently
            else -> {
                channelId = NotificationChannels.CHANNEL_DHIKR_SILENT_V2
            }
        }
    }

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_crescent_logo)
        .setContentTitle(title)
        .setContentText(bodyText)
        .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
        .setPriority(
            if (soundMode == NotificationSoundMode.SILENT) {
                NotificationCompat.PRIORITY_LOW
            } else {
                NotificationCompat.PRIORITY_HIGH
            }
        )
        .setOnlyAlertOnce(false)
        .setAutoCancel(true)
        .setContentIntent(buildContentIntent(context))
        .setDeleteIntent(stopPendingIntent)

    if (startedViaEngine) {
        builder.addAction(0, "إيقاف الصوت", stopPendingIntent)
    }

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.notify(notificationId, builder.build())
}

class DhikrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }

        if (!settings.dhikrRemindersEnabled) return

        val nowMs = System.currentTimeMillis()
        // Centralized prayer pause gate: skip scheduled Dhikr delivery inside [P - 1m, P + 4m)
        if (NoorSchedulers.isDhikrPausedByPrayer(context, settings, nowMs)) {
            NoorSchedulers.scheduleNextDhikrReminder(context, settings)
            return
        }

        val currentHour = LocalTime.now(NoorSchedulers.resolveZone(settings)).hour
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
                        AudioAvailability.MISSING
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
                dispatchDhikrNotificationWithoutOverlap(
                    context = context,
                    title = "اذكر الله.. تطمئن روحك",
                    bodyText = chosen.text,
                    category = chosen.category,
                    audioFileName = chosen.audioFileName,
                    soundMode = settings.dhikrSoundMode,
                    notificationId = 2001
                )
            }
        }

        NoorSchedulers.scheduleNextDhikrReminder(context, settings)
    }
}

class QiyamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationChannels.createAll(context)
        val prefs = SettingsDataStore(context)
        val db = NoorDatabase.getInstance(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val qiyam = settings.qiyamConfig
        if (!qiyam.enabled || qiyam.mode == PrayerNotificationMode.DISABLED) return

        var startedEngineAudio = false
        if (qiyam.mode == PrayerNotificationMode.FULL_ADHAN && qiyam.audioFileName.isNotBlank()) {
            startedEngineAudio = NoorAudioEngine.getInstance(context).play(
                AudioCategory.ADHAN,
                qiyam.audioFileName,
                "تنبيه قيام الليل",
                useAlarmUsage = true
            )
        }

        val channelId = when {
            qiyam.mode == PrayerNotificationMode.SILENT -> NotificationChannels.CHANNEL_ADHAN_SILENT_V2
            startedEngineAudio -> NotificationChannels.CHANNEL_QIYAM_ENGINE_V2
            qiyam.mode == PrayerNotificationMode.NORMAL_SOUND -> NotificationChannels.CHANNEL_QIYAM_NORMAL_V2
            else -> NotificationChannels.CHANNEL_QIYAM_NORMAL_V2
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
        NotificationChannels.createAll(context)
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        if (!settings.quranDailyEnabled || settings.quranSoundMode == NotificationSoundMode.DISABLED) return

        val channelId = if (settings.quranSoundMode == NotificationSoundMode.SILENT) {
            NotificationChannels.CHANNEL_QURAN_SILENT_V2
        } else {
            NotificationChannels.CHANNEL_QURAN_V2
        }

        val notification = NotificationCompat.Builder(context, channelId)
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
        NotificationChannels.createAll(context)
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        if (!settings.weeklyCreatorDuaEnabled ||
            settings.weeklyCreatorDuaSoundMode == NotificationSoundMode.DISABLED
        ) {
            return
        }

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
                AudioAvailability.MISSING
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

        val builder = NotificationCompat.Builder(
            context,
            NotificationChannels.CHANNEL_WEEKLY_CREATOR_ENGINE_V2
        )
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
