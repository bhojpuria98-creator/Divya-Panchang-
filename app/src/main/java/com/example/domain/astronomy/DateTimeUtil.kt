package com.example.domain.astronomy

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Compatibility-safe Proleptic Gregorian date/time utilities supporting
 * 1 January 1000 AD to 31 December 3000 AD on Android minSdk 24+.
 */
object DateTimeUtil {

    const val MIN_YEAR = 1000
    const val MAX_YEAR = 3000
    const val TOTAL_CALENDAR_YEARS = MAX_YEAR - MIN_YEAR + 1 // 2,001 years

    const val VERIFIED_CORE_START_YEAR = 1900
    const val VERIFIED_CORE_END_YEAR = 2100

    private val PROLEPTIC_CHANGE = Date(Long.MIN_VALUE)

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun isWithinSupportedRange(year: Int): Boolean = year in MIN_YEAR..MAX_YEAR

    fun clampYear(year: Int): Int = year.coerceIn(MIN_YEAR, MAX_YEAR)

    fun clampDate(year: Int, month1To12: Int, day: Int): Triple<Int, Int, Int> {
        if (year < MIN_YEAR) return Triple(MIN_YEAR, 1, 1)
        if (year > MAX_YEAR) return Triple(MAX_YEAR, 12, 31)
        val cm = month1To12.coerceIn(1, 12)
        val maxDay = daysInMonth(year, cm)
        val cd = day.coerceIn(1, maxDay)
        return Triple(year, cm, cd)
    }

    fun createCalendar(
        year: Int,
        month1To12: Int,
        day: Int,
        hour24: Int = 0,
        minute: Int = 0,
        timeZoneId: String
    ): GregorianCalendar {
        val (cy, cm, cd) = clampDate(year, month1To12, day)
        return createCalendarUnclamped(cy, cm, cd, hour24, minute, timeZoneId)
    }

    internal fun createCalendarUnclamped(
        year: Int,
        month1To12: Int,
        day: Int,
        hour24: Int = 0,
        minute: Int = 0,
        timeZoneId: String
    ): GregorianCalendar {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cm = month1To12.coerceIn(1, 12)
        val cd = day.coerceIn(1, daysInMonth(year, cm))
        return GregorianCalendar(tz).apply {
            gregorianChange = PROLEPTIC_CHANGE
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, cm - 1)
            set(Calendar.DAY_OF_MONTH, cd)
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun createProlepticCalendarFromMillis(epochMillis: Long, timeZoneId: String): GregorianCalendar {
        val tz = TimeZone.getTimeZone(timeZoneId)
        return GregorianCalendar(tz).apply {
            gregorianChange = PROLEPTIC_CHANGE
            timeInMillis = epochMillis
        }
    }

    fun todayParts(timeZoneId: String): Triple<Int, Int, Int> {
        val cal = GregorianCalendar(TimeZone.getTimeZone(timeZoneId)).apply {
            gregorianChange = PROLEPTIC_CHANGE
        }
        return clampDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toIsoDate(year: Int, month1To12: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month1To12, day)

    fun parseIsoDate(isoDate: String): Triple<Int, Int, Int> {
        val parts = isoDate.split("-")
        return Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    fun addDays(isoDate: String, days: Int, timeZoneId: String = "Asia/Kolkata"): String {
        val (y, m, d) = parseIsoDate(isoDate)
        val cal = createCalendar(y, m, d, 12, 0, timeZoneId)
        cal.add(Calendar.DAY_OF_MONTH, days)
        val ny = cal.get(Calendar.YEAR)
        val nm = cal.get(Calendar.MONTH) + 1
        val nd = cal.get(Calendar.DAY_OF_MONTH)
        return when {
            ny < MIN_YEAR -> toIsoDate(MIN_YEAR, 1, 1)
            ny > MAX_YEAR -> toIsoDate(MAX_YEAR, 12, 31)
            else -> toIsoDate(ny, nm, nd)
        }
    }

    fun daysInMonth(year: Int, month1To12: Int): Int = when (month1To12) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    fun daysInYear(year: Int): Int = if (isLeapYear(year)) 366 else 365

    fun totalDaysInYearRange(startYear: Int, endYear: Int): Int {
        var sum = 0
        for (y in startYear..endYear) {
            sum += daysInYear(y)
        }
        return sum
    }

    fun firstWeekdayOfMonthSundayZero(year: Int, month1To12: Int): Int {
        val cal = createCalendar(year, month1To12, 1, 12, 0, "UTC")
        return cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
    }

    fun dayOfWeekSundayZero(year: Int, month1To12: Int, day: Int, timeZoneId: String): Int {
        val cal = createCalendar(year, month1To12, day, 12, 0, timeZoneId)
        return cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    fun timeZoneOffsetMinutes(epochMillis: Long, timeZoneId: String): Int {
        val tz = TimeZone.getTimeZone(timeZoneId)
        return tz.getOffset(epochMillis) / 60_000
    }

    fun formatTime(
        epochMillis: Long,
        timeZoneId: String,
        includeNextDayBadge: Boolean = false,
        referenceDayIso: String? = null
    ): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val fmt = SimpleDateFormat("hh:mm a", Locale.US).apply {
            timeZone = tz
            calendar = GregorianCalendar(tz).apply { gregorianChange = PROLEPTIC_CHANGE }
        }
        val timeStr = fmt.format(epochMillis)
        if (!includeNextDayBadge || referenceDayIso == null) return timeStr

        val cal = createProlepticCalendarFromMillis(epochMillis, timeZoneId)
        val actualIso = toIsoDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return when {
            actualIso > referenceDayIso -> "$timeStr (+1d)"
            actualIso < referenceDayIso -> "$timeStr (-1d)"
            else -> timeStr
        }
    }

    fun formatGregorianHi(year: Int, month1To12: Int, day: Int, varaHi: String): String {
        val monthName = PanchangNames.monthNamesHi[month1To12 - 1]
        return "$varaHi, $day $monthName $year"
    }

    fun formatGregorianEn(year: Int, month1To12: Int, day: Int, varaEn: String): String {
        val monthName = PanchangNames.monthNamesEn[month1To12 - 1]
        return "$varaEn, $day $monthName $year"
    }
}
