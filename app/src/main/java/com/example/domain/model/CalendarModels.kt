package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class FestivalCategory(val labelHi: String, val labelEn: String) {
    EKADASHI("एकादशी", "Ekadashi"),
    PRADOSH("प्रदोष व्रत", "Pradosh Vrat"),
    PURNIMA_AMAVASYA("पूर्णिमा / अमावस्या", "Purnima / Amavasya"),
    MAJOR_FESTIVAL("प्रमुख पर्व", "Major Festival"),
    BIHAR_REGIONAL("बिहार विशेष", "Bihar Regional"),
    MAITHIL_TIRHUT("मैथिल / तिरहुत", "Maithil / Tirhut"),
    VRAT("अन्य व्रत", "Other Vrat");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
data class HinduFestival(
    val id: String,
    val isoDate: String,
    val month: Int, // 1..12
    val dayOfMonth: Int,
    val title: LocalizedText,
    val category: FestivalCategory,
    val tithiSummary: LocalizedText,
    val description: LocalizedText,
    val vratKatha: LocalizedText,
    val pujaVidhi: LocalizedText,
    val isRegionDependent: Boolean,
    val regionalVariationNote: LocalizedText?,
    val appliesToTraditions: Set<RegionalTradition> = RegionalTradition.entries.toSet(),
    val eraRuleMode: EraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
    val confidence: CalculationConfidence = CalculationConfidence.HIGH_VERIFIED,
    val isCalculatedProjection: Boolean = false
)

@Serializable
data class CalendarDaySummary(
    val isoDate: String,
    val dayOfMonth: Int,
    val tithiShortHi: String,
    val tithiShortEn: String,
    val isShukla: Boolean,
    val isEkadashi: Boolean,
    val isPradosh: Boolean,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val festivals: List<HinduFestival>,
    val tithiNumber: Int = 1,
    val pakshaHi: String = "",
    val pakshaEn: String = "",
    val nakshatraNumber: Int = 1,
    val nakshatraHi: String = "",
    val nakshatraEn: String = "",
    val yogaNumber: Int = 1,
    val yogaHi: String = "",
    val yogaEn: String = "",
    val karanaNumber: Int = 1,
    val karanaHi: String = "",
    val karanaEn: String = "",
    val varaHi: String = "",
    val varaEn: String = "",
    val masaIndex: Int = 0,
    val masaHi: String = "",
    val masaEn: String = "",
    val isAdhikaMasa: Boolean = false,
    val vikramSamvat: Int = 2083,
    val shakaSamvat: Int = 1948,
    val sunriseFormatted: String = "—",
    val sunsetFormatted: String = "—",
    val moonriseFormatted: String = "—",
    val moonsetFormatted: String = "—",
    val eraRuleMode: EraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
    val confidence: CalculationConfidence = CalculationConfidence.HIGH_VERIFIED,
    val deltaTSeconds: Double = 69.0,
    val validationPassed: Boolean = true
)

data class YearValidationReport(
    val year: Int,
    val daysValidated: Int,
    val expectedDays: Int,
    val ekadashiCount: Int,
    val pradoshCount: Int,
    val purnimaCount: Int,
    val amavasyaCount: Int,
    val festivalCount: Int,
    val eraRuleMode: EraRuleMode,
    val confidence: CalculationConfidence,
    val passed: Boolean,
    val issues: List<String> = emptyList()
)

data class CalendarPipelineStatus(
    val verifiedCoreYearsCached: Int = 0,
    val totalYearsCached: Int = 0,
    val totalDaysCached: Int = 0,
    val totalFestivalsCached: Int = 0,
    val isRunningPipeline: Boolean = false,
    val progressFraction: Float = 0f,
    val activePhaseLabel: String = "",
    val lastValidationPassed: Boolean = true,
    val lastValidatedSummary: String = ""
)
