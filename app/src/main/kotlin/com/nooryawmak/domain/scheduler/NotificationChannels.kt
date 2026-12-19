package com.nooryawmak.domain.scheduler

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import androidx.annotation.RawRes
import com.nooryawmak.R

data class DhikrRawAudioChannel(
    val fileName: String,
    val channelId: String,
    val channelNameAr: String,
    @RawRes val rawResId: Int
)

data class DhikrChannelAudit(
    val areNotificationsEnabled: Boolean,
    val anyCustomChannelMuted: Boolean,
    val anyCustomChannelSystemModified: Boolean
)

object NotificationChannels {
    private val LEGACY_CHANNEL_IDS = listOf(
        "noor_adhan_channel",
        "noor_adhan_silent_channel",
        "noor_dhikr_channel",
        "noor_dhikr_silent_channel",
        "noor_qiyam_channel",
        "noor_quran_channel",
        "noor_weekly_creator_channel"
    )

    // Silent-sound channels used when NoorAudioEngine handles full audio playback (never overlaps default ringtone)
    const val CHANNEL_ADHAN_ENGINE_V2 = "noor_adhan_engine_v2"
    const val CHANNEL_ADHAN_RAW_FALLBACK_V2 = "noor_adhan_raw_fallback_v2"
    const val CHANNEL_ADHAN_NORMAL_V2 = "noor_adhan_normal_v2"
    const val CHANNEL_ADHAN_SILENT_V2 = "noor_adhan_silent_v2"

    const val CHANNEL_DHIKR_ENGINE_SILENT_V2 = "noor_dhikr_engine_silent_v2"
    const val CHANNEL_DHIKR_SILENT_V2 = "noor_dhikr_silent_v2"

    const val CHANNEL_QIYAM_ENGINE_V2 = "noor_qiyam_engine_v2"
    const val CHANNEL_QIYAM_NORMAL_V2 = "noor_qiyam_normal_v2"

    const val CHANNEL_QURAN_V2 = "noor_quran_v2"
    const val CHANNEL_QURAN_SILENT_V2 = "noor_quran_silent_v2"

    const val CHANNEL_WEEKLY_CREATOR_ENGINE_V2 = "noor_weekly_creator_engine_v2"
    const val CHANNEL_MORNING_EVENING_ENGINE_V2 = "noor_morning_evening_engine_v2"
    const val CHANNEL_LOCK_SCREEN_CARD_V1 = "noor_lock_screen_card_v1"

    val dhikrCustomChannels: List<DhikrRawAudioChannel> = listOf(
        DhikrRawAudioChannel(
            fileName = "dhikr_subhanallah.mp3",
            channelId = "noor_dhikr_v2_subhanallah",
            channelNameAr = "أذكار: سبحان الله",
            rawResId = R.raw.dhikr_subhanallah
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_alhamdulillah.mp3",
            channelId = "noor_dhikr_v2_alhamdulillah",
            channelNameAr = "أذكار: الحمد لله",
            rawResId = R.raw.dhikr_alhamdulillah
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_allahuakbar.mp3",
            channelId = "noor_dhikr_v2_allahuakbar",
            channelNameAr = "أذكار: الله أكبر",
            rawResId = R.raw.dhikr_allahuakbar
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_tahlil.mp3",
            channelId = "noor_dhikr_v2_tahlil",
            channelNameAr = "أذكار: لا إله إلا الله",
            rawResId = R.raw.dhikr_tahlil
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_hawqala.mp3",
            channelId = "noor_dhikr_v2_hawqala",
            channelNameAr = "أذكار: لا حول ولا قوة إلا بالله",
            rawResId = R.raw.dhikr_hawqala
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_tasbih_combined.mp3",
            channelId = "noor_dhikr_v2_tasbih_combined",
            channelNameAr = "أذكار: سبحان الله وبحمده سبحان الله العظيم",
            rawResId = R.raw.dhikr_tasbih_combined
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_salat_nabi_full.mp3",
            channelId = "noor_dhikr_v2_salat_nabi_full",
            channelNameAr = "أذكار: الصلاة على النبي ﷺ",
            rawResId = R.raw.dhikr_salat_nabi_full
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_istighfar.mp3",
            channelId = "noor_dhikr_v2_istighfar",
            channelNameAr = "أذكار: أستغفر الله العظيم",
            rawResId = R.raw.dhikr_istighfar
        ),
        DhikrRawAudioChannel(
            fileName = "dhikr_maghfirah.mp3",
            channelId = "noor_dhikr_v2_maghfirah",
            channelNameAr = "أذكار: دعاء المغفرة",
            rawResId = R.raw.dhikr_maghfirah
        ),
        DhikrRawAudioChannel(
            fileName = "dua_rizq_01.mp3",
            channelId = "noor_dhikr_v2_dua_rizq",
            channelNameAr = "أذكار وأدعية: دعاء الرزق",
            rawResId = R.raw.dua_rizq_01
        ),
        DhikrRawAudioChannel(
            fileName = "dua_istighfar_01.mp3",
            channelId = "noor_dhikr_v2_dua_istighfar",
            channelNameAr = "أذكار وأدعية: سيد الاستغفار",
            rawResId = R.raw.dua_istighfar_01
        ),
        DhikrRawAudioChannel(
            fileName = "dua_tamaninah_01.mp3",
            channelId = "noor_dhikr_v2_dua_tamaninah",
            channelNameAr = "أذكار وأدعية: دعاء الطمأنينة",
            rawResId = R.raw.dua_tamaninah_01
        ),
        DhikrRawAudioChannel(
            fileName = "dua_parents_02.mp3",
            channelId = "noor_dhikr_v2_dua_parents",
            channelNameAr = "أذكار وأدعية: دعاء الوالدين",
            rawResId = R.raw.dua_parents_02
        ),
        DhikrRawAudioChannel(
            fileName = "dua_yunus_01.mp3",
            channelId = "noor_dhikr_v2_dua_yunus",
            channelNameAr = "أذكار وأدعية: دعاء ذي النون",
            rawResId = R.raw.dua_yunus_01
        )
    )

    fun rawSoundUri(context: Context, @RawRes rawResId: Int): Uri {
        return Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawResId")
    }

    fun dhikrChannelForAudioFile(fileName: String): DhikrRawAudioChannel? {
        return dhikrCustomChannels.firstOrNull { it.fileName == fileName }
    }

    fun createAll(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Delete old v1 channels that lacked explicit setSound(...) configuration on existing installs
        LEGACY_CHANNEL_IDS.forEach { oldId ->
            runCatching { manager.deleteNotificationChannel(oldId) }
        }

        val speechNotificationAudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val alarmAudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val staticChannels = listOf(
            NotificationChannel(
                CHANNEL_ADHAN_ENGINE_V2,
                "مواقيت الصلاة والأذان الكامل",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات مواقيت الصلاة مع تشغيل الأذان الكامل دون تداخل مع نغمة النظام"
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_ADHAN_RAW_FALLBACK_V2,
                "مواقيت الصلاة (أذان احتياطي)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "قناة احتياطية لصوت الأذان عند تقييد التشغيل في الخلفية من النظام"
                setSound(rawSoundUri(context, R.raw.adhan_main), alarmAudioAttributes)
                enableVibration(true)
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_ADHAN_NORMAL_V2,
                "مواقيت الصلاة (تنبيه قياسي)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه قياسي لمواقيت الصلاة عند عدم اختيار الأذان الكامل"
                setSound(
                    android.provider.Settings.System.DEFAULT_NOTIFICATION_URI,
                    Notification.AUDIO_ATTRIBUTES_DEFAULT
                )
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_ADHAN_SILENT_V2,
                "مواقيت الصلاة (صامت)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات مواقيت الصلاة الصامتة"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_DHIKR_ENGINE_SILENT_V2,
                "تذكير الأذكار (ملف مخصص)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "قناة مخصصة لعرض إشعار الذكر عند تشغيل ملف صوتي مستورد دون تداخل نغمة النظام"
                setSound(null, null)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_DHIKR_SILENT_V2,
                "تذكير الأذكار (صامت)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "تنبيهات الأذكار الصامتة بدون نغمة"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_QIYAM_ENGINE_V2,
                "تذكير قيام الليل",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه مستقل لقيام الليل بين العشاء والفجر دون تداخل مع نغمة النظام"
                setSound(null, null)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_QIYAM_NORMAL_V2,
                "تذكير قيام الليل (تنبيه قياسي)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه قياسي لقيام الليل"
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_QURAN_V2,
                "الآية القرآنية اليومية",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعار الآية اليومية من القرآن الكريم"
            },
            NotificationChannel(
                CHANNEL_QURAN_SILENT_V2,
                "الآية القرآنية اليومية (صامت)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار الآية اليومية بدون صوت"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_WEEKLY_CREATOR_ENGINE_V2,
                "دعوة لصانع التطبيق (أسبوعي)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكير أسبوعي مستقل للدعاء لصانع التطبيق وأهله دون نغمة افتراضية متداخلة"
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_MORNING_EVENING_ENGINE_V2,
                "أذكار الصباح والمساء",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "التشغيل التلقائي لأذكار الصباح والمساء الصوتية دون تداخل مع نغمة النظام"
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_LOCK_SCREEN_CARD_V1,
                "آية وذكر شاشة القفل",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نص هادئ (آية أو ذكر) يظهر أسفل الساعة على خلفية القفل دون تغييرها"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        )

        val customDhikrChannels = dhikrCustomChannels.map { spec ->
            NotificationChannel(
                spec.channelId,
                spec.channelNameAr,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعار ذكر مخصص الصوت: ${spec.channelNameAr}"
                setSound(rawSoundUri(context, spec.rawResId), speechNotificationAudioAttributes)
                enableVibration(true)
            }
        }

        (staticChannels + customDhikrChannels).forEach { manager.createNotificationChannel(it) }
    }

    fun inspectDhikrChannelState(context: Context): DhikrChannelAudit {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationsEnabled = manager.areNotificationsEnabled()
        var anyMuted = false
        var anySystemModified = false
        for (spec in dhikrCustomChannels) {
            val existing = manager.getNotificationChannel(spec.channelId) ?: continue
            if (existing.importance == NotificationManager.IMPORTANCE_NONE) {
                anyMuted = true
            }
            val expectedUri = rawSoundUri(context, spec.rawResId)
            if (existing.sound != expectedUri) {
                anySystemModified = true
            }
        }
        return DhikrChannelAudit(
            areNotificationsEnabled = notificationsEnabled,
            anyCustomChannelMuted = anyMuted,
            anyCustomChannelSystemModified = anySystemModified
        )
    }
}
