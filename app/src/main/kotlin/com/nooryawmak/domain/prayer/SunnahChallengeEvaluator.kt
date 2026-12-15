package com.nooryawmak.domain.prayer

import com.nooryawmak.data.model.PrayerDaySchedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class SunnahChallengePhase {
    PREP_EVE,
    ACTIVE_DAY,
    UPCOMING_PREVIEW
}

data class SunnahChallengeWindow(
    val isVisibleOnHome: Boolean,
    val phase: SunnahChallengePhase,
    val targetDateIso: String,
    val targetDayNameAr: String,
    val prepNightNameAr: String,
    val fajrMinutes: Int,
    val maghribMinutes: Int,
    val fastingTotalMinutes: Int,
    val fastingDurationAr: String,
    val fastingProgressPct: Int,
    val remainingToIftarMinutes: Int?
)

object SunnahChallengeEvaluator {
    const val REWARD_POINTS = 50

    fun formatDurationAr(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when {
            mins == 0 -> "$hours ساعة"
            hours == 0 -> "$mins دقيقة"
            else -> "$hours ساعة و $mins دقيقة"
        }
    }

    fun evaluate(
        today: LocalDate,
        nowTime: LocalTime,
        todaySchedule: PrayerDaySchedule,
        resolveScheduleForDate: (LocalDate) -> PrayerDaySchedule
    ): SunnahChallengeWindow {
        val dow = today.dayOfWeek
        val nowMinutes = nowTime.hour * 60 + nowTime.minute
        val oneHourAfterIsha = todaySchedule.ishaMinutes + 60

        val phase: SunnahChallengePhase
        val isVisibleOnHome: Boolean
        val daysUntilTarget: Long

        when {
            dow == DayOfWeek.MONDAY || dow == DayOfWeek.THURSDAY -> {
                phase = SunnahChallengePhase.ACTIVE_DAY
                isVisibleOnHome = true
                daysUntilTarget = 0L
            }
            (dow == DayOfWeek.SUNDAY || dow == DayOfWeek.WEDNESDAY) && nowMinutes >= oneHourAfterIsha -> {
                phase = SunnahChallengePhase.PREP_EVE
                isVisibleOnHome = true
                daysUntilTarget = 1L
            }
            else -> {
                val dowValue = dow.value // Mon=1 .. Sun=7
                val daysToMon = ((1 - dowValue + 7) % 7).let { if (it == 0) 7 else it }
                val daysToThu = ((4 - dowValue + 7) % 7).let { if (it == 0) 7 else it }
                daysUntilTarget = minOf(daysToMon, daysToThu).toLong()
                phase = SunnahChallengePhase.UPCOMING_PREVIEW
                isVisibleOnHome = false
            }
        }

        val targetDate = today.plusDays(daysUntilTarget)
        val targetDayNameAr = if (targetDate.dayOfWeek == DayOfWeek.THURSDAY) "الخميس" else "الإثنين"
        val prepNightNameAr = if (targetDate.dayOfWeek == DayOfWeek.THURSDAY) "الأربعاء" else "الأحد"

        val targetSchedule = if (daysUntilTarget == 0L) todaySchedule else resolveScheduleForDate(targetDate)
        val fajrMinutes = targetSchedule.fajrMinutes
        val maghribMinutes = targetSchedule.maghribMinutes
        val fastingTotalMinutes = (maghribMinutes - fajrMinutes).coerceAtLeast(60)

        var fastingProgressPct = 0
        var remainingToIftarMinutes: Int? = null
        if (phase == SunnahChallengePhase.ACTIVE_DAY) {
            if (nowMinutes >= maghribMinutes) {
                fastingProgressPct = 100
                remainingToIftarMinutes = 0
            } else if (nowMinutes > fajrMinutes) {
                fastingProgressPct = (((nowMinutes - fajrMinutes).toFloat() / fastingTotalMinutes) * 100f)
                    .toInt()
                    .coerceIn(0, 100)
                remainingToIftarMinutes = maghribMinutes - nowMinutes
            }
        }

        return SunnahChallengeWindow(
            isVisibleOnHome = isVisibleOnHome,
            phase = phase,
            targetDateIso = targetDate.toString(),
            targetDayNameAr = targetDayNameAr,
            prepNightNameAr = prepNightNameAr,
            fajrMinutes = fajrMinutes,
            maghribMinutes = maghribMinutes,
            fastingTotalMinutes = fastingTotalMinutes,
            fastingDurationAr = formatDurationAr(fastingTotalMinutes),
            fastingProgressPct = fastingProgressPct,
            remainingToIftarMinutes = remainingToIftarMinutes
        )
    }
}
