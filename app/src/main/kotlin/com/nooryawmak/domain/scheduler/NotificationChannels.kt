package com.nooryawmak.domain.scheduler

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val CHANNEL_ADHAN = "noor_adhan_channel"
    const val CHANNEL_ADHAN_SILENT = "noor_adhan_silent_channel"
    const val CHANNEL_DHIKR = "noor_dhikr_channel"
    const val CHANNEL_DHIKR_SILENT = "noor_dhikr_silent_channel"
    const val CHANNEL_QIYAM = "noor_qiyam_channel"
    const val CHANNEL_QURAN = "noor_quran_channel"
    const val CHANNEL_WEEKLY_CREATOR = "noor_weekly_creator_channel"

    fun createAll(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channels = listOf(
            NotificationChannel(
                CHANNEL_ADHAN,
                "مواقيت الصلاة والأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات مواقيت الصلاة والأذان المستقلة"
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_ADHAN_SILENT,
                "مواقيت الصلاة (صامت)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات مواقيت الصلاة الصامتة"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_DHIKR,
                "تذكير الأذكار العشوائي",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الأذكار الدورية المستقلة"
            },
            NotificationChannel(
                CHANNEL_DHIKR_SILENT,
                "تذكير الأذكار (صامت)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "تنبيهات الأذكار بدون صوت"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_QIYAM,
                "تذكير قيام الليل",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه مستقل لقيام الليل بين العشاء والفجر"
            },
            NotificationChannel(
                CHANNEL_QURAN,
                "الآية القرآنية اليومية",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعار الآية اليومية من القرآن الكريم"
            },
            NotificationChannel(
                CHANNEL_WEEKLY_CREATOR,
                "دعوة لصانع التطبيق (أسبوعي)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكير أسبوعي مستقل للدعاء لصانع التطبيق وأهله"
            }
        )

        channels.forEach { manager.createNotificationChannel(it) }
    }
}
