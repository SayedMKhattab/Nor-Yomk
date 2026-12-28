package com.nooryawmak.domain.audio

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.nooryawmak.MainActivity
import com.nooryawmak.R
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.domain.scheduler.NotificationChannels
import com.nooryawmak.domain.scheduler.StopAudioReceiver

/**
 * Dedicated foreground media playback service for background alarms (Adhan, Qiyam,
 * random Dhikr reminders, Dua, and weekly creator supplication).
 *
 * Keeping playback inside a ForegroundService with a PARTIAL_WAKE_LOCK guarantees
 * that Android does NOT freeze the CPU or kill ExoPlayer milliseconds after a
 * BroadcastReceiver returns while the screen is locked or the app is closed.
 */
class NoorBackgroundAudioService : Service() {

    private var player: ExoPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var focusRequest: AudioFocusRequest? = null
    private var audioManager: AudioManager? = null
    private var currentNotificationId: Int = DEFAULT_NOTIFICATION_ID
    private var currentTitle: String = ""
    private var currentBody: String = ""
    private var currentChannelId: String = NotificationChannels.CHANNEL_ADHAN_ENGINE_V2
    private var currentHighPriority: Boolean = true

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        NotificationChannels.createAll(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null || intent.action == ACTION_STOP) {
            stopAndShutdown()
            return START_NOT_STICKY
        }

        val categoryName = intent.getStringExtra(EXTRA_CATEGORY) ?: AudioCategory.ADHAN.name
        val category = AudioCategory.entries.firstOrNull { it.name == categoryName } ?: AudioCategory.ADHAN
        val fileName = intent.getStringExtra(EXTRA_FILE_NAME).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: NotificationChannels.CHANNEL_ADHAN_ENGINE_V2
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, DEFAULT_NOTIFICATION_ID)
        val incomingIsPriority = isPriorityNotificationId(notifId)

        // Never allow periodic or test Dhikr to interrupt Adhan, Qiyam, or Morning/Evening Adhkar
        if (!incomingIsPriority && isHighPriorityPlaybackActive(applicationContext)) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val useAlarmUsage = intent.getBooleanExtra(EXTRA_USE_ALARM_USAGE, category == AudioCategory.ADHAN)
        val stopLabel = intent.getStringExtra(EXTRA_STOP_LABEL) ?: if (category == AudioCategory.ADHAN) "إيقاف الأذان" else "إيقاف الصوت"
        val highPriority = useAlarmUsage || category == AudioCategory.ADHAN || category == AudioCategory.DHIKR
        currentNotificationId = notifId
        currentTitle = title
        currentBody = body
        currentChannelId = channelId
        currentHighPriority = highPriority

        if (incomingIsPriority) {
            val defaultDur = if (category == AudioCategory.ADHAN) 5 * 60_000L else 12 * 60_000L
            val extraMs = intent.getLongExtra(EXTRA_WAKELOCK_MS, 0L)
            val protectMs = if (extraMs > 0L) extraMs else defaultDur
            markPriorityPlaybackActive(applicationContext, notifId, protectMs)
        }

        val notification = buildForegroundNotification(
            channelId = channelId,
            title = title,
            body = body,
            stopLabel = stopLabel,
            highPriority = highPriority
        )

        val startedForeground = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(notifId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(notifId, notification)
            }
            true
        }.getOrDefault(false)

        if (!startedForeground) {
            // Even if FGS couldn't start on a rare edge case, post fallback notification safely
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(notifId, notification)
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val engine = NoorAudioEngine.getInstance(applicationContext)
        val (_, uri) = engine.resolveAudioSource(category, fileName)
        if (uri == null) {
            if (isPriorityNotificationId(notifId)) {
                clearPriorityPlaybackActive(applicationContext)
            }
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val defaultDurationMs = if (category == AudioCategory.ADHAN) 5 * 60_000L else 90_000L
        val extraWakeLockMs = intent.getLongExtra(EXTRA_WAKELOCK_MS, 0L)
        val maxDurationMs = if (extraWakeLockMs > 0L) extraWakeLockMs else defaultDurationMs
        acquireWakeLock(maxDurationMs)
        requestAudioFocus(useAlarmUsage)
        startExoPlayback(
            uri = uri,
            category = category,
            title = title,
            fileName = fileName,
            useAlarmUsage = useAlarmUsage
        )

        return START_NOT_STICKY
    }

    private fun buildForegroundNotification(
        channelId: String,
        title: String,
        body: String,
        stopLabel: String,
        highPriority: Boolean
    ) = run {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            currentNotificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, StopAudioReceiver::class.java)
        val stopPi = PendingIntent.getBroadcast(
            this,
            currentNotificationId + 500,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (highPriority) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (channelId.contains("adhan") || channelId.contains("qiyam")) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(false)
            .setContentIntent(openPi)
            .setDeleteIntent(stopPi)
            .addAction(0, stopLabel, stopPi)

        if (channelId.contains("adhan") || channelId.contains("qiyam")) {
            builder.setFullScreenIntent(openPi, true)
        }
        builder.build()
    }

    private fun buildDismissibleNotification(
        channelId: String,
        title: String,
        body: String,
        highPriority: Boolean
    ) = run {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            currentNotificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (highPriority) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_LOW)
            .setCategory(if (channelId.contains("adhan") || channelId.contains("qiyam")) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(false)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPi)
            .build()
    }

    private fun acquireWakeLock(timeoutMs: Long) {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NoorYawmak::BgAudioWakeLock").apply {
            setReferenceCounted(false)
            runCatching { acquire(timeoutMs) }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    private fun requestAudioFocus(useAlarmUsage: Boolean) {
        abandonAudioFocus()
        val am = audioManager ?: return
        val attrs = AudioAttributes.Builder()
            .setUsage(if (useAlarmUsage) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val gainType = if (useAlarmUsage) {
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
        } else {
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        }
        val req = AudioFocusRequest.Builder(gainType)
            .setAudioAttributes(attrs)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS) {
                    stopAndShutdown()
                }
            }
            .build()
        focusRequest = req
        runCatching { am.requestAudioFocus(req) }
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { req ->
            runCatching { audioManager?.abandonAudioFocusRequest(req) }
        }
        focusRequest = null
    }

    private fun releaseEnhancer() {
        runCatching { loudnessEnhancer?.release() }
        loudnessEnhancer = null
    }

    private fun applyBoost(audioSessionId: Int, targetGainMb: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        runCatching {
            releaseEnhancer()
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                setTargetGain(targetGainMb)
                enabled = true
            }
        }
    }

    private fun startExoPlayback(
        uri: Uri,
        category: AudioCategory,
        title: String,
        fileName: String,
        useAlarmUsage: Boolean
    ) {
        val targetGainMb = when (category) {
            AudioCategory.ADHAN -> 1100
            AudioCategory.DHIKR, AudioCategory.DUA -> 950
            AudioCategory.QURAN -> 750
        }

        // Stop any foreground in-app playback so audio never overlaps
        val engine = NoorAudioEngine.getInstance(applicationContext)
        engine.stop()

        releaseEnhancer()
        player?.release()

        val usage = if (useAlarmUsage) C.USAGE_ALARM else C.USAGE_MEDIA
        val attrs = Media3AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(usage)
            .build()

        val exo = ExoPlayer.Builder(this)
            .setAudioAttributes(attrs, false)
            .build()
        player = exo

        exo.volume = 1.0f
        exo.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                applyBoost(audioSessionId, targetGainMb)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    engine.syncExternalPlaybackState(null, "", "", false)
                    finishKeepingDismissibleNotification()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                engine.syncExternalPlaybackState(null, "", "", false)
                finishKeepingDismissibleNotification()
            }
        })

        engine.syncExternalPlaybackState(category, title, fileName, true)
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
        exo.play()
        applyBoost(exo.audioSessionId, targetGainMb)
    }

    private fun finishKeepingDismissibleNotification() {
        releasePlayerAndFocus()
        val notifId = currentNotificationId
        val dismissible = buildDismissibleNotification(
            channelId = currentChannelId,
            title = currentTitle,
            body = currentBody,
            highPriority = currentHighPriority
        )
        runCatching { stopForeground(STOP_FOREGROUND_DETACH) }
        runCatching {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(notifId, dismissible)
        }
        stopSelf()
    }

    private fun stopAndShutdown() {
        NoorAudioEngine.getInstance(applicationContext).syncExternalPlaybackState(null, "", "", false)
        releasePlayerAndFocus()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun releasePlayerAndFocus() {
        if (isPriorityNotificationId(currentNotificationId) || activePriorityNotifId == currentNotificationId) {
            clearPriorityPlaybackActive(applicationContext)
        }
        releaseEnhancer()
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
        abandonAudioFocus()
        releaseWakeLock()
    }

    override fun onDestroy() {
        NoorAudioEngine.getInstance(applicationContext).syncExternalPlaybackState(null, "", "", false)
        releasePlayerAndFocus()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val DEFAULT_NOTIFICATION_ID = 1099
        private const val PREFS_NAME = "noor_bg_audio_priority_prefs"
        private const val KEY_PRIORITY_BUSY_UNTIL_MS = "priority_busy_until_ms"

        @Volatile
        private var isPriorityPlaying: Boolean = false

        @Volatile
        private var activePriorityNotifId: Int = -1

        fun isPriorityNotificationId(notifId: Int): Boolean {
            // Adhan (1000..1099), Qiyam (3001), Morning Adhkar (6001), Evening Adhkar (6002)
            return notifId in 1000..1099 || notifId == 3001 || notifId == 6001 || notifId == 6002
        }

        private fun markPriorityPlaybackActive(context: Context, notifId: Int, durationMs: Long) {
            isPriorityPlaying = true
            activePriorityNotifId = notifId
            val untilMs = System.currentTimeMillis() + durationMs.coerceIn(30_000L, 20 * 60_000L)
            runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_PRIORITY_BUSY_UNTIL_MS, untilMs)
                    .apply()
            }
        }

        private fun clearPriorityPlaybackActive(context: Context) {
            isPriorityPlaying = false
            activePriorityNotifId = -1
            runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_PRIORITY_BUSY_UNTIL_MS, 0L)
                    .apply()
            }
        }

        fun isHighPriorityPlaybackActive(context: Context): Boolean {
            if (isPriorityPlaying) return true
            val busyUntil = runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getLong(KEY_PRIORITY_BUSY_UNTIL_MS, 0L)
            }.getOrDefault(0L)
            return busyUntil > System.currentTimeMillis()
        }

        const val ACTION_PLAY = "com.nooryawmak.action.BG_AUDIO_PLAY"
        const val ACTION_STOP = "com.nooryawmak.action.BG_AUDIO_STOP"

        const val EXTRA_CATEGORY = "bg_extra_category"
        const val EXTRA_FILE_NAME = "bg_extra_file"
        const val EXTRA_TITLE = "bg_extra_title"
        const val EXTRA_BODY = "bg_extra_body"
        const val EXTRA_CHANNEL_ID = "bg_extra_channel"
        const val EXTRA_NOTIFICATION_ID = "bg_extra_notif_id"
        const val EXTRA_USE_ALARM_USAGE = "bg_extra_use_alarm"
        const val EXTRA_STOP_LABEL = "bg_extra_stop_label"
        const val EXTRA_WAKELOCK_MS = "bg_extra_wakelock_ms"

        fun startPlayback(
            context: Context,
            category: AudioCategory,
            fileName: String,
            title: String,
            body: String,
            channelId: String,
            notificationId: Int,
            useAlarmUsage: Boolean = category == AudioCategory.ADHAN,
            stopLabel: String = if (category == AudioCategory.ADHAN) "إيقاف الأذان" else "إيقاف الصوت",
            wakeLockMs: Long = 0L
        ): Boolean {
            val intent = Intent(context, NoorBackgroundAudioService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_CATEGORY, category.name)
                putExtra(EXTRA_FILE_NAME, fileName)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_CHANNEL_ID, channelId)
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_USE_ALARM_USAGE, useAlarmUsage)
                putExtra(EXTRA_STOP_LABEL, stopLabel)
                if (wakeLockMs > 0L) {
                    putExtra(EXTRA_WAKELOCK_MS, wakeLockMs)
                }
            }
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrDefault(false)
        }

        fun stopPlayback(context: Context) {
            runCatching {
                context.stopService(Intent(context, NoorBackgroundAudioService::class.java))
            }
        }
    }
}
