package com.nooryawmak.domain.dhikr

import com.nooryawmak.data.local.db.DhikrEntity
import java.time.ZonedDateTime
import kotlin.random.Random

object DhikrReminderSelector {

    const val MIN_INTERVAL_MINUTES = 1
    const val MAX_INTERVAL_MINUTES = 60

    fun clampInterval(minutes: Int): Int {
        return minutes.coerceIn(MIN_INTERVAL_MINUTES, MAX_INTERVAL_MINUTES)
    }

    fun isWithinActiveHours(currentHour: Int, startHour: Int, endHour: Int): Boolean {
        return isWithinActiveWindow(
            currentHour = currentHour,
            currentMinute = 0,
            startHour = startHour,
            startMinute = 0,
            endHour = endHour,
            endMinute = 0,
            is24Hours = (startHour == endHour)
        )
    }

    fun isWithinActiveWindow(
        currentHour: Int,
        currentMinute: Int,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        is24Hours: Boolean = false
    ): Boolean {
        if (is24Hours) return true
        val startTotal = (startHour.coerceIn(0, 23) * 60) + startMinute.coerceIn(0, 59)
        val endTotal = (endHour.coerceIn(0, 23) * 60) + endMinute.coerceIn(0, 59)
        if (startTotal == endTotal) return true
        val nowTotal = (currentHour.coerceIn(0, 23) * 60) + currentMinute.coerceIn(0, 59)

        return if (startTotal < endTotal) {
            nowTotal in startTotal until endTotal
        } else {
            // Crosses midnight (e.g., 18:00 -> 04:00 or 08:00 -> 02:00)
            nowTotal >= startTotal || nowTotal < endTotal
        }
    }

    /**
     * When [candidate] is outside the configured active window, jumps straight to the
     * exact next start time of the active window instead of waking the device repeatedly
     * during sleep hours.
     */
    fun advanceToNextActiveWindow(
        candidate: ZonedDateTime,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        is24Hours: Boolean = false
    ): ZonedDateTime {
        if (isWithinActiveWindow(
                currentHour = candidate.hour,
                currentMinute = candidate.minute,
                startHour = startHour,
                startMinute = startMinute,
                endHour = endHour,
                endMinute = endMinute,
                is24Hours = is24Hours
            )
        ) {
            return candidate
        }
        val safeStartH = startHour.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        var nextStart = candidate.toLocalDate()
            .atTime(safeStartH, safeStartM)
            .atZone(candidate.zone)
        if (!nextStart.isAfter(candidate)) {
            nextStart = nextStart.plusDays(1)
        }
        return nextStart
    }

    fun formatTimeArabic12h(hour: Int, minute: Int): String {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val period = if (h < 12) "ص" else "م"
        val displayH = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "%d:%02d %s".format(displayH, m, period)
    }

    fun selectNextDhikr(
        pool: List<DhikrEntity>,
        lastShownId: String,
        randomMode: Boolean,
        random: Random = Random.Default
    ): DhikrEntity? {
        if (pool.isEmpty()) return null
        if (pool.size == 1) return pool.first()

        return if (randomMode) {
            val candidates = pool.filterNot { it.id == lastShownId }
            val activePool = if (candidates.isNotEmpty()) candidates else pool
            activePool[random.nextInt(activePool.size)]
        } else {
            val lastIdx = pool.indexOfFirst { it.id == lastShownId }
            val nextIdx = if (lastIdx == -1 || lastIdx + 1 >= pool.size) 0 else lastIdx + 1
            pool[nextIdx]
        }
    }
}
