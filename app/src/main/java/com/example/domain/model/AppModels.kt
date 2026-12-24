package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String) {
    HI("hi"),
    EN("en")
}

@Serializable
enum class RegionalTradition(val labelHi: String, val labelEn: String) {
    BIHAR("बिहार पंचांग", "Bihar Panchang"),
    MAITHIL("मैथिल पंचांग", "Maithil Panchang"),
    TIRHUT("तिरहुत पंचांग", "Tirhut Panchang");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
enum class PanchangMethod(val labelHi: String, val labelEn: String) {
    DRIK_GANITA("दृक् गणित (Drik Ganita)", "Drik Ganita (Observational)")
}

@Serializable
enum class AyanamshaMode(val labelHi: String, val labelEn: String) {
    LAHIRI("लाहिड़ी चित्रापक्ष (Lahiri)", "Lahiri Chitrapaksha")
}

@Serializable
enum class AnimationMode(val labelHi: String, val labelEn: String) {
    FULL("पूर्ण एनीमेशन", "Full Animations"),
    REDUCED("सीमित गति", "Reduced Motion"),
    DISABLED("एनीमेशन बंद", "Disable Animations");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
enum class AppThemeMode(val labelHi: String, val labelEn: String) {
    LIGHT("दिव्य उजाला (Light)", "Saffron Light"),
    DARK("रात्रि थीम (Dark)", "Divine Dark"),
    SYSTEM("सिस्टम अनुसार", "System");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
data class LocalizedText(
    val hi: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.HI) hi else en
}

@Serializable
data class LocationCity(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val stateHi: String,
    val stateEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = "Asia/Kolkata",
    val isCustomGps: Boolean = false
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.HI) "$nameHi, $stateHi" else "$nameEn, $stateEn"

    fun shortName(lang: AppLanguage): String =
        if (lang == AppLanguage.HI) nameHi else nameEn
}

object PresetLocations {
    val MOTIHARI = LocationCity(
        id = "motihari",
        nameHi = "मोतिहारी (पूर्वी चंपारण)",
        nameEn = "Motihari (East Champaran)",
        stateHi = "बिहार, भारत",
        stateEn = "Bihar, India",
        latitude = 26.6486,
        longitude = 84.9189,
        timeZoneId = "Asia/Kolkata"
    )

    val ALL = listOf(
        MOTIHARI,
        LocationCity(
            id = "darbhanga",
            nameHi = "दरभंगा (मिथिला)",
            nameEn = "Darbhanga (Mithila)",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 26.1542,
            longitude = 85.8918
        ),
        LocationCity(
            id = "muzaffarpur",
            nameHi = "मुजफ्फरपुर (तिरहुत)",
            nameEn = "Muzaffarpur (Tirhut)",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 26.1209,
            longitude = 85.3647
        ),
        LocationCity(
            id = "patna",
            nameHi = "पटना",
            nameEn = "Patna",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 25.5941,
            longitude = 85.1376
        ),
        LocationCity(
            id = "sitamarhi",
            nameHi = "सीतामढ़ी",
            nameEn = "Sitamarhi",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 26.5887,
            longitude = 85.5013
        ),
        LocationCity(
            id = "bettiah",
            nameHi = "बेतिया (पश्चिमी चंपारण)",
            nameEn = "Bettiah (West Champaran)",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 26.8024,
            longitude = 84.5162
        ),
        LocationCity(
            id = "gaya",
            nameHi = "गया जी",
            nameEn = "Gaya",
            stateHi = "बिहार, भारत",
            stateEn = "Bihar, India",
            latitude = 24.7914,
            longitude = 85.0002
        ),
        LocationCity(
            id = "varanasi",
            nameHi = "वाराणसी (काशी)",
            nameEn = "Varanasi (Kashi)",
            stateHi = "उत्तर प्रदेश, भारत",
            stateEn = "Uttar Pradesh, India",
            latitude = 25.3176,
            longitude = 82.9739
        ),
        LocationCity(
            id = "ayodhya",
            nameHi = "अयोध्या धाम",
            nameEn = "Ayodhya",
            stateHi = "उत्तर प्रदेश, भारत",
            stateEn = "Uttar Pradesh, India",
            latitude = 26.7922,
            longitude = 82.1998
        ),
        LocationCity(
            id = "delhi",
            nameHi = "नई दिल्ली",
            nameEn = "New Delhi",
            stateHi = "दिल्ली, भारत",
            stateEn = "Delhi, India",
            latitude = 28.6139,
            longitude = 77.2090
        ),
        LocationCity(
            id = "mumbai",
            nameHi = "मुंबई",
            nameEn = "Mumbai",
            stateHi = "महाराष्ट्र, भारत",
            stateEn = "Maharashtra, India",
            latitude = 19.0760,
            longitude = 72.8777
        ),
        LocationCity(
            id = "kolkata",
            nameHi = "कोलकाता",
            nameEn = "Kolkata",
            stateHi = "पश्चिम बंगाल, भारत",
            stateEn = "West Bengal, India",
            latitude = 22.5726,
            longitude = 88.3639
        ),
        LocationCity(
            id = "bengaluru",
            nameHi = "बेंगलुरु",
            nameEn = "Bengaluru",
            stateHi = "कर्नाटक, भारत",
            stateEn = "Karnataka, India",
            latitude = 12.9716,
            longitude = 77.5946
        )
    )
}

@Serializable
data class UserPreferences(
    val language: AppLanguage = AppLanguage.HI,
    val location: LocationCity = PresetLocations.MOTIHARI,
    val tradition: RegionalTradition = RegionalTradition.BIHAR,
    val panchangMethod: PanchangMethod = PanchangMethod.DRIK_GANITA,
    val ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
    val dailyPanchangNotifEnabled: Boolean = true,
    val ekadashiNotifEnabled: Boolean = true,
    val pradoshNotifEnabled: Boolean = true,
    val festivalNotifEnabled: Boolean = true,
    val bbhagtiVideoNotifEnabled: Boolean = true,
    val dailyNotifHour: Int = 6,
    val dailyNotifMinute: Int = 0,
    val animationMode: AnimationMode = AnimationMode.FULL,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT
)
