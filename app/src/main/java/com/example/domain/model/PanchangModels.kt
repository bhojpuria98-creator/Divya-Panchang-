package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EraRuleMode(val labelHi: String, val labelEn: String) {
    HISTORICAL_ASTRONOMICAL(
        "ऐतिहासिक गणना नियम (1000–1899 ई.)",
        "Historical Astronomical Rules (1000–1899 AD)"
    ),
    VERIFIED_CORE_1900_2100(
        "सत्यापित आधुनिक पंचांग (1900–2100 ई.)",
        "Verified Core Dataset (1900–2100 AD)"
    ),
    FUTURE_EXTRAPOLATED(
        "भविष्य खगोलीय प्रक्षेपण (2101–3000 ई.)",
        "Future Astronomical Projection (2101–3000 AD)"
    );

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn

    companion object {
        fun forYear(year: Int): EraRuleMode = when {
            year < 1900 -> HISTORICAL_ASTRONOMICAL
            year <= 2100 -> VERIFIED_CORE_1900_2100
            else -> FUTURE_EXTRAPOLATED
        }
    }
}

@Serializable
enum class CalculationConfidence(val labelHi: String, val labelEn: String) {
    HIGH_VERIFIED(
        "उच्च सटीकता (1900–2100 सत्यापित)",
        "High Confidence (Verified 1900–2100)"
    ),
    MEDIUM_CALCULATED(
        "खगोलीय गणना (क्षेत्र-सापेक्ष)",
        "Calculated Astronomical (Regional Variation)"
    ),
    LOW_DELTA_T_UNCERTAIN(
        "दीर्घकालिक गणना (ΔT व परंपरा अनिश्चित)",
        "Long-Range Astronomical (ΔT & Observance Uncertain)"
    );

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
data class TithiInfo(
    val number: Int, // 1..30 (1..15 Shukla, 16..30 Krishna)
    val name: LocalizedText,
    val paksha: LocalizedText,
    val isShukla: Boolean,
    val startTimeFormatted: String,
    val endTimeFormatted: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long
)

@Serializable
data class NakshatraInfo(
    val number: Int, // 1..27
    val name: LocalizedText,
    val pada: Int, // 1..4
    val lord: LocalizedText,
    val startTimeFormatted: String,
    val endTimeFormatted: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long
)

@Serializable
data class YogaInfo(
    val number: Int, // 1..27
    val name: LocalizedText,
    val startTimeFormatted: String,
    val endTimeFormatted: String
)

@Serializable
data class KaranaInfo(
    val number: Int, // 1..60
    val name: LocalizedText,
    val startTimeFormatted: String,
    val endTimeFormatted: String
)

@Serializable
data class TimeWindow(
    val label: LocalizedText,
    val startFormatted: String,
    val endFormatted: String,
    val isAuspicious: Boolean
)

@Serializable
data class PlanetPosition(
    val id: String,
    val name: LocalizedText,
    val siderealLongitudeDeg: Double,
    val rashiIndex: Int, // 0..11
    val rashiName: LocalizedText,
    val degreeInRashi: Double,
    val nakshatraNumber: Int,
    val nakshatraName: LocalizedText,
    val pada: Int,
    val isRetrograde: Boolean = false
)

@Serializable
data class AstronomicalMeta(
    val engineName: String,
    val method: PanchangMethod,
    val ayanamshaMode: AyanamshaMode,
    val ayanamshaDegrees: Double,
    val julianDayAtSunrise: Double,
    val timeZoneId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracyNotice: LocalizedText,
    val deltaTSeconds: Double = 69.0,
    val eraRuleMode: EraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
    val confidence: CalculationConfidence = CalculationConfidence.HIGH_VERIFIED,
    val confidenceNotice: LocalizedText = LocalizedText(
        "सत्यापित दृक् गणित एवं लाहिड़ी अयनांश गणना।",
        "Verified Drik Ganita & Lahiri Ayanamsha calculation."
    )
)

@Serializable
data class DailyPanchang(
    val isoDate: String,
    val gregorianDateFormattedHi: String,
    val gregorianDateFormattedEn: String,
    val hinduDateSummaryHi: String,
    val hinduDateSummaryEn: String,
    val vara: LocalizedText,
    val tithi: TithiInfo,
    val nextTithi: TithiInfo?,
    val nakshatra: NakshatraInfo,
    val yoga: YogaInfo,
    val karana: KaranaInfo,
    val masa: LocalizedText,
    val masaSystemNote: LocalizedText,
    val ritu: LocalizedText,
    val ayana: LocalizedText,
    val vikramSamvat: Int,
    val shakaSamvat: Int,
    val samvatsaraName: LocalizedText,
    val sunriseFormatted: String,
    val sunsetFormatted: String,
    val moonriseFormatted: String,
    val moonsetFormatted: String,
    val rahuKaal: TimeWindow,
    val yamaganda: TimeWindow,
    val gulikaKaal: TimeWindow,
    val abhijitMuhurat: TimeWindow,
    val moonRashi: LocalizedText,
    val sunRashi: LocalizedText,
    val planetaryPositions: List<PlanetPosition>,
    val meta: AstronomicalMeta,
    val isAdhikaMasa: Boolean = false
)
