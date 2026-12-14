package com.nooryawmak

import com.nooryawmak.data.local.db.DhikrEntity
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.PrayerDaySchedule
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import com.nooryawmak.domain.scheduler.PrayerDhikrPausePolicy
import com.nooryawmak.domain.scheduler.PrayerPauseWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

class NoorYawmakUnitTests {

    @Test
    fun `default prayer settings match specification`() {
        assertEquals(PrayerNotificationMode.FULL_ADHAN, PrayerName.FAJR.defaultMode)
        assertEquals(PrayerNotificationMode.DISABLED, PrayerName.SUNRISE.defaultMode)
        assertEquals(PrayerNotificationMode.FULL_ADHAN, PrayerName.DHUHR.defaultMode)
        assertEquals(PrayerNotificationMode.FULL_ADHAN, PrayerName.ASR.defaultMode)
        assertEquals(PrayerNotificationMode.FULL_ADHAN, PrayerName.MAGHRIB.defaultMode)
        assertEquals(PrayerNotificationMode.FULL_ADHAN, PrayerName.ISHA.defaultMode)
    }

    @Test
    fun `offline cairo prayer times calculate in valid chronological order`() {
        val schedule = PrayerTimeCalculator.calculateDay(
            date = LocalDate.of(2026, 6, 15),
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            method = CalculationMethod.EGYPTIAN,
            cityName = "القاهرة"
        )
        assertTrue(schedule.fajrMinutes < schedule.sunriseMinutes)
        assertTrue(schedule.sunriseMinutes < schedule.dhuhrMinutes)
        assertTrue(schedule.dhuhrMinutes < schedule.asrMinutes)
        assertTrue(schedule.asrMinutes < schedule.maghribMinutes)
        assertTrue(schedule.maghribMinutes < schedule.ishaMinutes)
    }

    @Test
    fun `qiyam validator strictly enforces time after isha and before fajr`() {
        val isha = 19 * 60 + 30 // 19:30
        val fajr = 4 * 60 + 30  // 04:30

        assertTrue(QiyamTimeValidator.isTimeWithinNightWindow(22, 0, isha, fajr).isValid)
        assertTrue(QiyamTimeValidator.isTimeWithinNightWindow(3, 15, isha, fajr).isValid)

        assertFalse(QiyamTimeValidator.isTimeWithinNightWindow(19, 30, isha, fajr).isValid)
        assertFalse(QiyamTimeValidator.isTimeWithinNightWindow(14, 0, isha, fajr).isValid)
        assertFalse(QiyamTimeValidator.isTimeWithinNightWindow(4, 30, isha, fajr).isValid)
        assertFalse(QiyamTimeValidator.isTimeWithinNightWindow(5, 0, isha, fajr).isValid)
    }

    @Test
    fun `dhikr reminder interval clamps strictly between 1 and 60 minutes`() {
        assertEquals(1, DhikrReminderSelector.clampInterval(0))
        assertEquals(1, DhikrReminderSelector.clampInterval(-5))
        assertEquals(15, DhikrReminderSelector.clampInterval(15))
        assertEquals(60, DhikrReminderSelector.clampInterval(60))
        assertEquals(60, DhikrReminderSelector.clampInterval(120))
    }

    @Test
    fun `dhikr random selector avoids immediate repeats when pool has multiple items`() {
        val pool: List<DhikrEntity> = IslamicContentSeed.initialAdhkar()
        val lastId = pool.first().id
        val rng = Random(42)
        repeat(25) {
            val next = DhikrReminderSelector.selectNextDhikr(pool, lastId, randomMode = true, random = rng)
            assertNotEquals(lastId, next?.id)
        }
    }

    @Test
    fun `audio categories maintain strictly separate asset folders`() {
        val folders = AudioCategory.entries.map { it.assetFolder }.toSet()
        assertEquals(4, folders.size)
        assertTrue(folders.contains("audio/adhan"))
        assertTrue(folders.contains("audio/adhkar"))
        assertTrue(folders.contains("audio/quran"))
        assertTrue(folders.contains("audio/dua"))
    }

    @Test
    fun `dhikr pause window stops 1 minute before maghrib and resumes at 6_04 PM`() {
        val zone = ZoneId.of("Africa/Cairo")
        val day = LocalDate.of(2026, 6, 15)
        val schedule = PrayerDaySchedule(
            dateIso = day.toString(),
            fajrMinutes = 4 * 60 + 10,
            sunriseMinutes = 5 * 60 + 50,
            dhuhrMinutes = 12 * 60 + 55,
            asrMinutes = 16 * 60 + 30,
            maghribMinutes = 18 * 60 + 0, // 6:00 PM
            ishaMinutes = 19 * 60 + 30,
            calculationMethodId = CalculationMethod.EGYPTIAN.id,
            cityName = "القاهرة"
        )
        val provider: (LocalDate) -> PrayerDaySchedule = { d -> schedule.copy(dateIso = d.toString()) }

        fun epoch(hour: Int, minute: Int, second: Int = 0): Long =
            day.atTime(hour, minute, second).atZone(zone).toInstant().toEpochMilli()

        // 5:58 PM is outside pause -> NOT paused
        assertFalse(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(17, 58, 0), zone, provider))
        // 5:59 PM (1 minute before 6:00 PM) -> PAUSED
        assertTrue(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(17, 59, 0), zone, provider))
        // 6:00 PM (Maghrib) -> PAUSED
        assertTrue(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(18, 0, 0), zone, provider))
        // 6:03:59 PM -> PAUSED (5-minute total pause: 17:59..18:03:59)
        assertTrue(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(18, 3, 59), zone, provider))
        // 6:04 PM -> RESUMES normally
        assertFalse(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(18, 4, 0), zone, provider))
        // Sunrise does NOT pause Dhikr
        assertFalse(PrayerDhikrPausePolicy.isDhikrPausedAt(epoch(5, 50, 0), zone, provider))
    }

    @Test
    fun `scheduled dhikr inside prayer pause is skipped without burst or prayer delay`() {
        val zone = ZoneId.of("Africa/Cairo")
        val day = LocalDate.of(2026, 6, 15)
        val schedule = PrayerDaySchedule(
            dateIso = day.toString(),
            fajrMinutes = 4 * 60 + 10,
            sunriseMinutes = 5 * 60 + 50,
            dhuhrMinutes = 12 * 60 + 55,
            asrMinutes = 16 * 60 + 30,
            maghribMinutes = 18 * 60 + 0,
            ishaMinutes = 19 * 60 + 30,
            calculationMethodId = CalculationMethod.EGYPTIAN.id,
            cityName = "القاهرة"
        )
        val provider: (LocalDate) -> PrayerDaySchedule = { d -> schedule.copy(dateIso = d.toString()) }
        val fiveFiftyMs = day.atTime(17, 50, 0).atZone(zone).toInstant().toEpochMilli()

        // 10-minute interval at 5:50 -> 6:00 falls inside [5:59, 6:04), so skipped -> resumes cleanly at 6:10
        val tenMinPlan = PrayerDhikrPausePolicy.computeNextEligibleTrigger(
            nowEpochMs = fiveFiftyMs,
            intervalMinutes = 10,
            zone = zone,
            scheduleProvider = provider
        )
        assertEquals(1, tenMinPlan.skippedPauseOccurrences)
        assertEquals(day.atTime(18, 10, 0).atZone(zone).toInstant().toEpochMilli(), tenMinPlan.triggerAtEpochMs)

        // 1-minute interval at 5:58 -> skips 5:59..6:03 -> resumes exactly at 6:04 PM
        val fiveFiftyEightMs = day.atTime(17, 58, 0).atZone(zone).toInstant().toEpochMilli()
        val oneMinPlan = PrayerDhikrPausePolicy.computeNextEligibleTrigger(
            nowEpochMs = fiveFiftyEightMs,
            intervalMinutes = 1,
            zone = zone,
            scheduleProvider = provider
        )
        assertEquals(5, oneMinPlan.skippedPauseOccurrences)
        assertEquals(day.atTime(18, 4, 0).atZone(zone).toInstant().toEpochMilli(), oneMinPlan.triggerAtEpochMs)
    }

    @Test
    fun `overlapping prayer pause windows merge safely without resuming in between`() {
        val w1 = PrayerPauseWindow(startEpochMs = 100_000L, endEpochMs = 400_000L, prayerNamesAr = listOf("المغرب"))
        val w2 = PrayerPauseWindow(startEpochMs = 350_000L, endEpochMs = 650_000L, prayerNamesAr = listOf("العشاء"))
        val merged = PrayerDhikrPausePolicy.mergeOverlappingWindows(listOf(w2, w1))

        assertEquals(1, merged.size)
        assertEquals(100_000L, merged.first().startEpochMs)
        assertEquals(650_000L, merged.first().endEpochMs)
        assertTrue(merged.first().contains(380_000L))
        assertTrue(merged.first().contains(400_000L))
        assertFalse(merged.first().contains(650_000L))
    }
}
