package com.nooryawmak.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.nooryawmak.MainActivity
import com.nooryawmak.R
import com.nooryawmak.data.local.prefs.SettingsDataStore
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class NoorPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private val widgetAdhkar = listOf(
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
            "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ"
        )

        fun updateAll(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, NoorPrayerWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                ids.forEach { updateSingleWidget(context, manager, it) }
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_noor_prayer)

            runCatching {
                val settings = runBlocking { SettingsDataStore(context).getSnapshot() }
                val zone = runCatching { ZoneId.of(settings.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
                val today = LocalDate.now(zone)
                val nowTime = LocalTime.now(zone)
                val nowMinutes = nowTime.hour * 60 + nowTime.minute
                val method = CalculationMethod.entries.firstOrNull { it.id == settings.calculationMethodId }
                    ?: CalculationMethod.EGYPTIAN

                val schedule = PrayerTimeCalculator.calculateDay(
                    date = today,
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timeZoneId = settings.timeZoneId,
                    method = method,
                    cityName = settings.cityName
                )

                val ordered = listOf(
                    PrayerName.FAJR,
                    PrayerName.SUNRISE,
                    PrayerName.DHUHR,
                    PrayerName.ASR,
                    PrayerName.MAGHRIB,
                    PrayerName.ISHA
                )
                val nextPrayer = ordered.firstOrNull { schedule.minutesFor(it) > nowMinutes } ?: PrayerName.FAJR
                val nextMinutes = if (ordered.any { schedule.minutesFor(it) > nowMinutes }) {
                    schedule.minutesFor(nextPrayer)
                } else {
                    PrayerTimeCalculator.calculateDay(
                        date = today.plusDays(1),
                        latitude = settings.latitude,
                        longitude = settings.longitude,
                        timeZoneId = settings.timeZoneId,
                        method = method,
                        cityName = settings.cityName
                    ).fajrMinutes
                }

                val nextTimeStr = PrayerTimeCalculator.formatMinutesArabic(nextMinutes)
                val cityShort = settings.cityName.substringBefore("،")
                val dhikr = widgetAdhkar[today.dayOfYear % widgetAdhkar.size]

                views.setTextViewText(R.id.widget_city_name, cityShort)
                views.setTextViewText(R.id.widget_next_prayer_name, "الصلاة القادمة: ${nextPrayer.arabicName}")
                views.setTextViewText(R.id.widget_next_prayer_time, nextTimeStr)
                views.setTextViewText(R.id.widget_daily_dhikr, dhikr)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                9100,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
