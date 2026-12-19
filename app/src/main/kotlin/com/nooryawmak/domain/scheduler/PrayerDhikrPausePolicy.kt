package com.nooryawmak.domain.scheduler

import com.nooryawmak.data.model.PrayerDaySchedule
import com.nooryawmak.data.model.PrayerName
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max

data class PrayerPauseWindow(
    val startEpochMs: Long,
    val endEpochMs: Long,
    val prayerNamesAr: List<String>
) {
    fun contains(epochMs: Long): Boolean = epochMs in startEpochMs until endEpochMs
}

data class NextDhikrScheduleResult(
    val triggerAtEpochMs: Long,
    val skippedPauseOccurrences: Int,
    val activePauseAtNow: PrayerPauseWindow?
)

/**
 * Centralized scheduler policy that pauses ONLY scheduled Dhikr reminders around
 * the 5 obligatory prayers (Fajr, Dhuhr, Asr, Maghrib, Isha):
 *   - Starts 1 minute BEFORE prayer time: [P - 1 min]
 *   - Lasts 5 minutes total: [P - 1 min, P + 4 min)
 *   - Resumes immediately at [P + 4 min] (e.g., 6:00 PM Maghrib -> pauses 5:59 PM..6:03:59 PM, resumes 6:04 PM)
 *   - Merges overlapping pause windows cleanly so there is never an accidental resume between adjacent prayers.
 *   - Skips any Dhikr occurrence landing inside a pause window without delaying into the prayer or bursting missed alerts.
 */
object PrayerDhikrPausePolicy {

    const val PAUSE_BEFORE_MINUTES = 1L
    const val TOTAL_PAUSE_MINUTES = 5L
    const val PAUSE_AFTER_EXCLUSIVE_MINUTES = TOTAL_PAUSE_MINUTES - PAUSE_BEFORE_MINUTES // 4 min

    val monitoredPrayers: List<PrayerName> = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )

    fun buildPauseWindowsFromSchedules(
        schedules: List<Pair<LocalDate, PrayerDaySchedule>>,
        zone: ZoneId
    ): List<PrayerPauseWindow> {
        val raw = mutableListOf<PrayerPauseWindow>()
        for ((date, schedule) in schedules) {
            for (prayer in monitoredPrayers) {
                val mins = schedule.minutesFor(prayer)
                val normalizedMins = ((mins % 1440) + 1440) % 1440
                val prayerInstant = date
                    .atTime(normalizedMins / 60, normalizedMins % 60)
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()

                val startMs = prayerInstant - PAUSE_BEFORE_MINUTES * 60_000L
                val endMs = prayerInstant + PAUSE_AFTER_EXCLUSIVE_MINUTES * 60_000L
                raw.add(PrayerPauseWindow(startMs, endMs, listOf(prayer.arabicName)))
            }
        }
        return mergeOverlappingWindows(raw)
    }

    fun mergeOverlappingWindows(windows: List<PrayerPauseWindow>): List<PrayerPauseWindow> {
        if (windows.isEmpty()) return emptyList()
        val sorted = windows.sortedBy { it.startEpochMs }
        val merged = mutableListOf(sorted.first())

        for (i in 1 until sorted.size) {
            val next = sorted[i]
            val current = merged.last()
            if (next.startEpochMs <= current.endEpochMs) {
                merged[merged.lastIndex] = PrayerPauseWindow(
                    startEpochMs = current.startEpochMs,
                    endEpochMs = max(current.endEpochMs, next.endEpochMs),
                    prayerNamesAr = (current.prayerNamesAr + next.prayerNamesAr).distinct()
                )
            } else {
                merged.add(next)
            }
        }
        return merged
    }

    fun windowsAroundEpoch(
        epochMs: Long,
        zone: ZoneId,
        scheduleProvider: (LocalDate) -> PrayerDaySchedule
    ): List<PrayerPauseWindow> {
        val localDate = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
        val days = listOf(localDate.minusDays(1), localDate, localDate.plusDays(1))
        val schedules = days.map { d -> d to scheduleProvider(d) }
        return buildPauseWindowsFromSchedules(schedules, zone)
    }

    fun activePauseWindowAt(
        epochMs: Long,
        windows: List<PrayerPauseWindow>
    ): PrayerPauseWindow? {
        return windows.firstOrNull { it.contains(epochMs) }
    }

    fun isDhikrPausedAt(
        epochMs: Long,
        zone: ZoneId,
        scheduleProvider: (LocalDate) -> PrayerDaySchedule
    ): Boolean {
        val windows = windowsAroundEpoch(epochMs, zone, scheduleProvider)
        return activePauseWindowAt(epochMs, windows) != null
    }

    fun computeNextEligibleTrigger(
        nowEpochMs: Long,
        intervalMinutes: Int,
        zone: ZoneId,
        scheduleProvider: (LocalDate) -> PrayerDaySchedule,
        activeWindowAdjuster: ((Long) -> Long)? = null
    ): NextDhikrScheduleResult {
        val safeIntervalMs = intervalMinutes.coerceIn(1, 60) * 60_000L
        val nowWindows = windowsAroundEpoch(nowEpochMs, zone, scheduleProvider)
        val activeAtNow = activePauseWindowAt(nowEpochMs, nowWindows)

        var candidateMs = nowEpochMs + safeIntervalMs
        if (activeWindowAdjuster != null) {
            val adjusted = activeWindowAdjuster(candidateMs)
            if (adjusted > candidateMs) {
                candidateMs = adjusted
            }
        }
        var skipped = 0
        var guard = 0

        while (guard < 1440) {
            if (activeWindowAdjuster != null) {
                val adjusted = activeWindowAdjuster(candidateMs)
                if (adjusted > candidateMs) {
                    candidateMs = adjusted
                }
            }
            val windows = windowsAroundEpoch(candidateMs, zone, scheduleProvider)
            val blockingWindow = activePauseWindowAt(candidateMs, windows)
            if (blockingWindow == null) {
                break
            }
            // Skip any reminder occurrence scheduled inside a prayer pause window
            // rather than delaying it into the prayer or delivering missed alerts in a burst.
            skipped++
            candidateMs += safeIntervalMs
            guard++
        }

        return NextDhikrScheduleResult(
            triggerAtEpochMs = candidateMs,
            skippedPauseOccurrences = skipped,
            activePauseAtNow = activeAtNow
        )
    }
}
