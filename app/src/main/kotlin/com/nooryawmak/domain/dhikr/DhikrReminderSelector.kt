package com.nooryawmak.domain.dhikr

import com.nooryawmak.data.local.db.DhikrEntity
import kotlin.random.Random

object DhikrReminderSelector {

    const val MIN_INTERVAL_MINUTES = 1
    const val MAX_INTERVAL_MINUTES = 60

    fun clampInterval(minutes: Int): Int {
        return minutes.coerceIn(MIN_INTERVAL_MINUTES, MAX_INTERVAL_MINUTES)
    }

    fun isWithinActiveHours(currentHour: Int, startHour: Int, endHour: Int): Boolean {
        if (startHour == endHour) return true // 24-hour active mode
        return if (startHour < endHour) {
            currentHour in startHour until endHour
        } else {
            // Wraps across midnight
            currentHour >= startHour || currentHour < endHour
        }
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
