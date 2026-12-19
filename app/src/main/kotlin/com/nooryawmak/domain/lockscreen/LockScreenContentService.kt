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
import android.widget.RemoteViews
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
import kotlinx.coroutines.runBlocking

/**
 * Lightweight background service that listens to ACTION_SCREEN_OFF / ACTION_SCREEN_ON /
 * ACTION_USER_PRESENT so the Lock Screen Quran Ayah / Dhikr card automatically changes
 * every single time the user locks and unlocks their phone.
 */
class LockScreenContentService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var receiverRegistered = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // Prepare a brand-new Ayah/Dhikr immediately when locking so it is already
                    // waiting crisply on the lock screen the instant the user lights it up!
                    scope.launch {
                        val item = LockScreenContentProvider.getCurrentOrNextItem(
                            applicationContext,
                            advance = true
                        )
                        updateNotification(item)
                    }
                }
                Intent.ACTION_SCREEN_ON -> {
                    scope.launch {
                        val settings = SettingsDataStore(applicationContext).getSnapshot()
                        if (settings.lockScreenCardEnabled && settings.lockScreenFullScreenEnabled) {
                            val item = LockScreenContentProvider.getCurrentOrNextItem(
                                applicationContext,
                                advance = false
                            )
                            val launch = Intent(applicationContext, LockScreenCardActivity::class.java).apply {
                                addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                                )
                                putExtra(LockScreenCardActivity.EXTRA_ITEM_ID, item.id)
                            }
                            runCatching { startActivity(launch) }
                        }
                    }
                }
                Intent.ACTION_USER_PRESENT -> {
                    scope.launch {
                        val item = LockScreenContentProvider.getCurrentOrNextItem(
                            applicationContext,
                            advance = true
                        )
                        updateNotification(item)
                    }
                }
            }
        }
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

        val advance = intent?.action == ACTION_NEXT_ITEM
        val initialItem = LockScreenContentProvider.getCurrentOrNextItem(
            applicationContext,
            advance = advance
        )
        val notification = buildLockScreenNotification(initialItem)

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
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            runCatching { nm.notify(NOTIFICATION_ID, notification) }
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

    private fun updateNotification(item: LockScreenCardItem) {
        val settings = runBlocking { SettingsDataStore(applicationContext).getSnapshot() }
        if (!settings.lockScreenCardEnabled) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(NOTIFICATION_ID, buildLockScreenNotification(item)) }
    }

    private fun buildLockScreenNotification(item: LockScreenCardItem): Notification {
        val openCardIntent = Intent(this, LockScreenCardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(LockScreenCardActivity.EXTRA_ITEM_ID, item.id)
        }
        val openCardPi = PendingIntent.getActivity(
            this,
            6001,
            openCardIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextIntent = Intent(this, LockScreenActionReceiver::class.java).apply {
            action = ACTION_NEXT_ITEM
        }
        val nextPi = PendingIntent.getBroadcast(
            this,
            6002,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteViews = RemoteViews(packageName, R.layout.lock_screen_card_notification).apply {
            setTextViewText(R.id.lock_card_badge, "نور يومك · ${item.type.badgeAr}")
            setTextViewText(R.id.lock_card_text, item.text)
            setTextViewText(R.id.lock_card_source, item.sourceAr)
            setOnClickPendingIntent(R.id.lock_card_refresh, nextPi)
            setOnClickPendingIntent(R.id.lock_card_root, openCardPi)
        }

        return NotificationCompat.Builder(this, NotificationChannels.CHANNEL_LOCK_SCREEN_CARD_V1)
            .setSmallIcon(R.drawable.ic_crescent_logo)
            .setContentTitle("نور يومك · ${item.type.badgeAr}")
            .setContentText(item.text)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setSilent(true)
            .setContentIntent(openCardPi)
            .addAction(0, "تغيير ↻", nextPi)
            .addAction(0, "عرض البطاقة", openCardPi)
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
        const val NOTIFICATION_ID = 6001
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
