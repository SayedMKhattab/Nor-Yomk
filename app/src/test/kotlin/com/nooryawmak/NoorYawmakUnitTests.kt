package com.nooryawmak

import com.nooryawmak.data.local.db.DhikrEntity
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.model.PrayerNotificationMode
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.QiyamTimeValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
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
}
