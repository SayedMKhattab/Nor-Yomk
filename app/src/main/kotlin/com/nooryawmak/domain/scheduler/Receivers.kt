package com.nooryawmak.domain.scheduler

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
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
import com.nooryawmak.data.seed.MorningEveningAdhkarCatalog
import com.nooryawmak.domain.audio.NoorAudioEngine
import com.nooryawmak.domain.audio.NoorBackgroundAudioService
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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

private fun runReceiverWithWakeLock(
    receiver: BroadcastReceiver,
    context: Context,
    tag: String,
    timeoutMs: Long = 20_000L,
    work: suspend () -> Unit
) {
    val pendingResult = receiver.goAsync()
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NoorYawmak::$tag").apply {
        setReferenceCounted(false)
        runCatching { acquire(timeoutMs) }
    }
    CoroutineScope(Dispatchers.IO).launch {
        try {
            work()
        } finally {
            runCatching { if (wakeLock.isHeld) wakeLock.release() }
            pendingResult.finish()
        }
    }
}

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val prayerId = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_ID) ?: return
        val modeRaw = intent.getStringExtra(NoorSchedulers.EXTRA_PRAYER_MODE) ?: PrayerNotificationMode.FULL_ADHAN.name
        val audioFile = intent.getStringExtra(NoorSchedulers.EXTRA_AUDIO_FILE).orEmpty()
        val isTest = intent.getBooleanExtra(NoorSchedulers.EXTRA_IS_TEST, false)

        runReceiverWithWakeLock(this, appContext, "AdhanReceiver") {
            NotificationChannels.createAll(appContext)
            val prayer = PrayerName.entries.firstOrNull { it.id == prayerId } ?: return@runReceiverWithWakeLock
            val mode = PrayerNotificationMode.entries.firstOrNull { it.name == modeRaw } ?: prayer.defaultMode
            if (mode == PrayerNotificationMode.DISABLED) return@runReceiverWithWakeLock

            val title = if (isTest) "اختبار الأذان الخلفي — ${prayer.arabicName}" else "حان الآن موعد صلاة ${prayer.arabicName}"
            val body = if (isTest) {
                "تم تشغيل الأذان بنجاح في الخلفية عبر خدمة المنبه."
            } else {
                "نور يومك — أقم صلاتك يبارك الله لك في يومك"
            }
            val notifId = if (isTest) 1099 else 1000 + prayer.ordinal

            val engine = NoorAudioEngine.getInstance(appContext)
            var startedInService = false

            if (mode == PrayerNotificationMode.FULL_ADHAN && audioFile.isNotBlank()) {
                val availability = engine.checkAvailability(AudioCategory.ADHAN, audioFile)
                if (availability != AudioAvailability.MISSING) {
                    startedInService = NoorBackgroundAudioService.startPlayback(
                        context = appContext,
                        category = AudioCategory.ADHAN,
                        fileName = audioFile,
                        title = title,
                        body = body,
                        channelId = NotificationChannels.CHANNEL_ADHAN_ENGINE_V2,
                        notificationId = notifId,
                        useAlarmUsage = true,
                        stopLabel = "إيقاف الأذان"
                    )
                }
            }

            // If foreground audio service didn't start (e.g., silent/normal mode, missing file, or OEM block),
            // post notification directly — using R.raw.adhan_main fallback channel if FULL_ADHAN was requested!
            if (!startedInService) {
                val channelId = when (mode) {
                    PrayerNotificationMode.SILENT -> NotificationChannels.CHANNEL_ADHAN_SILENT_V2
                    PrayerNotificationMode.NORMAL_SOUND -> NotificationChannels.CHANNEL_ADHAN_NORMAL_V2
                    PrayerNotificationMode.FULL_ADHAN -> NotificationChannels.CHANNEL_ADHAN_RAW_FALLBACK_V2
                    PrayerNotificationMode.DISABLED -> return@runReceiverWithWakeLock
                }

                val stopIntent = Intent(appContext, StopAudioReceiver::class.java)
                val stopPendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    1999,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val openPi = buildContentIntent(appContext)
                val builder = NotificationCompat.Builder(appContext, channelId)
                    .setSmallIcon(R.drawable.ic_crescent_logo)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setAutoCancel(true)
                    .setContentIntent(openPi)
                    .setDeleteIntent(stopPendingIntent)
                    .setFullScreenIntent(openPi, mode == PrayerNotificationMode.FULL_ADHAN)

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(notifId, builder.build())
            }

            if (!isTest) {
                val prefs = SettingsDataStore(appContext)
                val db = NoorDatabase.getInstance(appContext)
                val settings = prefs.getSnapshot()
                val zone = NoorSchedulers.resolveZone(settings)
                val schedule = NoorSchedulers.getOrCalculateSchedule(appContext, db, settings, LocalDate.now(zone))
                NoorSchedulers.scheduleAllPrayers(appContext, db, settings, schedule)
                if (settings.dhikrRemindersEnabled) {
                    NoorSchedulers.scheduleNextDhikrReminder(appContext, settings)
                }
                runCatching { NoorSchedulers.ensureAlarmsHealthy(appContext) }
            }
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
    // Never interrupt active Morning/Evening Adhkar, Adhan, or Qiyam playback with a periodic Dhikr
    if (!NoorBackgroundAudioService.isPriorityNotificationId(notificationId) &&
        NoorBackgroundAudioService.isHighPriorityPlaybackActive(context)
    ) {
        return
    }
    NotificationChannels.createAll(context)
    val engine = NoorAudioEngine.getInstance(context)

    val stopIntent = Intent(context, StopAudioReceiver::class.java)
    val stopPendingIntent = PendingIntent.getBroadcast(
        context,
        2999,
        stopIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (soundMode == NotificationSoundMode.AUDIO) {
        val availability = engine.checkAvailability(category, audioFileName)
        if (availability == AudioAvailability.AVAILABLE_USER_FILE ||
            availability == AudioAvailability.AVAILABLE_ASSET
        ) {
            val started = NoorBackgroundAudioService.startPlayback(
                context = context,
                category = category,
                fileName = audioFileName,
                title = title,
                body = bodyText,
                channelId = NotificationChannels.CHANNEL_DHIKR_ENGINE_SILENT_V2,
                notificationId = notificationId,
                useAlarmUsage = false,
                stopLabel = "إيقاف الصوت"
            )
            if (started) return
        }
    }

    val channelId = when (soundMode) {
        NotificationSoundMode.SILENT -> NotificationChannels.CHANNEL_DHIKR_SILENT_V2
        NotificationSoundMode.AUDIO -> {
            val rawChannel = NotificationChannels.dhikrChannelForAudioFile(audioFileName)
            rawChannel?.channelId ?: NotificationChannels.CHANNEL_DHIKR_SILENT_V2
        }
        NotificationSoundMode.DISABLED -> return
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
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setOnlyAlertOnce(false)
        .setAutoCancel(true)
        .setContentIntent(buildContentIntent(context))
        .setDeleteIntent(stopPendingIntent)

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.notify(notificationId, builder.build())
}

class DhikrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        runReceiverWithWakeLock(this, appContext, "DhikrReceiver") {
            val prefs = SettingsDataStore(appContext)
            val db = NoorDatabase.getInstance(appContext)
            val settings = prefs.getSnapshot()

            if (!settings.dhikrRemindersEnabled) return@runReceiverWithWakeLock

            try {
                val nowMs = System.currentTimeMillis()
                // Never interrupt Morning/Evening Adhkar, Adhan, or Qiyam while playing
                if (NoorBackgroundAudioService.isHighPriorityPlaybackActive(appContext)) {
                    return@runReceiverWithWakeLock
                }
                // Centralized prayer pause gate: skip scheduled Dhikr delivery inside [P - 1m, P + 4m)
                if (NoorSchedulers.isDhikrPausedByPrayer(appContext, settings, nowMs)) {
                    return@runReceiverWithWakeLock
                }

                val nowTime = LocalTime.now(NoorSchedulers.resolveZone(settings))
                val withinActiveWindow = DhikrReminderSelector.isWithinActiveWindow(
                    currentHour = nowTime.hour,
                    currentMinute = nowTime.minute,
                    startHour = settings.dhikrActiveStartHour,
                    startMinute = settings.dhikrActiveStartMinute,
                    endHour = settings.dhikrActiveEndHour,
                    endMinute = settings.dhikrActiveEndMinute,
                    is24Hours = settings.dhikrActive24Hours
                )

                if (withinActiveWindow) {
                    val engine = NoorAudioEngine.getInstance(appContext)
                    val dhikrPool = db.dhikrDao().getEnabledForReminderOnce()
                    val duaPool = db.duaDao().getAllOnce()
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
                        prefs.update { it.copy(lastDhikrIdShown = chosen.id) }
                        dispatchDhikrNotificationWithoutOverlap(
                            context = appContext,
                            title = "اذكر الله.. تطمئن روحك",
                            bodyText = chosen.text,
                            category = chosen.category,
                            audioFileName = chosen.audioFileName,
                            soundMode = settings.dhikrSoundMode,
                            notificationId = 2001
                        )
                    }
                }
            } finally {
                // Always reschedule the next Dhikr alarm even if delivery was skipped or errored
                runCatching { NoorSchedulers.scheduleNextDhikrReminder(appContext, settings) }
            }
        }
    }
}

class QiyamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        runReceiverWithWakeLock(this, appContext, "QiyamReceiver") {
            NotificationChannels.createAll(appContext)
            val prefs = SettingsDataStore(appContext)
            val db = NoorDatabase.getInstance(appContext)
            val settings = prefs.getSnapshot()
            val qiyam = settings.qiyamConfig
            if (!qiyam.enabled || qiyam.mode == PrayerNotificationMode.DISABLED) return@runReceiverWithWakeLock

            val title = "موعد قيام الليل"
            val body = "قم صلِّ ركعتين في جوف الليل واذكر الله في السحر"
            var startedInService = false

            if (qiyam.mode == PrayerNotificationMode.FULL_ADHAN && qiyam.audioFileName.isNotBlank()) {
                val engine = NoorAudioEngine.getInstance(appContext)
                if (engine.checkAvailability(AudioCategory.ADHAN, qiyam.audioFileName) != AudioAvailability.MISSING) {
                    startedInService = NoorBackgroundAudioService.startPlayback(
                        context = appContext,
                        category = AudioCategory.ADHAN,
                        fileName = qiyam.audioFileName,
                        title = title,
                        body = body,
                        channelId = NotificationChannels.CHANNEL_QIYAM_ENGINE_V2,
                        notificationId = 3001,
                        useAlarmUsage = true,
                        stopLabel = "إيقاف التنبيه"
                    )
                }
            }

            if (!startedInService) {
                val channelId = when (qiyam.mode) {
                    PrayerNotificationMode.SILENT -> NotificationChannels.CHANNEL_ADHAN_SILENT_V2
                    else -> NotificationChannels.CHANNEL_QIYAM_NORMAL_V2
                }
                val notification = NotificationCompat.Builder(appContext, channelId)
                    .setSmallIcon(R.drawable.ic_crescent_logo)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setAutoCancel(true)
                    .setContentIntent(buildContentIntent(appContext))
                    .build()

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(3001, notification)
            }

            val zone = NoorSchedulers.resolveZone(settings)
            val schedule = NoorSchedulers.getOrCalculateSchedule(appContext, db, settings, LocalDate.now(zone))
            NoorSchedulers.scheduleQiyam(appContext, settings, schedule)
            runCatching { NoorSchedulers.ensureAlarmsHealthy(appContext) }
        }
    }
}

class QuranDailyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        runReceiverWithWakeLock(this, appContext, "QuranDailyReceiver") {
            NotificationChannels.createAll(appContext)
            val prefs = SettingsDataStore(appContext)
            val settings = prefs.getSnapshot()
            if (!settings.quranDailyEnabled || settings.quranSoundMode == NotificationSoundMode.DISABLED) {
                return@runReceiverWithWakeLock
            }

            val channelId = if (settings.quranSoundMode == NotificationSoundMode.SILENT) {
                NotificationChannels.CHANNEL_QURAN_SILENT_V2
            } else {
                NotificationChannels.CHANNEL_QURAN_V2
            }

            val notification = NotificationCompat.Builder(appContext, channelId)
                .setSmallIcon(R.drawable.ic_crescent_logo)
                .setContentTitle("وردك اليومي من القرآن الكريم")
                .setContentText("افتح نور يومك لقراءة الآية اليومية وتدبر معانيها")
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(buildContentIntent(appContext))
                .build()

            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(4001, notification)
            NoorSchedulers.scheduleDailyQuranVerse(appContext, settings)
            runCatching { NoorSchedulers.ensureAlarmsHealthy(appContext) }
        }
    }
}

class WeeklyCreatorDuaReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        runReceiverWithWakeLock(this, appContext, "WeeklyCreatorReceiver") {
            NotificationChannels.createAll(appContext)
            val prefs = SettingsDataStore(appContext)
            val settings = prefs.getSnapshot()
            if (!settings.weeklyCreatorDuaEnabled ||
                settings.weeklyCreatorDuaSoundMode == NotificationSoundMode.DISABLED
            ) {
                return@runReceiverWithWakeLock
            }

            val today = LocalDate.now(NoorSchedulers.resolveZone(settings))
            val weekNumber = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear()).toLong()
            val yearWeekKey = today.year * 100L + weekNumber
            if (settings.lastWeeklyCreatorDuaSentEpochWeek == yearWeekKey) {
                NoorSchedulers.scheduleWeeklyCreatorDua(appContext, settings)
                return@runReceiverWithWakeLock
            }

            prefs.update { it.copy(lastWeeklyCreatorDuaSentEpochWeek = yearWeekKey) }

            var startedInService = false
            if (settings.weeklyCreatorDuaSoundMode == NotificationSoundMode.AUDIO) {
                val engine = NoorAudioEngine.getInstance(appContext)
                if (engine.checkAvailability(AudioCategory.DUA, IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE) !=
                    AudioAvailability.MISSING
                ) {
                    startedInService = NoorBackgroundAudioService.startPlayback(
                        context = appContext,
                        category = AudioCategory.DUA,
                        fileName = IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE,
                        title = "دعم صاحب التطبيق",
                        body = IslamicConstants.CREATOR_SUPPLICATION_AR,
                        channelId = NotificationChannels.CHANNEL_WEEKLY_CREATOR_ENGINE_V2,
                        notificationId = 5001,
                        useAlarmUsage = false,
                        stopLabel = "إيقاف الصوت"
                    )
                }
            }

            if (!startedInService) {
                val openSupportIntent = Intent(appContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_OPEN_CREATOR_SUPPORT, true)
                }
                val openSupportPi = PendingIntent.getActivity(
                    appContext,
                    5002,
                    openSupportIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val stopIntent = Intent(appContext, StopAudioReceiver::class.java)
                val stopPendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    5999,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(
                    appContext,
                    NotificationChannels.CHANNEL_WEEKLY_CREATOR_ENGINE_V2
                )
                    .setSmallIcon(R.drawable.ic_crescent_logo)
                    .setContentTitle("دعم صاحب التطبيق")
                    .setContentText(IslamicConstants.CREATOR_SUPPLICATION_AR)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(IslamicConstants.CREATOR_SUPPLICATION_AR))
                    .setAutoCancel(true)
                    .setContentIntent(openSupportPi)
                    .setDeleteIntent(stopPendingIntent)

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(5001, builder.build())
            }

            NoorSchedulers.scheduleWeeklyCreatorDua(appContext, settings)
        }
    }
}

class MorningEveningAdhkarReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val meType = intent.getStringExtra(NoorSchedulers.EXTRA_ME_TYPE) ?: "morning"
        val isMorning = meType != "evening"

        runReceiverWithWakeLock(this, appContext, "MorningEveningReceiver") {
            NotificationChannels.createAll(appContext)
            val prefs = SettingsDataStore(appContext)
            val settings = prefs.getSnapshot()
            val enabled = if (isMorning) settings.morningAdhkarEnabled else settings.eveningAdhkarEnabled
            if (!enabled) {
                NoorSchedulers.scheduleMorningEveningAdhkar(appContext, settings)
                return@runReceiverWithWakeLock
            }

            val notifId = if (isMorning) 6001 else 6002
            val title = if (isMorning) "أذكار الصباح" else "أذكار المساء"
            val body = if (isMorning) {
                "ابدأ يومك بذكر الله وطمأنينة القلب — يُشغَّل الآن تسجيل أذكار الصباح الكامل"
            } else {
                "اختم يومك بحصن المساء — يُشغَّل الآن تسجيل أذكار المساء الكامل"
            }
            val fileName = if (isMorning) {
                MorningEveningAdhkarCatalog.MORNING_AUDIO_FILE
            } else {
                MorningEveningAdhkarCatalog.EVENING_AUDIO_FILE
            }

            val engine = NoorAudioEngine.getInstance(appContext)
            var startedInService = false
            if (engine.checkAvailability(AudioCategory.DHIKR, fileName) != AudioAvailability.MISSING) {
                startedInService = NoorBackgroundAudioService.startPlayback(
                    context = appContext,
                    category = AudioCategory.DHIKR,
                    fileName = fileName,
                    title = title,
                    body = body,
                    channelId = NotificationChannels.CHANNEL_MORNING_EVENING_ENGINE_V2,
                    notificationId = notifId,
                    useAlarmUsage = false,
                    stopLabel = "إيقاف الأذكار",
                    wakeLockMs = 12 * 60_000L
                )
            }

            if (!startedInService) {
                val notification = NotificationCompat.Builder(
                    appContext,
                    NotificationChannels.CHANNEL_MORNING_EVENING_ENGINE_V2
                )
                    .setSmallIcon(R.drawable.ic_crescent_logo)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setAutoCancel(true)
                    .setContentIntent(buildContentIntent(appContext))
                    .build()

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(notifId, notification)
            }

            NoorSchedulers.scheduleMorningEveningAdhkar(appContext, settings)
            runCatching { NoorSchedulers.ensureAlarmsHealthy(appContext) }
        }
    }
}

class StopAudioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NoorBackgroundAudioService.stopPlayback(context)
        NoorAudioEngine.getInstance(context).stop()
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val shouldReschedule = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        if (!shouldReschedule) return

        val appContext = context.applicationContext
        runReceiverWithWakeLock(this, appContext, "BootReceiver", timeoutMs = 25_000L) {
            NotificationChannels.createAll(appContext)
            NoorSchedulers.rescheduleAll(appContext)
        }
    }
}
