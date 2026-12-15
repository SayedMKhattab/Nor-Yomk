package com.nooryawmak.data.repository

import android.content.Context
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.db.PrayerDayCacheEntity
import com.nooryawmak.data.local.prefs.AppSettings
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.HadithDto
import com.nooryawmak.data.model.HadithJsonRoot
import com.nooryawmak.data.model.PrayerDaySchedule
import com.nooryawmak.data.model.QuranJsonRoot
import com.nooryawmak.data.model.QuranSurahDto
import com.nooryawmak.data.model.TafsirJsonRoot
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

class IslamicContentRepository(
    private val context: Context,
    private val db: NoorDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedSurahs: List<QuranSurahDto>? = null

    @Volatile
    private var cachedHadiths: List<HadithDto>? = null

    @Volatile
    private var cachedTafsirs: List<String>? = null

    suspend fun loadQuranSurahs(): List<QuranSurahDto> = withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }
        val raw = context.assets.open("data/quran_uthmani.json").bufferedReader().use { it.readText() }
        val root = json.decodeFromString<QuranJsonRoot>(raw)
        cachedSurahs = root.surahs
        root.surahs
    }

    suspend fun loadQuranTafsirs(): List<String> = withContext(Dispatchers.IO) {
        cachedTafsirs?.let { return@withContext it }
        val raw = context.assets.open("data/tafsir_muyassar.json").bufferedReader().use { it.readText() }
        val root = json.decodeFromString<TafsirJsonRoot>(raw)
        cachedTafsirs = root.ayahTafsirs
        root.ayahTafsirs
    }

    suspend fun loadHadiths(): List<HadithDto> = withContext(Dispatchers.IO) {
        cachedHadiths?.let { return@withContext it }
        val raw = context.assets.open("data/hadiths_verified.json").bufferedReader().use { it.readText() }
        val root = json.decodeFromString<HadithJsonRoot>(raw)
        cachedHadiths = root.hadiths
        root.hadiths
    }

    suspend fun cacheMonthlyPrayerSchedule(settings: AppSettings): PrayerDaySchedule =
        withContext(Dispatchers.IO) {
            val method = CalculationMethod.entries.firstOrNull { it.id == settings.calculationMethodId }
                ?: CalculationMethod.EGYPTIAN
            val today = LocalDate.now()
            val days = (0L until 30L).map { offset ->
                val date = today.plusDays(offset)
                val day = PrayerTimeCalculator.calculateDay(
                    date = date,
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timeZoneId = settings.timeZoneId,
                    method = method,
                    cityName = settings.cityName
                )
                PrayerDayCacheEntity(
                    dateIso = day.dateIso,
                    fajrMinutes = day.fajrMinutes,
                    sunriseMinutes = day.sunriseMinutes,
                    dhuhrMinutes = day.dhuhrMinutes,
                    asrMinutes = day.asrMinutes,
                    maghribMinutes = day.maghribMinutes,
                    ishaMinutes = day.ishaMinutes,
                    calculationMethodId = day.calculationMethodId,
                    cityName = day.cityName,
                    cachedAtEpochMs = System.currentTimeMillis()
                )
            }
            db.prayerScheduleDao().upsertAll(days)
            val first = days.first()
            PrayerDaySchedule(
                dateIso = first.dateIso,
                fajrMinutes = first.fajrMinutes,
                sunriseMinutes = first.sunriseMinutes,
                dhuhrMinutes = first.dhuhrMinutes,
                asrMinutes = first.asrMinutes,
                maghribMinutes = first.maghribMinutes,
                ishaMinutes = first.ishaMinutes,
                calculationMethodId = first.calculationMethodId,
                cityName = first.cityName
            )
        }
}
