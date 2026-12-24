package com.example.domain.model

enum class MuhuratType(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String
) {
    MARRIAGE("marriage", "विवाह मुहूर्त", "Marriage Muhurat", "शुभ लग्न व नक्षत्र योग", "Auspicious Vivah Yoga"),
    GRIHA_PRAVESH("griha_pravesh", "गृह प्रवेश", "Griha Pravesh", "वास्तु व स्थिर नक्षत्र", "Home Entry & Vastu"),
    NAMKARAN("namkaran", "नामकरण संस्कार", "Namkaran", "नवजात नामकरण शुभ योग", "Naming Ceremony"),
    MUNDAN("mundan", "मुंडन / चूड़ाकर्म", "Mundan", "केश छेदन शुभ नक्षत्र", "First Haircut Ritual"),
    VEHICLE_PURCHASE("vehicle", "वाहन क्रय", "Vehicle Purchase", "चर व क्षिप्र नक्षत्र योग", "Vehicle Buying Muhurat"),
    BUSINESS_OPENING("business", "व्यापार / प्रतिष्ठान आरंभ", "Business Opening", "सिद्धि व लाभ शुभ योग", "Shop & Venture Opening");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HI) titleHi else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.HI) subtitleHi else subtitleEn
}

data class MuhuratWindow(
    val isoDate: String,
    val type: MuhuratType,
    val timeWindowFormatted: String,
    val weekday: LocalizedText,
    val tithiName: LocalizedText,
    val nakshatraName: LocalizedText,
    val yogaName: LocalizedText,
    val qualityScore: Int, // out of 100
    val panchangFactors: LocalizedText,
    val regionalVariationNote: LocalizedText
)
