package com.example.domain.astronomy

import com.example.domain.model.*
import java.util.Calendar
import java.util.Locale
import kotlin.math.*

/**
 * Pure-Kotlin Drik Ganita astronomical engine covering 1000 AD – 3000 AD:
 * - Jean Meeus Solar & Lunar Ephemeris with Espenak/Meeus ΔT (TT - UT) correction
 * - Keplerian Planetary Elements (J2000.0)
 * - Lahiri Chitrapaksha Ayanamsha with secular precession
 * - NOAA/USNO atmospheric-refraction Sunrise/Sunset & Meeus Moonrise/Moonset solver
 * - Purnimanta Lunar Month + Adhika Masa detection + Era Confidence metadata
 *
 * Licensing: Self-contained open mathematical implementation with zero GPL/AGPL dependencies.
 */
class DrikGanitaEngine : AstronomicalEngine {

    override val engineName: String = "Divya Drik Ganita 2001Y (Meeus Solar-Lunar + ΔT + Lahiri)"

    companion object {
        private const val MS_PER_DAY = 86_400_000.0
        private const val J2000_JD = 2451545.0
        private const val UNIX_EPOCH_JD = 2440587.5
        private const val DEG_TO_RAD = PI / 180.0
        private const val RAD_TO_DEG = 180.0 / PI

        fun norm360(deg: Double): Double {
            val r = deg % 360.0
            return if (r < 0.0) r + 360.0 else r
        }

        fun julianDayFromEpochMillis(epochMillis: Long): Double =
            (epochMillis / MS_PER_DAY) + UNIX_EPOCH_JD

        fun epochMillisFromJulianDay(jd: Double): Long =
            ((jd - UNIX_EPOCH_JD) * MS_PER_DAY).roundToLong()

        /**
         * NASA Five Millennium Canon (Espenak & Meeus) polynomial approximations for ΔT = TT - UT (seconds)
         * across 1000 AD – 3000 AD.
         */
        fun deltaTSecondsForDecimalYear(y: Double): Double {
            return when {
                y < 1600.0 -> {
                    val u = (y - 1000.0) / 100.0
                    1574.2 - 556.01 * u + 71.23472 * u * u + 0.319781 * u.pow(3) -
                        0.8503463 * u.pow(4) - 0.005050998 * u.pow(5) + 0.0083572073 * u.pow(6)
                }
                y < 1700.0 -> {
                    val t = y - 1600.0
                    120.0 - 0.9808 * t - 0.01532 * t * t + t.pow(3) / 7129.0
                }
                y < 1800.0 -> {
                    val t = y - 1700.0
                    8.83 + 0.1603 * t - 0.0059285 * t * t + 0.00013336 * t.pow(3) - t.pow(4) / 1174000.0
                }
                y < 1860.0 -> {
                    val t = y - 1800.0
                    13.72 - 0.332447 * t + 0.0068612 * t * t + 0.0041116 * t.pow(3) -
                        0.00037436 * t.pow(4) + 0.0000121272 * t.pow(5) - 0.0000001699 * t.pow(6) +
                        0.000000000875 * t.pow(7)
                }
                y < 1900.0 -> {
                    val t = y - 1860.0
                    7.62 + 0.5737 * t - 0.251754 * t * t + 0.01680668 * t.pow(3) -
                        0.0004473624 * t.pow(4) + t.pow(5) / 233174.0
                }
                y < 1920.0 -> {
                    val t = y - 1900.0
                    -2.79 + 1.494119 * t - 0.0598939 * t * t + 0.0061966 * t.pow(3) - 0.000197 * t.pow(4)
                }
                y < 1941.0 -> {
                    val t = y - 1920.0
                    21.20 + 0.84493 * t - 0.076100 * t * t + 0.0020936 * t.pow(3)
                }
                y < 1961.0 -> {
                    val t = y - 1950.0
                    29.07 + 0.407 * t - t * t / 233.0 + t.pow(3) / 2547.0
                }
                y < 1986.0 -> {
                    val t = y - 1975.0
                    45.45 + 1.067 * t - t * t / 260.0 - t.pow(3) / 718.0
                }
                y < 2005.0 -> {
                    val t = y - 2000.0
                    63.86 + 0.3345 * t - 0.060374 * t * t + 0.0017275 * t.pow(3) +
                        0.000651814 * t.pow(4) + 0.00002373599 * t.pow(5)
                }
                y < 2050.0 -> {
                    val t = y - 2000.0
                    62.92 + 0.32217 * t + 0.005589 * t * t
                }
                y < 2150.0 -> {
                    val u = (y - 1820.0) / 100.0
                    -20.0 + 32.0 * u * u - 0.5628 * (2150.0 - y)
                }
                else -> {
                    val u = (y - 1820.0) / 100.0
                    -20.0 + 32.0 * u * u
                }
            }
        }

        fun confidenceForYear(year: Int, isRegionDependentEvent: Boolean = false): CalculationConfidence = when {
            year in DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR ->
                if (isRegionDependentEvent) CalculationConfidence.MEDIUM_CALCULATED else CalculationConfidence.HIGH_VERIFIED
            year in 1583..2500 ->
                if (isRegionDependentEvent) CalculationConfidence.LOW_DELTA_T_UNCERTAIN else CalculationConfidence.MEDIUM_CALCULATED
            else -> CalculationConfidence.LOW_DELTA_T_UNCERTAIN
        }

        private fun sind(deg: Double) = sin(deg * DEG_TO_RAD)
        private fun cosd(deg: Double) = cos(deg * DEG_TO_RAD)
        private fun tand(deg: Double) = tan(deg * DEG_TO_RAD)
    }

    override fun calculateDeltaTSeconds(epochMillis: Long): Double {
        val jdUt = julianDayFromEpochMillis(epochMillis)
        val decimalYear = 2000.0 + (jdUt - J2000_JD) / 365.25
        return deltaTSecondsForDecimalYear(decimalYear)
    }

    fun julianDayTTFromEpochMillis(epochMillis: Long): Double {
        val jdUt = julianDayFromEpochMillis(epochMillis)
        return jdUt + calculateDeltaTSeconds(epochMillis) / 86_400.0
    }

    override fun lahiriAyanamshaDeg(epochMillis: Long): Double {
        val jdTT = julianDayTTFromEpochMillis(epochMillis)
        val t = (jdTT - J2000_JD) / 36525.0
        // Chitrapaksha / Lahiri reference: 23° 51' 11.7" at J2000.0 + secular precession
        val ayanJ2000 = 23.0 + 51.0 / 60.0 + 11.7 / 3600.0
        val precessionDeg = (5028.82 * t + 1.111 * t * t) / 3600.0
        return ayanJ2000 + precessionDeg
    }

    /**
     * Apparent geocentric tropical ecliptic longitude of the Sun (degrees) at JD_TT.
     */
    fun sunTropicalLongitude(jd: Double): Double {
        val t = (jd - J2000_JD) / 36525.0
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = norm360(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sind(m) +
            (0.019993 - 0.000101 * t) * sind(2.0 * m) +
            0.000289 * sind(3.0 * m)
        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        return norm360(trueLong - 0.00569 - 0.00478 * sind(omega))
    }

    /**
     * Apparent geocentric tropical ecliptic longitude and latitude of the Moon (degrees)
     * at JD_TT using principal periodic terms from Meeus Ch. 47.
     */
    fun moonTropicalLonLat(jd: Double): Pair<Double, Double> {
        val t = (jd - J2000_JD) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val lPrime = norm360(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0)
        val d = norm360(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0)
        val m = norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t2)
        val mPrime = norm360(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0)
        val f = norm360(93.2720950 + 483202.0175233 * t - 0.0036539 * t2)

        val a1 = norm360(119.75 + 131.849 * t)
        val a2 = norm360(53.09 + 479264.290 * t)
        val e = 1.0 - 0.002516 * t - 0.0000074 * t2

        var sumL = 0.0
        sumL += 6288774.0 * sind(mPrime)
        sumL += 1274027.0 * sind(2 * d - mPrime)
        sumL += 658314.0 * sind(2 * d)
        sumL += 213618.0 * sind(2 * mPrime)
        sumL += -185116.0 * e * sind(m)
        sumL += -114332.0 * sind(2 * f)
        sumL += 58793.0 * sind(2 * d - 2 * mPrime)
        sumL += 57066.0 * e * sind(2 * d - m - mPrime)
        sumL += 53322.0 * sind(2 * d + mPrime)
        sumL += 45758.0 * e * sind(2 * d - m)
        sumL += -40923.0 * e * sind(m - mPrime)
        sumL += -34720.0 * sind(d)
        sumL += -30383.0 * e * sind(m + mPrime)
        sumL += 15327.0 * sind(2 * d - 2 * f)
        sumL += -12528.0 * sind(mPrime + 2 * f)
        sumL += 10980.0 * sind(mPrime - 2 * f)
        sumL += 10675.0 * sind(4 * d - mPrime)
        sumL += 10034.0 * sind(3 * mPrime)
        sumL += 8548.0 * sind(4 * d - 2 * mPrime)
        sumL += -7888.0 * e * sind(2 * d + m - mPrime)
        sumL += -6766.0 * e * sind(2 * d + m)
        sumL += -5163.0 * sind(d - mPrime)
        sumL += 4987.0 * e * sind(d + m)
        sumL += 4036.0 * e * sind(2 * d - m + mPrime)
        sumL += 3994.0 * sind(2 * d + 2 * mPrime)
        sumL += 3958.0 * sind(a1)
        sumL += 1962.0 * sind(lPrime - f)
        sumL += 318.0 * sind(a2)

        val omega = 125.04452 - 1934.136261 * t
        val deltaPsi = -0.00478 * sind(omega)
        val moonLon = norm360(lPrime + sumL / 1_000_000.0 + deltaPsi)

        var sumB = 0.0
        sumB += 5128122.0 * sind(f)
        sumB += 280602.0 * sind(mPrime + f)
        sumB += 277693.0 * sind(mPrime - f)
        sumB += 173237.0 * sind(2 * d - f)
        sumB += 55413.0 * sind(2 * d - mPrime + f)
        sumB += 46271.0 * sind(2 * d - mPrime - f)
        sumB += 32573.0 * sind(2 * d + f)
        sumB += 17198.0 * sind(2 * mPrime + f)
        sumB += 9266.0 * sind(2 * d + mPrime - f)
        sumB += 8822.0 * sind(2 * mPrime - f)
        val moonLat = sumB / 1_000_000.0

        return moonLon to moonLat
    }

    private fun meanObliquityDeg(jd: Double): Double {
        val t = (jd - J2000_JD) / 36525.0
        return 23.439291 - 0.0130042 * t - 0.00000016 * t * t
    }

    private fun eclipticToEquatorial(lonDeg: Double, latDeg: Double, epsDeg: Double): Pair<Double, Double> {
        val sinDec = sind(latDeg) * cosd(epsDeg) + cosd(latDeg) * sind(epsDeg) * sind(lonDeg)
        val dec = asin(sinDec.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
        val y = sind(lonDeg) * cosd(epsDeg) - tand(latDeg) * sind(epsDeg)
        val x = cosd(lonDeg)
        val ra = norm360(atan2(y, x) * RAD_TO_DEG)
        return ra to dec
    }

    private fun greenwichSiderealTimeDeg(jdUt: Double): Double {
        val t = (jdUt - J2000_JD) / 36525.0
        return norm360(
            280.46061837 + 360.98564736629 * (jdUt - J2000_JD) +
                0.000387933 * t * t - (t * t * t) / 38710000.0
        )
    }

    override fun calculateSiderealAscendantDeg(
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): Double {
        val jdUt = julianDayFromEpochMillis(epochMillis)
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        val gst = greenwichSiderealTimeDeg(jdUt)
        val lst = norm360(gst + longitude)
        val eps = meanObliquityDeg(jdTt)
        val y = -cosd(lst)
        val x = sind(lst) * cosd(eps) + tand(latitude) * sind(eps)
        val tropicalAsc = norm360(atan2(y, x) * RAD_TO_DEG + 180.0)
        val ayan = lahiriAyanamshaDeg(epochMillis)
        return norm360(tropicalAsc - ayan)
    }

    override fun calculateSunriseSunsetMillis(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): Pair<Long, Long> {
        val (cy, cm, cd) = DateTimeUtil.clampDate(year, month, day)
        return calculateSunriseSunsetUnclamped(cy, cm, cd, latitude, longitude, timeZoneId)
    }

    private fun calculateSunriseSunsetUnclamped(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): Pair<Long, Long> {
        val noonCal = DateTimeUtil.createCalendarUnclamped(year, month, day, 12, 0, timeZoneId)
        val noonMillis = noonCal.timeInMillis
        val tzOffsetHours = noonCal.timeZone.getOffset(noonMillis) / 3_600_000.0
        val baseMidnightMillis = noonMillis - 12L * 3_600_000L

        fun computeSolarEventMinutes(isSunrise: Boolean): Double {
            var minutesGuess = if (isSunrise) 360.0 else 1080.0
            repeat(4) {
                val epochGuess = baseMidnightMillis + (minutesGuess * 60_000.0).roundToLong()
                val jdTt = julianDayTTFromEpochMillis(epochGuess)
                val sunLon = sunTropicalLongitude(jdTt)
                val eps = meanObliquityDeg(jdTt)
                val (raDeg, decDeg) = eclipticToEquatorial(sunLon, 0.0, eps)

                val t = (jdTt - J2000_JD) / 36525.0
                val l0 = norm360(280.46646 + 36000.76983 * t)
                var eotDeg = l0 - raDeg
                if (eotDeg > 180.0) eotDeg -= 360.0
                if (eotDeg < -180.0) eotDeg += 360.0
                val eotMin = 4.0 * eotDeg

                val cosH0 = (cosd(90.8333) - sind(latitude) * sind(decDeg)) /
                    (cosd(latitude) * cosd(decDeg))
                val h0Deg = acos(cosH0.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
                val solarNoonMin = 720.0 - 4.0 * longitude - eotMin + tzOffsetHours * 60.0
                minutesGuess = if (isSunrise) {
                    solarNoonMin - 4.0 * h0Deg
                } else {
                    solarNoonMin + 4.0 * h0Deg
                }
            }
            return minutesGuess
        }

        val riseMin = computeSolarEventMinutes(isSunrise = true)
        val setMin = computeSolarEventMinutes(isSunrise = false)
        return (baseMidnightMillis + (riseMin * 60_000.0).roundToLong()) to
            (baseMidnightMillis + (setMin * 60_000.0).roundToLong())
    }

    private fun moonAltitudeDeg(epochMillis: Long, latitude: Double, longitude: Double): Double {
        val jdUt = julianDayFromEpochMillis(epochMillis)
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        val (mLon, mLat) = moonTropicalLonLat(jdTt)
        val eps = meanObliquityDeg(jdTt)
        val (ra, dec) = eclipticToEquatorial(mLon, mLat, eps)
        val lst = norm360(greenwichSiderealTimeDeg(jdUt) + longitude)
        val ha = lst - ra
        val sinAlt = sind(latitude) * sind(dec) + cosd(latitude) * cosd(dec) * cosd(ha)
        return asin(sinAlt.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
    }

    fun calculateMoonriseMoonset(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): Pair<Long?, Long?> {
        val noonMillis = DateTimeUtil.createCalendar(year, month, day, 12, 0, timeZoneId).timeInMillis
        val midnight = noonMillis - 12L * 3_600_000L
        val targetAlt = 0.125
        val stepMillis = 12 * 60_000L // 12-minute scan (120 steps/day)
        var riseMillis: Long? = null
        var setMillis: Long? = null

        var prevTime = midnight
        var prevAlt = moonAltitudeDeg(prevTime, latitude, longitude) - targetAlt

        for (step in 1..120) {
            val currTime = midnight + step * stepMillis
            val currAlt = moonAltitudeDeg(currTime, latitude, longitude) - targetAlt
            if (prevAlt < 0.0 && currAlt >= 0.0 && riseMillis == null) {
                riseMillis = bisectTime(prevTime, currTime) { t ->
                    moonAltitudeDeg(t, latitude, longitude) - targetAlt
                }
            } else if (prevAlt >= 0.0 && currAlt < 0.0 && setMillis == null) {
                setMillis = bisectTime(prevTime, currTime) { t ->
                    moonAltitudeDeg(t, latitude, longitude) - targetAlt
                }
            }
            if (riseMillis != null && setMillis != null) break
            prevTime = currTime
            prevAlt = currAlt
        }
        return riseMillis to setMillis
    }

    private fun bisectTime(tLowStart: Long, tHighStart: Long, fn: (Long) -> Double): Long {
        var lo = tLowStart
        var hi = tHighStart
        var fLo = fn(lo)
        repeat(16) {
            val mid = (lo + hi) / 2L
            val fMid = fn(mid)
            if ((fLo <= 0.0 && fMid <= 0.0) || (fLo >= 0.0 && fMid >= 0.0)) {
                lo = mid
                fLo = fMid
            } else {
                hi = mid
            }
        }
        return (lo + hi) / 2L
    }

    private fun tithiAngleDeg(epochMillis: Long): Double {
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        val sunLon = sunTropicalLongitude(jdTt)
        val (moonLon, _) = moonTropicalLonLat(jdTt)
        return norm360(moonLon - sunLon)
    }

    private fun moonSiderealDeg(epochMillis: Long): Double {
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        val (moonLon, _) = moonTropicalLonLat(jdTt)
        return norm360(moonLon - lahiriAyanamshaDeg(epochMillis))
    }

    private fun sunSiderealDeg(epochMillis: Long): Double {
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        return norm360(sunTropicalLongitude(jdTt) - lahiriAyanamshaDeg(epochMillis))
    }

    override fun calculateTithiIndexAt(epochMillis: Long): Int {
        val diff = tithiAngleDeg(epochMillis)
        return (floor(diff / 12.0).toInt().coerceIn(0, 29)) + 1
    }

    override fun calculateNakshatraIndexAt(epochMillis: Long): Int {
        val sid = moonSiderealDeg(epochMillis)
        val span = 360.0 / 27.0
        return (floor(sid / span).toInt().coerceIn(0, 26)) + 1
    }

    private fun calculateYogaIndexAt(epochMillis: Long): Int {
        val sum = norm360(moonSiderealDeg(epochMillis) + sunSiderealDeg(epochMillis))
        val span = 360.0 / 27.0
        return (floor(sum / span).toInt().coerceIn(0, 26)) + 1
    }

    private fun calculateKaranaIndexAt(epochMillis: Long): Int {
        val diff = tithiAngleDeg(epochMillis)
        return (floor(diff / 6.0).toInt().coerceIn(0, 59)) + 1
    }

    private fun findBoundaryRange(
        refMillis: Long,
        stepSpanDeg: Double,
        angleProvider: (Long) -> Double
    ): Pair<Long, Long> {
        val currentAngle = angleProvider(refMillis)
        val idx = floor(currentAngle / stepSpanDeg).toInt()
        val targetStart = idx * stepSpanDeg
        val targetEnd = (idx + 1) * stepSpanDeg

        fun signedDelta(angle: Double, target: Double): Double {
            var d = norm360(angle - target)
            if (d > 180.0) d -= 360.0
            return d
        }

        val step = 20 * 60_000L
        var startLow = refMillis
        var startHigh = refMillis
        for (i in 1..120) {
            val t = refMillis - i * step
            if (signedDelta(angleProvider(t), targetStart) <= 0.0) {
                startLow = t
                startHigh = t + step
                break
            }
        }
        val startTime = bisectTime(startLow, startHigh) { t ->
            signedDelta(angleProvider(t), targetStart)
        }

        var endLow = refMillis
        var endHigh = refMillis + step
        for (i in 1..120) {
            val t = refMillis + i * step
            if (signedDelta(angleProvider(t), targetEnd) >= 0.0) {
                endLow = t - step
                endHigh = t
                break
            }
        }
        val endTime = bisectTime(endLow, endHigh) { t ->
            signedDelta(angleProvider(t), targetEnd)
        }

        return startTime to endTime
    }

    private data class KeplerPlanet(
        val id: String,
        val name: LocalizedText,
        val a: Double,
        val e0: Double, val eRate: Double,
        val i0: Double, val iRate: Double,
        val omega0: Double, val omegaRate: Double,
        val wBar0: Double, val wBarRate: Double,
        val l0: Double, val lRate: Double
    )

    private val keplerPlanets = listOf(
        KeplerPlanet("mercury", LocalizedText("बुध (Budha)", "Mercury"), 0.38709893, 0.20563069, 0.00002527, 7.00487, -0.005947, 48.33167, -0.125341, 77.45645, 0.160477, 252.25084, 149472.674112),
        KeplerPlanet("venus", LocalizedText("शुक्र (Shukra)", "Venus"), 0.72333199, 0.00677323, -0.00004938, 3.39471, -0.000789, 76.68069, -0.277694, 131.53298, -0.001088, 181.97973, 58517.815387),
        KeplerPlanet("mars", LocalizedText("मंगल (Mangala)", "Mars"), 1.52366231, 0.09341233, 0.00011902, 1.85061, -0.008131, 49.57854, -0.292573, 336.04084, 0.444411, 355.45332, 19140.302685),
        KeplerPlanet("jupiter", LocalizedText("गुरु (Brihaspati)", "Jupiter"), 5.20336301, 0.04839266, -0.00012880, 1.30530, -0.001837, 100.55615, 0.204691, 14.75385, 0.212527, 34.40438, 3034.746128),
        KeplerPlanet("saturn", LocalizedText("शनि (Shani)", "Saturn"), 9.53707032, 0.05415060, -0.00036762, 2.48446, 0.001936, 113.71504, -0.288678, 92.43194, -0.418972, 49.94432, 1222.493622)
    )

    private fun heliocentricXYZ(p: KeplerPlanet, t: Double): Triple<Double, Double, Double> {
        val e = p.e0 + p.eRate * t
        val i = p.i0 + p.iRate * t
        val omega = p.omega0 + p.omegaRate * t
        val wBar = p.wBar0 + p.wBarRate * t
        val l = norm360(p.l0 + p.lRate * t)
        val w = wBar - omega
        val mDeg = norm360(l - wBar)
        val mRad = mDeg * DEG_TO_RAD

        var eccAnom = mRad + e * sin(mRad)
        repeat(6) {
            eccAnom -= (eccAnom - e * sin(eccAnom) - mRad) / (1.0 - e * cos(eccAnom))
        }
        val xv = p.a * (cos(eccAnom) - e)
        val yv = p.a * sqrt(1.0 - e * e) * sin(eccAnom)
        val vDeg = atan2(yv, xv) * RAD_TO_DEG
        val r = sqrt(xv * xv + yv * yv)

        val vw = vDeg + w
        val xh = r * (cosd(omega) * cosd(vw) - sind(omega) * sind(vw) * cosd(i))
        val yh = r * (sind(omega) * cosd(vw) + cosd(omega) * sind(vw) * cosd(i))
        val zh = r * (sind(vw) * sind(i))
        return Triple(xh, yh, zh)
    }

    private fun earthHeliocentricXYZ(t: Double): Triple<Double, Double, Double> {
        val e = 0.01670863 - 0.00004204 * t
        val wBar = 102.93735 + 0.32327 * t
        val l = norm360(100.46435 + 35999.37245 * t)
        val mRad = norm360(l - wBar) * DEG_TO_RAD
        var eccAnom = mRad + e * sin(mRad)
        repeat(6) {
            eccAnom -= (eccAnom - e * sin(eccAnom) - mRad) / (1.0 - e * cos(eccAnom))
        }
        val xv = cos(eccAnom) - e
        val yv = sqrt(1.0 - e * e) * sin(eccAnom)
        val vDeg = atan2(yv, xv) * RAD_TO_DEG
        val r = sqrt(xv * xv + yv * yv)
        val lon = vDeg + wBar
        return Triple(r * cosd(lon), r * sind(lon), 0.0)
    }

    private fun geocentricPlanetTropicalLon(p: KeplerPlanet, jdTt: Double): Double {
        val t = (jdTt - J2000_JD) / 36525.0
        val (xp, yp, _) = heliocentricXYZ(p, t)
        val (xe, ye, _) = earthHeliocentricXYZ(t)
        return norm360(atan2(yp - ye, xp - xe) * RAD_TO_DEG)
    }

    private fun makePlanetPosition(
        id: String,
        name: LocalizedText,
        siderealDeg: Double,
        isRetrograde: Boolean
    ): PlanetPosition {
        val norm = norm360(siderealDeg)
        val rashiIdx = floor(norm / 30.0).toInt().coerceIn(0, 11)
        val degInRashi = norm - rashiIdx * 30.0
        val nakSpan = 360.0 / 27.0
        val nakNum = floor(norm / nakSpan).toInt().coerceIn(0, 26) + 1
        val pada = floor((norm - (nakNum - 1) * nakSpan) / (nakSpan / 4.0)).toInt().coerceIn(0, 3) + 1
        return PlanetPosition(
            id = id,
            name = name,
            siderealLongitudeDeg = norm,
            rashiIndex = rashiIdx,
            rashiName = PanchangNames.rashis[rashiIdx],
            degreeInRashi = degInRashi,
            nakshatraNumber = nakNum,
            nakshatraName = PanchangNames.nakshatras[nakNum - 1],
            pada = pada,
            isRetrograde = isRetrograde
        )
    }

    override fun calculatePlanetaryPositions(epochMillis: Long): List<PlanetPosition> {
        val jdTt = julianDayTTFromEpochMillis(epochMillis)
        val ayan = lahiriAyanamshaDeg(epochMillis)
        val t = (jdTt - J2000_JD) / 36525.0

        val sunSid = norm360(sunTropicalLongitude(jdTt) - ayan)
        val (moonTrop, _) = moonTropicalLonLat(jdTt)
        val moonSid = norm360(moonTrop - ayan)

        val rahuTrop = norm360(125.04452 - 1934.136261 * t)
        val rahuSid = norm360(rahuTrop - ayan)
        val ketuSid = norm360(rahuSid + 180.0)

        val list = mutableListOf(
            makePlanetPosition("sun", LocalizedText("सूर्य (Surya)", "Sun"), sunSid, false),
            makePlanetPosition("moon", LocalizedText("चन्द्र (Chandra)", "Moon"), moonSid, false)
        )

        for (planet in keplerPlanets) {
            val lonNow = norm360(geocentricPlanetTropicalLon(planet, jdTt) - ayan)
            val lonPrev = norm360(geocentricPlanetTropicalLon(planet, jdTt - 1.0) - ayan)
            var delta = lonNow - lonPrev
            if (delta > 180.0) delta -= 360.0
            if (delta < -180.0) delta += 360.0
            list.add(makePlanetPosition(planet.id, planet.name, lonNow, delta < 0.0))
        }

        list.add(makePlanetPosition("rahu", LocalizedText("राहु (Rahu)", "Rahu"), rahuSid, true))
        list.add(makePlanetPosition("ketu", LocalizedText("केतु (Ketu)", "Ketu"), ketuSid, true))
        return list
    }

    override fun calculateCalendarDaySnapshot(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition,
        includeMoonRiseSet: Boolean
    ): CalendarDaySummary {
        val (cy, cm, cd) = DateTimeUtil.clampDate(year, month, day)
        val tzId = location.timeZoneId
        val (sunriseMillis, sunsetMillis) = calculateSunriseSunsetMillis(
            cy, cm, cd, location.latitude, location.longitude, tzId
        )
        val (moonriseMillis, moonsetMillis) = if (includeMoonRiseSet) {
            calculateMoonriseMoonset(cy, cm, cd, location.latitude, location.longitude, tzId)
        } else {
            null to null
        }

        val isoDate = DateTimeUtil.toIsoDate(cy, cm, cd)
        val dowSunZero = DateTimeUtil.dayOfWeekSundayZero(cy, cm, cd, tzId)
        val vara = PanchangNames.varas[dowSunZero]

        val tithiNum = calculateTithiIndexAt(sunriseMillis)
        val isShukla = tithiNum <= 15
        val tithiName = PanchangNames.tithiName(tithiNum)
        val paksha = if (isShukla) PanchangNames.shuklaPaksha else PanchangNames.krishnaPaksha

        val nakNum = calculateNakshatraIndexAt(sunriseMillis)
        val nakName = PanchangNames.nakshatras[nakNum - 1]
        val yogaNum = calculateYogaIndexAt(sunriseMillis)
        val yogaName = PanchangNames.yogas[yogaNum - 1]
        val karanaNum = calculateKaranaIndexAt(sunriseMillis)
        val karanaName = PanchangNames.karanaName(karanaNum)

        val (masaIdx, isAdhika) = computePurnimantaMasaInfo(sunriseMillis, isShukla)
        val masa = PanchangNames.masas[masaIdx]
        val (vikramSamvat, shakaSamvat) = computeSamvat(cy, cm, masaIdx, isShukla)

        val tithiAtSunset = calculateTithiIndexAt(sunsetMillis + 30 * 60_000L)
        val tithiAtNextSunrise = if (tithiNum == 10 || tithiNum == 14 || tithiNum == 25 || tithiNum == 29) {
            val nextCal = DateTimeUtil.createCalendarUnclamped(cy, cm, cd, 12, 0, tzId).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val (nextRise, _) = calculateSunriseSunsetUnclamped(
                nextCal.get(Calendar.YEAR),
                nextCal.get(Calendar.MONTH) + 1,
                nextCal.get(Calendar.DAY_OF_MONTH),
                location.latitude,
                location.longitude,
                tzId
            )
            calculateTithiIndexAt(nextRise)
        } else {
            null
        }
        val isEkadashi = (tithiNum == 11 || tithiNum == 26) ||
            (tithiNum == 10 && tithiAtNextSunrise != null && tithiAtNextSunrise in 12..13) ||
            (tithiNum == 25 && tithiAtNextSunrise != null && tithiAtNextSunrise in 27..28)
        val isPradosh = (tithiAtSunset == 13 || tithiAtSunset == 28)
        val isPurnima = (tithiNum == 15) ||
            (tithiNum == 14 && tithiAtNextSunrise != null && tithiAtNextSunrise in 16..17)
        val isAmavasya = (tithiNum == 30) ||
            (tithiNum == 29 && tithiAtNextSunrise != null && tithiAtNextSunrise in 1..2)

        val eraRuleMode = EraRuleMode.forYear(cy)
        val confidence = confidenceForYear(cy, isRegionDependentEvent = false)
        val deltaT = calculateDeltaTSeconds(sunriseMillis)
        val validOrder = sunriseMillis < sunsetMillis &&
            tithiNum in 1..30 &&
            nakNum in 1..27 &&
            yogaNum in 1..27 &&
            karanaNum in 1..60

        return CalendarDaySummary(
            isoDate = isoDate,
            dayOfMonth = cd,
            tithiShortHi = tithiName.hi,
            tithiShortEn = tithiName.en,
            isShukla = isShukla,
            isEkadashi = isEkadashi,
            isPradosh = isPradosh,
            isPurnima = isPurnima,
            isAmavasya = isAmavasya,
            festivals = emptyList(),
            tithiNumber = tithiNum,
            pakshaHi = paksha.hi,
            pakshaEn = paksha.en,
            nakshatraNumber = nakNum,
            nakshatraHi = nakName.hi,
            nakshatraEn = nakName.en,
            yogaNumber = yogaNum,
            yogaHi = yogaName.hi,
            yogaEn = yogaName.en,
            karanaNumber = karanaNum,
            karanaHi = karanaName.hi,
            karanaEn = karanaName.en,
            varaHi = vara.hi,
            varaEn = vara.en,
            masaIndex = masaIdx,
            masaHi = if (isAdhika) "अधिक ${masa.hi}" else masa.hi,
            masaEn = if (isAdhika) "Adhika ${masa.en}" else masa.en,
            isAdhikaMasa = isAdhika,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat,
            sunriseFormatted = DateTimeUtil.formatTime(sunriseMillis, tzId),
            sunsetFormatted = DateTimeUtil.formatTime(sunsetMillis, tzId),
            moonriseFormatted = moonriseMillis?.let { DateTimeUtil.formatTime(it, tzId) } ?: "—",
            moonsetFormatted = moonsetMillis?.let { DateTimeUtil.formatTime(it, tzId) } ?: "—",
            eraRuleMode = eraRuleMode,
            confidence = confidence,
            deltaTSeconds = deltaT,
            validationPassed = validOrder
        )
    }

    override fun calculateDailyPanchang(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): DailyPanchang {
        val (cy, cm, cd) = DateTimeUtil.clampDate(year, month, day)
        val tzId = location.timeZoneId
        val (sunriseMillis, sunsetMillis) = calculateSunriseSunsetMillis(
            cy, cm, cd, location.latitude, location.longitude, tzId
        )
        val (moonriseMillis, moonsetMillis) = calculateMoonriseMoonset(
            cy, cm, cd, location.latitude, location.longitude, tzId
        )

        val isoDate = DateTimeUtil.toIsoDate(cy, cm, cd)
        val dowSunZero = DateTimeUtil.dayOfWeekSundayZero(cy, cm, cd, tzId)
        val vara = PanchangNames.varas[dowSunZero]

        val tithiNum = calculateTithiIndexAt(sunriseMillis)
        val (tithiStart, tithiEnd) = findBoundaryRange(sunriseMillis, 12.0) { t -> tithiAngleDeg(t) }
        val isShukla = tithiNum <= 15
        val tithiInfo = TithiInfo(
            number = tithiNum,
            name = PanchangNames.tithiName(tithiNum),
            paksha = if (isShukla) PanchangNames.shuklaPaksha else PanchangNames.krishnaPaksha,
            isShukla = isShukla,
            startTimeFormatted = DateTimeUtil.formatTime(tithiStart, tzId, true, isoDate),
            endTimeFormatted = DateTimeUtil.formatTime(tithiEnd, tzId, true, isoDate),
            startEpochMillis = tithiStart,
            endEpochMillis = tithiEnd
        )

        val nextTithiNum = if (tithiNum == 30) 1 else tithiNum + 1
        val nextTithiIsShukla = nextTithiNum <= 15
        val nextTithi = TithiInfo(
            number = nextTithiNum,
            name = PanchangNames.tithiName(nextTithiNum),
            paksha = if (nextTithiIsShukla) PanchangNames.shuklaPaksha else PanchangNames.krishnaPaksha,
            isShukla = nextTithiIsShukla,
            startTimeFormatted = DateTimeUtil.formatTime(tithiEnd, tzId, true, isoDate),
            endTimeFormatted = "—",
            startEpochMillis = tithiEnd,
            endEpochMillis = tithiEnd
        )

        val nakNum = calculateNakshatraIndexAt(sunriseMillis)
        val (nakStart, nakEnd) = findBoundaryRange(sunriseMillis, 360.0 / 27.0) { t -> moonSiderealDeg(t) }
        val moonSidAtRise = moonSiderealDeg(sunriseMillis)
        val nakSpan = 360.0 / 27.0
        val pada = floor((moonSidAtRise - (nakNum - 1) * nakSpan) / (nakSpan / 4.0)).toInt().coerceIn(0, 3) + 1
        val nakInfo = NakshatraInfo(
            number = nakNum,
            name = PanchangNames.nakshatras[nakNum - 1],
            pada = pada,
            lord = PanchangNames.nakshatraLord(nakNum),
            startTimeFormatted = DateTimeUtil.formatTime(nakStart, tzId, true, isoDate),
            endTimeFormatted = DateTimeUtil.formatTime(nakEnd, tzId, true, isoDate),
            startEpochMillis = nakStart,
            endEpochMillis = nakEnd
        )

        val yogaNum = calculateYogaIndexAt(sunriseMillis)
        val (yogaStart, yogaEnd) = findBoundaryRange(sunriseMillis, 360.0 / 27.0) { t ->
            norm360(moonSiderealDeg(t) + sunSiderealDeg(t))
        }
        val yogaInfo = YogaInfo(
            number = yogaNum,
            name = PanchangNames.yogas[yogaNum - 1],
            startTimeFormatted = DateTimeUtil.formatTime(yogaStart, tzId, true, isoDate),
            endTimeFormatted = DateTimeUtil.formatTime(yogaEnd, tzId, true, isoDate)
        )

        val karanaNum = calculateKaranaIndexAt(sunriseMillis)
        val (karanaStart, karanaEnd) = findBoundaryRange(sunriseMillis, 6.0) { t -> tithiAngleDeg(t) }
        val karanaInfo = KaranaInfo(
            number = karanaNum,
            name = PanchangNames.karanaName(karanaNum),
            startTimeFormatted = DateTimeUtil.formatTime(karanaStart, tzId, true, isoDate),
            endTimeFormatted = DateTimeUtil.formatTime(karanaEnd, tzId, true, isoDate)
        )

        val dayDuration = sunsetMillis - sunriseMillis
        val part8 = dayDuration / 8L

        fun segment8(idx1To8: Int, label: LocalizedText, auspicious: Boolean = false): TimeWindow {
            val s = sunriseMillis + (idx1To8 - 1) * part8
            val e = s + part8
            return TimeWindow(
                label = label,
                startFormatted = DateTimeUtil.formatTime(s, tzId),
                endFormatted = DateTimeUtil.formatTime(e, tzId),
                isAuspicious = auspicious
            )
        }

        val rahuIdx = intArrayOf(8, 2, 7, 5, 6, 4, 3)[dowSunZero]
        val yamaIdx = intArrayOf(5, 4, 3, 2, 1, 7, 6)[dowSunZero]
        val gulikaIdx = intArrayOf(7, 6, 5, 4, 3, 2, 1)[dowSunZero]

        val rahuKaal = segment8(rahuIdx, LocalizedText("राहुकाल", "Rahu Kaal"), false)
        val yamaganda = segment8(yamaIdx, LocalizedText("यमगण्ड", "Yamaganda"), false)
        val gulikaKaal = segment8(gulikaIdx, LocalizedText("गुलिक काल", "Gulika Kaal"), false)

        val abhijitStart = sunriseMillis + (dayDuration * 7L) / 15L
        val abhijitEnd = sunriseMillis + (dayDuration * 8L) / 15L
        val abhijit = TimeWindow(
            label = LocalizedText("अभिजीत मुहूर्त", "Abhijit Muhurat"),
            startFormatted = DateTimeUtil.formatTime(abhijitStart, tzId),
            endFormatted = DateTimeUtil.formatTime(abhijitEnd, tzId),
            isAuspicious = true
        )

        val sunSid = sunSiderealDeg(sunriseMillis)
        val sunRashiIdx = floor(sunSid / 30.0).toInt().coerceIn(0, 11)
        val moonRashiIdx = floor(moonSidAtRise / 30.0).toInt().coerceIn(0, 11)

        val (masaIdx, isAdhika) = computePurnimantaMasaInfo(sunriseMillis, isShukla)
        val baseMasa = PanchangNames.masas[masaIdx]
        val masa = if (isAdhika) {
            LocalizedText("अधिक ${baseMasa.hi}", "Adhika ${baseMasa.en}")
        } else {
            baseMasa
        }
        val masaNote = when (tradition) {
            RegionalTradition.BIHAR -> LocalizedText("पूर्णिमांत प्रणाली (बिहार)", "Purnimanta System (Bihar)")
            RegionalTradition.MAITHIL -> LocalizedText("मैथिल पूर्णिमांत प्रणाली", "Maithil Purnimanta System")
            RegionalTradition.TIRHUT -> LocalizedText("तिरहुत पूर्णिमांत प्रणाली", "Tirhut Purnimanta System")
        }

        val rituIdx = (masaIdx / 2).coerceIn(0, 5)
        val ritu = PanchangNames.ritus[rituIdx]

        val sunTrop = sunTropicalLongitude(julianDayTTFromEpochMillis(sunriseMillis))
        val isUttarayana = sunTrop >= 270.0 || sunTrop < 90.0
        val ayana = if (isUttarayana) {
            LocalizedText("उत्तरायण", "Uttarayana")
        } else {
            LocalizedText("दक्षिणायण", "Dakshinayana")
        }

        val (vikramSamvat, shakaSamvat) = computeSamvat(cy, cm, masaIdx, isShukla)
        val samvatIdx = (vikramSamvat + 9).mod(60)
        val samvatsaraName = LocalizedText(
            PanchangNames.samvatsaras[samvatIdx],
            PanchangNames.samvatsarasEn[samvatIdx]
        )

        val planets = calculatePlanetaryPositions(sunriseMillis)
        val ayanDeg = lahiriAyanamshaDeg(sunriseMillis)
        val jdRise = julianDayFromEpochMillis(sunriseMillis)
        val deltaT = calculateDeltaTSeconds(sunriseMillis)
        val eraRuleMode = EraRuleMode.forYear(cy)
        val confidence = confidenceForYear(cy, isRegionDependentEvent = false)

        val confidenceNotice = when (eraRuleMode) {
            EraRuleMode.VERIFIED_CORE_1900_2100 -> LocalizedText(
                "1900–2100 ई. सत्यापित कोर रेंज: दृक् गणित एवं लाहिड़ी अयनांश आधारित उच्च सटीकता।",
                "Verified 1900–2100 AD core range: High-confidence Drik Ganita & Lahiri Ayanamsha."
            )
            EraRuleMode.HISTORICAL_ASTRONOMICAL -> LocalizedText(
                "ऐतिहासिक खगोलीय गणना (${cy} ई.): ΔT ≈ ${deltaT.roundToInt()}s लागू। ऐतिहासिक युग में स्थानीय सूर्य-सिद्धांत/जूलियन परंपरा से तिथि-भेद संभव।",
                "Historical astronomical calculation ($cy AD, ΔT ≈ ${deltaT.roundToInt()}s). Historical civic/Siddhanta conventions may differ."
            )
            EraRuleMode.FUTURE_EXTRAPOLATED -> LocalizedText(
                "भविष्य खगोलीय प्रक्षेपण (${cy} ई.): ΔT ≈ ${deltaT.roundToInt()}s। दीर्घकालिक ΔT परिवर्तन एवं भावी पंचांग सभा निर्णय अनिश्चित हैं।",
                "Future astronomical projection ($cy AD, ΔT ≈ ${deltaT.roundToInt()}s). Long-term ΔT drift and future regional observance rules are uncertain."
            )
        }

        return DailyPanchang(
            isoDate = isoDate,
            gregorianDateFormattedHi = DateTimeUtil.formatGregorianHi(cy, cm, cd, vara.hi),
            gregorianDateFormattedEn = DateTimeUtil.formatGregorianEn(cy, cm, cd, vara.en),
            hinduDateSummaryHi = "${masa.hi}, ${tithiInfo.paksha.hi}, ${tithiInfo.name.hi} • वि.सं. $vikramSamvat",
            hinduDateSummaryEn = "${masa.en}, ${tithiInfo.paksha.en}, ${tithiInfo.name.en} • VS $vikramSamvat",
            vara = vara,
            tithi = tithiInfo,
            nextTithi = nextTithi,
            nakshatra = nakInfo,
            yoga = yogaInfo,
            karana = karanaInfo,
            masa = masa,
            masaSystemNote = masaNote,
            ritu = ritu,
            ayana = ayana,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat,
            samvatsaraName = samvatsaraName,
            sunriseFormatted = DateTimeUtil.formatTime(sunriseMillis, tzId),
            sunsetFormatted = DateTimeUtil.formatTime(sunsetMillis, tzId),
            moonriseFormatted = moonriseMillis?.let { DateTimeUtil.formatTime(it, tzId) } ?: "—",
            moonsetFormatted = moonsetMillis?.let { DateTimeUtil.formatTime(it, tzId) } ?: "—",
            rahuKaal = rahuKaal,
            yamaganda = yamaganda,
            gulikaKaal = gulikaKaal,
            abhijitMuhurat = abhijit,
            moonRashi = PanchangNames.rashis[moonRashiIdx],
            sunRashi = PanchangNames.rashis[sunRashiIdx],
            planetaryPositions = planets,
            isAdhikaMasa = isAdhika,
            meta = AstronomicalMeta(
                engineName = engineName,
                method = PanchangMethod.DRIK_GANITA,
                ayanamshaMode = AyanamshaMode.LAHIRI,
                ayanamshaDegrees = ayanDeg,
                julianDayAtSunrise = jdRise,
                timeZoneId = tzId,
                latitude = location.latitude,
                longitude = location.longitude,
                deltaTSeconds = deltaT,
                eraRuleMode = eraRuleMode,
                confidence = confidence,
                confidenceNotice = confidenceNotice,
                accuracyNotice = LocalizedText(
                    "दृक् गणित एवं लाहिड़ी अयनांश आधारित गणना। विशेष कर्मकांड व व्रत-निर्णय हेतु स्थानीय ${tradition.labelHi} से मिलान करें।",
                    "Computed using Drik Ganita & Lahiri Ayanamsha. Verify ritual fasting dates with local ${tradition.labelEn}."
                )
            )
        )
    }

    private fun computeSamvat(year: Int, month: Int, masaIdx: Int, isShukla: Boolean): Pair<Int, Int> {
        val isBeforeChaitraShukla = (month < 3) || (month <= 4 && (masaIdx >= 10 || (masaIdx == 0 && !isShukla)))
        val vikramSamvat = year + if (isBeforeChaitraShukla) 56 else 57
        val shakaSamvat = vikramSamvat - 135
        return vikramSamvat to shakaSamvat
    }

    /**
     * Purnimanta Masa + Adhika Masa detection:
     * - For Shukla Paksha (angle 0..180°), trace backward to the starting Amavasya and forward to the ending Amavasya.
     * - For Krishna Paksha (angle 180..360°), trace forward to the upcoming Amavasya (which initiates that Purnimanta month's Shukla Paksha).
     * - Adhika Masa occurs when the Sun remains in the same sidereal Rashi across consecutive Amavasyas.
     */
    private fun computePurnimantaMasaInfo(sunriseMillis: Long, isShukla: Boolean): Pair<Int, Boolean> {
        val angle = tithiAngleDeg(sunriseMillis) // 0..360
        val synodicMeanRate = 360.0 / 29.530588 // ~12.19075 deg/day

        val prevAmavasyaMillis = sunriseMillis - ((angle / synodicMeanRate) * MS_PER_DAY).roundToLong()
        val nextAmavasyaMillis = sunriseMillis + (((360.0 - angle) / synodicMeanRate) * MS_PER_DAY).roundToLong()

        val refAmavasyaMillis = if (isShukla) prevAmavasyaMillis else nextAmavasyaMillis
        val endOfCycleMillis = if (isShukla) nextAmavasyaMillis else {
            nextAmavasyaMillis + (29.530588 * MS_PER_DAY).roundToLong()
        }

        val sunRashiStart = floor(sunSiderealDeg(refAmavasyaMillis) / 30.0).toInt().coerceIn(0, 11)
        val sunRashiEnd = floor(sunSiderealDeg(endOfCycleMillis) / 30.0).toInt().coerceIn(0, 11)

        val masaIdx = (sunRashiStart + 1) % 12
        val isAdhika = (sunRashiStart == sunRashiEnd)
        return masaIdx to isAdhika
    }

    fun formatDegreesDms(deg: Double): String {
        val d = floor(deg).toInt()
        val mFloat = (deg - d) * 60.0
        val m = floor(mFloat).toInt()
        val s = ((mFloat - m) * 60.0).roundToInt()
        return String.format(Locale.US, "%02d° %02d' %02d\"", d, m, s)
    }
}
