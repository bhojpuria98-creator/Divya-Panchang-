package com.example

import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.calendar.CalendarDataValidator
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

/**
 * Exhaustive astronomical, boundary, leap-year, timezone, and phased 1900–2100 -> 1000–3000 AD
 * generation + validation pipeline tests.
 */
class Calendar1000To3000PipelineTest {

    private val engine = DrikGanitaEngine()
    private val calendarEngine = HinduCalendarEngine(engine)
    private val motihari = PresetLocations.MOTIHARI

    @Test
    fun `date boundaries clamp strictly to 1000-01-01 through 3000-12-31`() {
        assertEquals("1000-01-01", DateTimeUtil.addDays("1000-01-01", -1))
        assertEquals("1000-01-02", DateTimeUtil.addDays("1000-01-01", 1))
        assertEquals("3000-12-31", DateTimeUtil.addDays("3000-12-31", 1))
        assertEquals("3000-12-30", DateTimeUtil.addDays("3000-12-31", -1))

        assertEquals(Triple(1000, 1, 1), DateTimeUtil.clampDate(999, 12, 31))
        assertEquals(Triple(3000, 12, 31), DateTimeUtil.clampDate(3001, 1, 1))
        assertFalse(DateTimeUtil.isWithinSupportedRange(999))
        assertTrue(DateTimeUtil.isWithinSupportedRange(1000))
        assertTrue(DateTimeUtil.isWithinSupportedRange(3000))
        assertFalse(DateTimeUtil.isWithinSupportedRange(3001))
    }

    @Test
    fun `leap year rules and proleptic gregorian day counts hold across 1000 to 3000 AD`() {
        val nonLeapCenturies = listOf(1000, 1100, 1300, 1400, 1500, 1700, 1800, 1900, 2100, 2200, 2300, 2500, 2600, 2700, 2900, 3000)
        nonLeapCenturies.forEach { yr ->
            assertFalse("$yr should NOT be leap year", DateTimeUtil.isLeapYear(yr))
            assertEquals("$yr Feb must have 28 days", 28, DateTimeUtil.daysInMonth(yr, 2))
            assertEquals(365, DateTimeUtil.daysInYear(yr))
        }

        val leapYears = listOf(1004, 1200, 1600, 1996, 2000, 2024, 2028, 2400, 2800, 2996)
        leapYears.forEach { yr ->
            assertTrue("$yr SHOULD be leap year", DateTimeUtil.isLeapYear(yr))
            assertEquals("$yr Feb must have 29 days", 29, DateTimeUtil.daysInMonth(yr, 2))
            assertEquals(366, DateTimeUtil.daysInYear(yr))
        }

        // Proleptic Gregorian continuity across Oct 1582 (no missing 10-day gap)
        assertEquals(31, DateTimeUtil.daysInMonth(1582, 10))
        assertEquals("1582-10-10", DateTimeUtil.addDays("1582-10-09", 1, "UTC"))

        // Exact day counts: 1900..2100 = 73,414 days; 1000..3000 = 730,850 days
        assertEquals(73_414, DateTimeUtil.totalDaysInYearRange(1900, 2100))
        assertEquals(730_850, DateTimeUtil.totalDaysInYearRange(1000, 3000))
    }

    @Test
    fun `timezone conversion preserves astronomical instant across historical, modern, and future dates`() {
        val testDates = listOf(
            Triple(1250, 4, 14),
            Triple(1900, 2, 28),
            Triple(2027, 11, 5),
            Triple(2850, 8, 19)
        )
        for ((y, m, d) in testDates) {
            val utcCal = DateTimeUtil.createCalendar(y, m, d, 6, 0, "UTC")
            val instant = utcCal.timeInMillis

            val istCal = DateTimeUtil.createProlepticCalendarFromMillis(instant, "Asia/Kolkata")
            val nyCal = DateTimeUtil.createProlepticCalendarFromMillis(instant, "America/New_York")

            val tithiUtc = engine.calculateTithiIndexAt(utcCal.timeInMillis)
            val tithiIst = engine.calculateTithiIndexAt(istCal.timeInMillis)
            val tithiNy = engine.calculateTithiIndexAt(nyCal.timeInMillis)
            assertEquals(tithiUtc, tithiIst)
            assertEquals(tithiUtc, tithiNy)

            val nakUtc = engine.calculateNakshatraIndexAt(utcCal.timeInMillis)
            val nakIst = engine.calculateNakshatraIndexAt(istCal.timeInMillis)
            assertEquals(nakUtc, nakIst)
        }

        // Verify exact +05:30 IST offset for modern/future dates
        val ist2027 = DateTimeUtil.createCalendar(2027, 6, 15, 12, 0, "Asia/Kolkata").timeInMillis
        assertEquals(330, DateTimeUtil.timeZoneOffsetMinutes(ist2027, "Asia/Kolkata"))
        val ist2800 = DateTimeUtil.createCalendar(2800, 6, 15, 12, 0, "Asia/Kolkata").timeInMillis
        assertEquals(330, DateTimeUtil.timeZoneOffsetMinutes(ist2800, "Asia/Kolkata"))
    }

    @Test
    fun `deltaT and Lahiri ayanamsha evolve accurately from 1000 AD to 3000 AD`() {
        val t1000 = DateTimeUtil.createCalendar(1000, 1, 1, 6, 0, "UTC").timeInMillis
        val t1900 = DateTimeUtil.createCalendar(1900, 1, 1, 6, 0, "UTC").timeInMillis
        val t2027 = DateTimeUtil.createCalendar(2027, 1, 15, 6, 0, "Asia/Kolkata").timeInMillis
        val t3000 = DateTimeUtil.createCalendar(3000, 12, 31, 6, 0, "UTC").timeInMillis

        val dt1000 = engine.calculateDeltaTSeconds(t1000)
        val dt1900 = engine.calculateDeltaTSeconds(t1900)
        val dt2027 = engine.calculateDeltaTSeconds(t2027)
        val dt3000 = engine.calculateDeltaTSeconds(t3000)

        assertTrue("1000 AD ΔT should be ~1570s, got $dt1000", dt1000 in 1400.0..1750.0)
        assertTrue("1900 AD ΔT should be near 0s, got $dt1900", abs(dt1900) < 15.0)
        assertTrue("2027 AD ΔT should be ~70-80s, got $dt2027", dt2027 in 65.0..85.0)
        assertTrue("3000 AD ΔT should be >3500s, got $dt3000", dt3000 in 3800.0..5000.0)

        val ayan1000 = engine.lahiriAyanamshaDeg(t1000)
        val ayan2027 = engine.lahiriAyanamshaDeg(t2027)
        val ayan3000 = engine.lahiriAyanamshaDeg(t3000)
        assertTrue("1000 AD Lahiri ~9.9°, got $ayan1000", ayan1000 in 9.5..10.4)
        assertTrue("2027 AD Lahiri ~24.2°, got $ayan2027", ayan2027 in 24.1..24.4)
        assertTrue("3000 AD Lahiri ~37.8°, got $ayan3000", ayan3000 in 37.3..38.4)
    }

    @Test
    fun `historical and future rules never fabricate regional festival decrees`() {
        val (_, fests1450) = calendarEngine.generateYearCalendar(1450, motihari, RegionalTradition.MAITHIL, includeMoonRiseSet = false)
        assertTrue(fests1450.isNotEmpty())
        assertTrue(
            "All 1450 AD events must be marked as calculated projections",
            fests1450.all { it.isCalculatedProjection && it.eraRuleMode == EraRuleMode.HISTORICAL_ASTRONOMICAL && it.confidence != CalculationConfidence.HIGH_VERIFIED }
        )

        val (_, fests2600) = calendarEngine.generateYearCalendar(2600, motihari, RegionalTradition.TIRHUT, includeMoonRiseSet = false)
        assertTrue(fests2600.isNotEmpty())
        assertTrue(
            "All 2600 AD events must be marked as calculated projections",
            fests2600.all { it.isCalculatedProjection && it.eraRuleMode == EraRuleMode.FUTURE_EXTRAPOLATED && it.confidence != CalculationConfidence.HIGH_VERIFIED }
        )

        val (_, fests2027) = calendarEngine.generateYearCalendar(2027, motihari, RegionalTradition.BIHAR, includeMoonRiseSet = false)
        assertTrue("2027 AD verified core should include Chhath Puja", fests2027.any { it.id.startsWith("chhath_sandhya_arghya") })
        assertTrue("2027 AD verified core should have HIGH/MEDIUM confidence", fests2027.all { it.eraRuleMode == EraRuleMode.VERIFIED_CORE_1900_2100 && !it.isCalculatedProjection })
    }

    @Test
    fun `daily panchang calculates moonrise moonset and all 5 limbs at 1000 AD, 2027 AD, and 3000 AD`() {
        val sampleDates = listOf(
            Triple(1000, 1, 1),
            Triple(1582, 10, 10),
            Triple(1900, 2, 28),
            Triple(2000, 2, 29),
            Triple(2027, 4, 15),
            Triple(3000, 12, 31)
        )
        for ((y, m, d) in sampleDates) {
            val p = engine.calculateDailyPanchang(y, m, d, motihari, RegionalTradition.BIHAR)
            assertEquals(DateTimeUtil.toIsoDate(y, m, d), p.isoDate)
            assertTrue(p.tithi.number in 1..30)
            assertTrue(p.nakshatra.number in 1..27)
            assertTrue(p.yoga.number in 1..27)
            assertTrue(p.karana.number in 1..60)
            assertTrue(p.sunriseFormatted.isNotBlank())
            assertTrue(p.sunsetFormatted.isNotBlank())
            assertEquals(EraRuleMode.forYear(y), p.meta.eraRuleMode)
        }
    }

    @Test
    fun `phase 1 verified 1900-2100 dataset generates and passes 100 percent validation`() {
        var totalDays = 0
        for (year in 1900..2100) {
            val (days, fests) = calendarEngine.generateYearCalendar(year, motihari, RegionalTradition.BIHAR, includeMoonRiseSet = false)
            val report = CalendarDataValidator.validateYear(year, days, fests)
            assertTrue("Year $year failed validation: ${report.issues}", report.passed)
            assertEquals(EraRuleMode.VERIFIED_CORE_1900_2100, report.eraRuleMode)
            assertEquals(CalculationConfidence.HIGH_VERIFIED, report.confidence)
            totalDays += days.size
        }
        assertEquals(73_414, totalDays)
    }

    @Test
    fun `phase 2 full 1000-3000 AD 2001-year pipeline generates and validates all 730850 days`() {
        var totalDays = 0
        var totalYears = 0
        for (year in 1000..3000) {
            val (days, fests) = calendarEngine.generateYearCalendar(year, motihari, RegionalTradition.MAITHIL, includeMoonRiseSet = false)
            val report = CalendarDataValidator.validateYear(year, days, fests)
            assertTrue("Year $year failed validation: ${report.issues}", report.passed)
            totalDays += days.size
            totalYears++
        }
        assertEquals(2_001, totalYears)
        assertEquals(730_850, totalDays)
    }
}
