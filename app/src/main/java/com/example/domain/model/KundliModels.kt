package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BirthDetails(
    val name: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour24: Int,
    val minute: Int,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = "Asia/Kolkata"
)

data class BhavaHouse(
    val houseNumber: Int, // 1..12
    val rashiIndex: Int, // 0..11
    val rashiName: LocalizedText,
    val planetsInHouse: List<String> // planet IDs
)

data class DashaPeriod(
    val planetId: String,
    val planetName: LocalizedText,
    val startDateIso: String,
    val endDateIso: String,
    val durationYears: Double,
    val isCurrent: Boolean
)

data class ManglikAnalysis(
    val isManglikFromLagna: Boolean,
    val isManglikFromMoon: Boolean,
    val marsHouseFromLagna: Int,
    val marsHouseFromMoon: Int,
    val severityLabel: LocalizedText,
    val explanation: LocalizedText
)

data class KundliChart(
    val birthDetails: BirthDetails,
    val lagnaRashiIndex: Int,
    val lagnaRashiName: LocalizedText,
    val lagnaDegrees: Double,
    val lagnaNakshatra: LocalizedText,
    val moonRashiIndex: Int,
    val moonRashiName: LocalizedText,
    val janmaNakshatra: LocalizedText,
    val janmaNakshatraPada: Int,
    val houses: List<BhavaHouse>,
    val grahas: List<PlanetPosition>,
    val mahadashas: List<DashaPeriod>,
    val dashaMethodologyNote: LocalizedText,
    val manglikAnalysis: ManglikAnalysis,
    val ayanamshaDegrees: Double
)

data class KootaScore(
    val name: LocalizedText,
    val maxScore: Double,
    val obtainedScore: Double,
    val description: LocalizedText
)

data class GunaMilanResult(
    val groomName: String,
    val brideName: String,
    val totalScore: Double,
    val maxTotalScore: Double, // 36.0
    val kootas: List<KootaScore>,
    val compatibilityVerdict: LocalizedText,
    val manglikComparisonNote: LocalizedText,
    val nadiDoshaPresent: Boolean,
    val bhakootDoshaPresent: Boolean
)

@Serializable
data class SavedKundliRecord(
    val id: Long = 0,
    val name: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour24: Int,
    val minute: Int,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val lagnaNameHi: String,
    val rashiNameHi: String,
    val nakshatraNameHi: String,
    val createdAtMillis: Long
)
