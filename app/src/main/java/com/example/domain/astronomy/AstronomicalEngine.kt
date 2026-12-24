package com.example.domain.astronomy

import com.example.domain.model.CalendarDaySummary
import com.example.domain.model.DailyPanchang
import com.example.domain.model.LocationCity
import com.example.domain.model.PlanetPosition
import com.example.domain.model.RegionalTradition

/**
 * Abstraction over astronomical calculations supporting 1000–3000 AD Drik Ganita
 * & Lahiri Chitrapaksha Ayanamsha ephemeris calculations.
 */
interface AstronomicalEngine {
    val engineName: String

    fun calculateDailyPanchang(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition = RegionalTradition.BIHAR
    ): DailyPanchang

    fun calculateCalendarDaySnapshot(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition = RegionalTradition.BIHAR,
        includeMoonRiseSet: Boolean = true
    ): CalendarDaySummary

    fun calculatePlanetaryPositions(
        epochMillis: Long
    ): List<PlanetPosition>

    fun calculateSiderealAscendantDeg(
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): Double

    fun lahiriAyanamshaDeg(epochMillis: Long): Double

    fun calculateDeltaTSeconds(epochMillis: Long): Double

    fun calculateTithiIndexAt(epochMillis: Long): Int

    fun calculateNakshatraIndexAt(epochMillis: Long): Int

    fun calculateSunriseSunsetMillis(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): Pair<Long, Long>
}
