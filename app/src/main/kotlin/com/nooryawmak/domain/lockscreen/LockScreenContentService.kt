package com.nooryawmak.domain.lockscreen

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.nooryawmak.LockScreenCardActivity
import com.nooryawmak.R
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.domain.scheduler.NotificationChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lightweight background listener for ACTION_SCREEN_OFF / ACTION_SCREEN_ON.
 * Does NOT show any notification card on the lock screen (uses VISIBILITY_SECRET + IMPORTANCE_MIN).
 * Instead, launches the pure background-free floating LockScreenCardActivity text directly over
 * the user's real wallpaper when the screen turns on — working even when lock-screen notifications
 * are hidden for privacy.
 */
class LockScreenContentService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var receiverRegistered = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // Advance immediately AND pre-launch silently (setTurnScreenOn = false)
                    // while the screen is dark so the fresh Ayah/Dhikr is ALREADY waiting
                    // with zero delay the instant the user lights up the screen!
                    scope.launch {
                        val settings = SettingsDataStore(applicationContext).getSnapshot()
                        val nextItem = LockScreenContentProvider.getCurrentOrNextItem(
                            applicationContext,
                            advance = true
                        )
                        if (settings.lockScreenCardEnabled) {
                            launchOverlay(nextItem.id)
                        }
                    }
                }
                Intent.ACTION_SCREEN_ON -> {
                    scope.launch {
                        val settings = SettingsDataStore(applicationContext).getSnapshot()
                        if (settings.lockScreenCardEnabled) {
                            val currentItem = LockScreenContentProvider.getCurrentOrNextItem(
                                applicationContext,
                                advance = false
                            )
                            launchOverlay(currentItem.id)
                        }
                    }
                }
                Intent.ACTION_USER_PRESENT -> {
                    scope.launch {
                        LockScreenContentProvider.getCurrentOrNextItem(
                            applicationContext,
                            advance = true
                        )
                    }
                }
            }
        }
    }

    private fun launchOverlay(itemId: String) {
        val launch = Intent(applicationContext, LockScreenCardActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
            putExtra(LockScreenCardActivity.EXTRA_ITEM_ID, itemId)
        }
        runCatching { startActivity(launch) }
    }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createAll(this)
        registerScreenReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (intent?.action == ACTION_NEXT_ITEM) {
            scope.launch {
                LockScreenContentProvider.getCurrentOrNextItem(
                    applicationContext,
                    advance = true
                )
            }
        }

        val notification = buildSilentKeepAliveNotification()

        val startedFg = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        }.getOrDefault(false)

        if (!startedFg) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    private fun registerScreenReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(screenReceiver, filter)
            }
            receiverRegistered = true
        }
    }

    /**
     * Strictly secret & minimal foreground notification only required by Android to keep
     * listening for screen on/off. Never appears on the lock screen.
     */
    private fun buildSilentKeepAliveNotification(): Notification {
        val openIntent = Intent(this, LockScreenCardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            7001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NotificationChannels.CHANNEL_LOCK_SCREEN_CARD_V1)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("نور يومك")
            .setContentText("عرض الآية أو الذكر على شاشة القفل مفعّل")
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setSilent(true)
            .setContentIntent(openPi)
            .build()
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            runCatching { unregisterReceiver(screenReceiver) }
            receiverRegistered = false
        }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        // Distinct from MorningEveningAdhkarReceiver (6001/6002) to avoid notification ID collision
        const val NOTIFICATION_ID = 7001
        const val ACTION_REFRESH = "com.nooryawmak.action.LOCKSCREEN_REFRESH"
        const val ACTION_NEXT_ITEM = "com.nooryawmak.action.LOCKSCREEN_NEXT"
        const val ACTION_STOP = "com.nooryawmak.action.LOCKSCREEN_STOP"

        fun syncWithSettings(context: Context, enabled: Boolean) {
            if (enabled) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (!nm.areNotificationsEnabled()) return
                val intent = Intent(context, LockScreenContentService::class.java).apply {
                    action = ACTION_REFRESH
                }
                runCatching {
                    ContextCompat.startForegroundService(context, intent)
                }
            } else {
                runCatching {
                    context.stopService(Intent(context, LockScreenContentService::class.java))
                }
            }
        }

        fun cycleNext(context: Context) {
            val intent = Intent(context, LockScreenContentService::class.java).apply {
                action = ACTION_NEXT_ITEM
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }
}

class LockScreenActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == LockScreenContentService.ACTION_NEXT_ITEM) {
            LockScreenContentService.cycleNext(context.applicationContext)
        }
    }
}
