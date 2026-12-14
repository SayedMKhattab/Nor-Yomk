package com.nooryawmak.domain.prayer

import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.PrayerDaySchedule
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val D2R = PI / 180.0
    private const val R2D = 180.0 / PI

    fun calculateDay(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        cityName: String
    ): PrayerDaySchedule {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneId.systemDefault())
        val offsetHours = zone.rules.getOffset(date.atStartOfDay(zone).toInstant()).totalSeconds / 3600.0

        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (declination, equationOfTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + offsetHours - longitude / 15.0 - equationOfTime)
        val sunriseHours = dhuhrHours - hourAngle(latitude, declination, 0.833) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(latitude, declination, 0.833) / 15.0

        val fajrHours = dhuhrHours - hourAngle(latitude, declination, method.fajrAngle) / 15.0

        // Shafi'i / Egyptian / Majority standard Asr shadow factor = 1
        val asrAngle = -R2D * atan(1.0 / (1.0 + tan(D2R * kotlin.math.abs(latitude - declination))))
        val asrHours = dhuhrHours + hourAngle(latitude, declination, -asrAngle) / 15.0

        val maghribHours = sunsetHours
        val ishaHours = if (method.ishaIntervalMinutes != null) {
            maghribHours + (method.ishaIntervalMinutes / 60.0)
        } else {
            dhuhrHours + hourAngle(latitude, declination, method.ishaAngle) / 15.0
        }

        return PrayerDaySchedule(
            dateIso = date.toString(),
            fajrMinutes = toMinutes(fajrHours),
            sunriseMinutes = toMinutes(sunriseHours),
            dhuhrMinutes = toMinutes(dhuhrHours),
            asrMinutes = toMinutes(asrHours),
            maghribMinutes = toMinutes(maghribHours),
            ishaMinutes = toMinutes(ishaHours),
            calculationMethodId = method.id,
            cityName = cityName
        )
    }

    fun formatMinutesArabic(totalMinutes: Int): String {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        val hour24 = normalized / 60
        val min = normalized % 60
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale("ar"), "%02d:%02d %s", hour12, min, period)
    }

    fun hijriDateArabic(date: LocalDate): String {
        return runCatching {
            val hijri = HijrahDate.from(date)
            val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy هـ", Locale("ar"))
            formatter.format(hijri)
        }.getOrElse { "" }
    }

    fun gregorianDateArabic(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy م", Locale("ar"))
        return formatter.format(date)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(D2R * g) + 0.020 * sin(D2R * 2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = R2D * atan2(cos(D2R * e) * sin(D2R * l), cos(D2R * l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = R2D * asin(sin(D2R * e) * sin(D2R * l))
        return decl to eqt
    }

    private fun hourAngle(lat: Double, decl: Double, angleBelowHorizon: Double): Double {
        val term = (-sin(D2R * angleBelowHorizon) - sin(D2R * lat) * sin(D2R * decl)) /
            (cos(D2R * lat) * cos(D2R * decl))
        val clamped = term.coerceIn(-1.0, 1.0)
        return R2D * acos(clamped)
    }

    private fun toMinutes(hours: Double): Int {
        val total = kotlin.math.round(fixHour(hours) * 60.0).toInt()
        return ((total % 1440) + 1440) % 1440
    }

    private fun fixAngle(a: Double): Double {
        var v = a - 360.0 * floor(a / 360.0)
        if (v < 0) v += 360.0
        return v
    }

    private fun fixHour(a: Double): Double {
        var v = a - 24.0 * floor(a / 24.0)
        if (v < 0) v += 24.0
        return v
    }
}
