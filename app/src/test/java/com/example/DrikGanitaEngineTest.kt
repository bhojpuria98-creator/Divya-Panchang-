package com.example

import com.example.data.remote.*
import com.example.data.repository.BbhagtiRepository
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.kundli.KundliEngine
import com.example.domain.model.*
import com.example.domain.muhurat.MuhuratEngine
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class DrikGanitaEngineTest {

    private val engine = DrikGanitaEngine()
    private val motihari = PresetLocations.MOTIHARI

    @Test
    fun `lahiri ayanamsha in 2027 is around 24_23 degrees`() {
        val cal = DateTimeUtil.createCalendar(2027, 1, 15, 6, 0, "Asia/Kolkata")
        val ayan = engine.lahiriAyanamshaDeg(cal.timeInMillis)
        assertTrue("Expected ~24.23 deg, got $ayan", ayan in 24.15..24.35)
    }

    @Test
    fun `motihari sunrise and sunset are chronologically ordered and realistic`() {
        // Winter (Jan 15) vs Summer (Jun 21) in Motihari
        val (janRise, janSet) = engine.calculateSunriseSunsetMillis(
            2027, 1, 15, motihari.latitude, motihari.longitude, motihari.timeZoneId
        )
        assertTrue(janSet > janRise)
        val janDayHours = (janSet - janRise) / 3_600_000.0
        assertTrue("Jan day length at 26.6N should be ~10.5h, got $janDayHours", janDayHours in 10.0..11.2)

        val (junRise, junSet) = engine.calculateSunriseSunsetMillis(
            2027, 6, 21, motihari.latitude, motihari.longitude, motihari.timeZoneId
        )
        assertTrue(junSet > junRise)
        val junDayHours = (junSet - junRise) / 3_600_000.0
        assertTrue("Jun day length at 26.6N should be ~13.8h, got $junDayHours", junDayHours in 13.3..14.3)
        assertTrue("Summer sunrise should be earlier than winter sunrise", junRise - DateTimeUtil.createCalendar(2027, 6, 21, 0, 0, "Asia/Kolkata").timeInMillis < janRise - DateTimeUtil.createCalendar(2027, 1, 15, 0, 0, "Asia/Kolkata").timeInMillis)
    }

    @Test
    fun `tithi and nakshatra boundaries bracket sunrise timestamp`() {
        val p = engine.calculateDailyPanchang(2027, 4, 15, motihari, RegionalTradition.MAITHIL)
        val (sunrise, _) = engine.calculateSunriseSunsetMillis(
            2027, 4, 15, motihari.latitude, motihari.longitude, motihari.timeZoneId
        )
        assertTrue(p.tithi.number in 1..30)
        assertTrue("Tithi start must be <= sunrise", p.tithi.startEpochMillis <= sunrise + 60_000L)
        assertTrue("Tithi end must be > sunrise", p.tithi.endEpochMillis > sunrise - 60_000L)

        assertTrue(p.nakshatra.number in 1..27)
        assertTrue(p.nakshatra.pada in 1..4)
        assertTrue("Nakshatra start must be <= sunrise", p.nakshatra.startEpochMillis <= sunrise + 60_000L)
        assertTrue("Nakshatra end must be > sunrise", p.nakshatra.endEpochMillis > sunrise - 60_000L)
    }

    @Test
    fun `timezone conversion preserves universal tithi at same instant`() {
        // 2027-03-08 06:00 IST == 2027-03-08 00:30 UTC
        val istMillis = DateTimeUtil.createCalendar(2027, 3, 8, 6, 0, "Asia/Kolkata").timeInMillis
        val utcMillis = DateTimeUtil.createCalendar(2027, 3, 8, 0, 30, "UTC").timeInMillis
        assertEquals(istMillis, utcMillis)
        assertEquals(engine.calculateTithiIndexAt(istMillis), engine.calculateTithiIndexAt(utcMillis))
        assertEquals(engine.calculateNakshatraIndexAt(istMillis), engine.calculateNakshatraIndexAt(utcMillis))
    }

    @Test
    fun `2027 calendar generates all 12 months with Ekadashi and Bihar festivals`() {
        val calEngine = HinduCalendarEngine(engine)
        val all2027 = calEngine.generateYearFestivals(2027, motihari, RegionalTradition.BIHAR)
        val ekadashis = all2027.filter { it.category == FestivalCategory.EKADASHI }
        val pradosh = all2027.filter { it.category == FestivalCategory.PRADOSH }
        assertTrue("2027 should have 24-26 Ekadashis, got ${ekadashis.size}", ekadashis.size in 23..27)
        assertTrue("2027 should have 23-26 Pradosh Vrats, got ${pradosh.size}", pradosh.size in 22..27)
        assertTrue("Should detect Chhath Sandhya Arghya", all2027.any { it.id.startsWith("chhath_sandhya_arghya") })
    }

    @Test
    fun `kundli dasha sums to 120 years and guna milan is within 0 to 36`() {
        val kundliEngine = KundliEngine(engine)
        val groomBirth = BirthDetails("Var", 1996, 5, 14, 7, 45, "Motihari", motihari.latitude, motihari.longitude)
        val brideBirth = BirthDetails("Vadhu", 1999, 11, 2, 16, 20, "Darbhanga", 26.1542, 85.8918)

        val gChart = kundliEngine.generateKundli(groomBirth)
        val bChart = kundliEngine.generateKundli(brideBirth)

        assertEquals(12, gChart.houses.size)
        assertEquals(9, gChart.grahas.size)
        val sumYears = gChart.mahadashas.sumOf { it.durationYears }
        assertTrue("9 Mahadasha cycle <= 120y, got $sumYears", sumYears in 100.0..120.01)

        val match = kundliEngine.calculateGunaMilan(gChart, bChart)
        assertTrue("Guna score must be in 0..36, got ${match.totalScore}", match.totalScore in 0.0..36.0)
        assertEquals(8, match.kootas.size)
        assertTrue(abs(match.kootas.sumOf { it.obtainedScore } - match.totalScore) < 0.01)
    }

    @Test
    fun `muhurat engine finds valid windows without inventing rikta tithis`() {
        val muhuratEngine = MuhuratEngine(engine)
        val windows = muhuratEngine.findAuspiciousMuhurats(
            MuhuratType.NAMKARAN, 2027, 2, motihari, RegionalTradition.TIRHUT
        )
        assertTrue(windows.isNotEmpty())
        windows.forEach { w ->
            assertFalse(w.tithiName.en.contains("Chaturthi"))
            assertFalse(w.tithiName.en.contains("Navami"))
            assertFalse(w.tithiName.en.contains("Chaturdashi"))
            assertFalse(w.tithiName.en.contains("Amavasya"))
        }
    }
}
