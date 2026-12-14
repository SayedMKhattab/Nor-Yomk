package com.nooryawmak.domain.prayer

import com.nooryawmak.data.model.PrayerDaySchedule

data class QiyamValidationResult(
    val isValid: Boolean,
    val reasonAr: String? = null
)

object QiyamTimeValidator {

    /**
     * Strict Qiyam Al-Layl time window check:
     * Selected time MUST be strictly AFTER Isha and strictly BEFORE Fajr.
     * Example: Isha = 19:30 (1170), Fajr = 04:45 (285).
     * Valid minutes are (1171..1439) and (0..284).
     */
    fun isTimeWithinNightWindow(
        hour: Int,
        minute: Int,
        ishaMinutes: Int,
        fajrMinutes: Int
    ): QiyamValidationResult {
        if (hour !in 0..23 || minute !in 0..59) {
            return QiyamValidationResult(false, "الوقت المحدد غير صالح.")
        }
        val selected = hour * 60 + minute
        val valid = if (ishaMinutes > fajrMinutes) {
            // Normal case: Isha is in evening, Fajr is next morning (crosses midnight)
            selected > ishaMinutes || selected < fajrMinutes
        } else {
            // High-latitude edge case where Isha wraps past midnight
            selected > ishaMinutes && selected < fajrMinutes
        }
        return if (valid) {
            QiyamValidationResult(true, null)
        } else {
            val ishaFormatted = PrayerTimeCalculator.formatMinutesArabic(ishaMinutes)
            val fajrFormatted = PrayerTimeCalculator.formatMinutesArabic(fajrMinutes)
            QiyamValidationResult(
                false,
                "وقت قيام الليل يجب أن يكون بعد صلاة العشاء ($ishaFormatted) وقبل صلاة الفجر ($fajrFormatted)."
            )
        }
    }

    fun validateAgainstSchedule(hour: Int, minute: Int, schedule: PrayerDaySchedule): QiyamValidationResult {
        return isTimeWithinNightWindow(hour, minute, schedule.ishaMinutes, schedule.fajrMinutes)
    }
}
