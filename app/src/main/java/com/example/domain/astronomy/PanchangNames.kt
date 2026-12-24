package com.example.domain.astronomy

import com.example.domain.model.LocalizedText

object PanchangNames {

    val varas = listOf(
        LocalizedText("रविवार", "Sunday"),
        LocalizedText("सोमवार", "Monday"),
        LocalizedText("मंगलवार", "Tuesday"),
        LocalizedText("बुधवार", "Wednesday"),
        LocalizedText("गुरुवार", "Thursday"),
        LocalizedText("शुक्रवार", "Friday"),
        LocalizedText("शनिवार", "Saturday")
    )

    val tithisBase = listOf(
        LocalizedText("प्रतिपदा", "Pratipada"),
        LocalizedText("द्वितीया", "Dwitiya"),
        LocalizedText("तृतीया", "Tritiya"),
        LocalizedText("चतुर्थी", "Chaturthi"),
        LocalizedText("पंचमी", "Panchami"),
        LocalizedText("षष्ठी", "Shashthi"),
        LocalizedText("सप्तमी", "Saptami"),
        LocalizedText("अष्टमी", "Ashtami"),
        LocalizedText("नवमी", "Navami"),
        LocalizedText("दशमी", "Dashami"),
        LocalizedText("एकादशी", "Ekadashi"),
        LocalizedText("द्वादशी", "Dwadashi"),
        LocalizedText("त्रयोदशी", "Trayodashi"),
        LocalizedText("चतुर्दशी", "Chaturdashi")
    )

    val purnima = LocalizedText("पूर्णिमा", "Purnima")
    val amavasya = LocalizedText("अमावस्या", "Amavasya")
    val shuklaPaksha = LocalizedText("शुक्ल पक्ष", "Shukla Paksha")
    val krishnaPaksha = LocalizedText("कृष्ण पक्ष", "Krishna Paksha")

    fun tithiName(number1To30: Int): LocalizedText {
        val idx = ((number1To30 - 1) % 30)
        return when {
            idx == 14 -> purnima
            idx == 29 -> amavasya
            idx < 14 -> tithisBase[idx]
            else -> tithisBase[idx - 15]
        }
    }

    val nakshatras = listOf(
        LocalizedText("अश्विनी", "Ashwini"),
        LocalizedText("भरणी", "Bharani"),
        LocalizedText("कृत्तिका", "Krittika"),
        LocalizedText("रोहिणी", "Rohini"),
        LocalizedText("मृगशिरा", "Mrigashira"),
        LocalizedText("आर्द्रा", "Ardra"),
        LocalizedText("पुनर्वसु", "Punarvasu"),
        LocalizedText("पुष्य", "Pushya"),
        LocalizedText("आश्लेषा", "Ashlesha"),
        LocalizedText("मघा", "Magha"),
        LocalizedText("पूर्वाफाल्गुनी", "Purva Phalguni"),
        LocalizedText("उत्तराफाल्गुनी", "Uttara Phalguni"),
        LocalizedText("हस्त", "Hasta"),
        LocalizedText("चित्रा", "Chitra"),
        LocalizedText("स्वाति", "Swati"),
        LocalizedText("विशाखा", "Vishakha"),
        LocalizedText("अनुराधा", "Anuradha"),
        LocalizedText("ज्येष्ठा", "Jyeshtha"),
        LocalizedText("मूल", "Mula"),
        LocalizedText("पूर्वाषाढ़ा", "Purva Ashadha"),
        LocalizedText("उत्तराषाढ़ा", "Uttara Ashadha"),
        LocalizedText("श्रवण", "Shravana"),
        LocalizedText("धनिष्ठा", "Dhanishta"),
        LocalizedText("शतभिषा", "Shatabhisha"),
        LocalizedText("पूर्वाभाद्रपद", "Purva Bhadrapada"),
        LocalizedText("उत्तराभाद्रपद", "Uttara Bhadrapada"),
        LocalizedText("रेवती", "Revati")
    )

    val nakshatraLords = listOf(
        LocalizedText("केतु", "Ketu"),
        LocalizedText("शुक्र", "Venus"),
        LocalizedText("सूर्य", "Sun"),
        LocalizedText("चन्द्र", "Moon"),
        LocalizedText("मंगल", "Mars"),
        LocalizedText("राहु", "Rahu"),
        LocalizedText("गुरु", "Jupiter"),
        LocalizedText("शनि", "Saturn"),
        LocalizedText("बुध", "Mercury")
    )

    fun nakshatraLord(nakshatra1To27: Int): LocalizedText =
        nakshatraLords[(nakshatra1To27 - 1) % 9]

    val yogas = listOf(
        LocalizedText("विष्कुम्भ", "Vishkumbha"),
        LocalizedText("प्रीति", "Priti"),
        LocalizedText("आयुष्मान्", "Ayushman"),
        LocalizedText("सौभाग्य", "Saubhagya"),
        LocalizedText("शोभन", "Shobhana"),
        LocalizedText("अतिगण्ड", "Atiganda"),
        LocalizedText("सुकर्मा", "Sukarma"),
        LocalizedText("धृति", "Dhriti"),
        LocalizedText("शूल", "Shula"),
        LocalizedText("गण्ड", "Ganda"),
        LocalizedText("वृद्धि", "Vriddhi"),
        LocalizedText("ध्रुव", "Dhruva"),
        LocalizedText("व्याघात", "Vyaghata"),
        LocalizedText("हर्षण", "Harshana"),
        LocalizedText("वज्र", "Vajra"),
        LocalizedText("सिद्धि", "Siddhi"),
        LocalizedText("व्यतीपात", "Vyatipata"),
        LocalizedText("वरीयान्", "Variyan"),
        LocalizedText("परिघ", "Parigha"),
        LocalizedText("शिव", "Shiva"),
        LocalizedText("सिद्ध", "Siddha"),
        LocalizedText("साध्य", "Sadhya"),
        LocalizedText("शुभ", "Shubha"),
        LocalizedText("शुक्ल", "Shukla"),
        LocalizedText("ब्रह्म", "Brahma"),
        LocalizedText("ऐन्द्र", "Indra"),
        LocalizedText("वैधृति", "Vaidhriti")
    )

    private val movableKaranas = listOf(
        LocalizedText("बव", "Bava"),
        LocalizedText("बालव", "Balava"),
        LocalizedText("कौलव", "Kaulava"),
        LocalizedText("तैतिल", "Taitila"),
        LocalizedText("गर", "Gara"),
        LocalizedText("वणिज", "Vanija"),
        LocalizedText("विष्टि (भद्रा)", "Vishti (Bhadra)")
    )

    private val fixedKaranas = mapOf(
        1 to LocalizedText("किंस्तुघ्न", "Kimstughna"),
        58 to LocalizedText("शकुनि", "Shakuni"),
        59 to LocalizedText("चतुष्पद", "Chatushpada"),
        60 to LocalizedText("नाग", "Naga")
    )

    fun karanaName(karana1To60: Int): LocalizedText {
        return fixedKaranas[karana1To60] ?: movableKaranas[(karana1To60 - 2).mod(7)]
    }

    val rashis = listOf(
        LocalizedText("मेष", "Mesha (Aries)"),
        LocalizedText("वृषभ", "Vrishabha (Taurus)"),
        LocalizedText("मिथुन", "Mithuna (Gemini)"),
        LocalizedText("कर्क", "Karka (Cancer)"),
        LocalizedText("सिंह", "Simha (Leo)"),
        LocalizedText("कन्या", "Kanya (Virgo)"),
        LocalizedText("तुला", "Tula (Libra)"),
        LocalizedText("वृश्चिक", "Vrishchika (Scorpio)"),
        LocalizedText("धनु", "Dhanu (Sagittarius)"),
        LocalizedText("मकर", "Makara (Capricorn)"),
        LocalizedText("कुम्भ", "Kumbha (Aquarius)"),
        LocalizedText("मीन", "Meena (Pisces)")
    )

    val rashiShortEn = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
        "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena"
    )

    val masas = listOf(
        LocalizedText("चैत्र", "Chaitra"),
        LocalizedText("वैशाख", "Vaishakha"),
        LocalizedText("ज्येष्ठ", "Jyeshtha"),
        LocalizedText("आषाढ़", "Ashadha"),
        LocalizedText("श्रावण", "Shravana"),
        LocalizedText("भाद्रपद", "Bhadrapada"),
        LocalizedText("आश्विन", "Ashwin"),
        LocalizedText("कार्तिक", "Kartika"),
        LocalizedText("मार्गशीर्ष", "Margashirsha"),
        LocalizedText("पौष", "Pausha"),
        LocalizedText("माघ", "Magha"),
        LocalizedText("फाल्गुन", "Phalguna")
    )

    val ritus = listOf(
        LocalizedText("वसंत ऋतु", "Vasanta (Spring)"),
        LocalizedText("ग्रीष्म ऋतु", "Grishma (Summer)"),
        LocalizedText("वर्षा ऋतु", "Varsha (Monsoon)"),
        LocalizedText("शरद ऋतु", "Sharad (Autumn)"),
        LocalizedText("हेमंत ऋतु", "Hemanta (Pre-Winter)"),
        LocalizedText("शिशिर ऋतु", "Shishira (Winter)")
    )

    val samvatsaras = listOf(
        "प्रभव", "विभव", "शुक्ल", "प्रमोद", "प्रजापति", "अंगिरा", "श्रीमुख", "भाव", "युवा", "धाता",
        "ईश्वर", "बहुधान्य", "प्रमाथी", "विक्रम", "वृष", "चित्रभानु", "सुभानु", "तारण", "पार्थिव", "व्यय",
        "सर्वजित्", "सर्वधारी", "विरोधी", "विकृति", "खर", "नन्दन", "विजय", "जय", "मन्मथ", "दुर्मुख",
        "हेमलम्बी", "विलम्बी", "विकारी", "शार्वरी", "प्लव", "शुभकृत्", "शोभकृत्", "क्रोधी", "विश्वावसु", "पराभव",
        "प्लवंग", "कीलक", "सौम्य", "साधारण", "विरोधकृत्", "परिधावी", "प्रमादी", "आनन्द", "राक्षस", "नल",
        "पिंगल", "कालयुक्त", "सिद्धार्थी", "रौद्र", "दुर्मति", "दुन्दुभि", "रुधिरोद्गारी", "रक्ताक्षी", "क्रोधन", "क्षय"
    )

    val samvatsarasEn = listOf(
        "Prabhava", "Vibhava", "Shukla", "Pramoda", "Prajapati", "Angira", "Shrimukha", "Bhava", "Yuva", "Dhata",
        "Ishvara", "Bahudhanya", "Pramathi", "Vikrama", "Vrisha", "Chitrabhanu", "Subhanu", "Tarana", "Parthiva", "Vyaya",
        "Sarvajit", "Sarvadhari", "Virodhi", "Vikriti", "Khara", "Nandana", "Vijaya", "Jaya", "Manmatha", "Durmukha",
        "Hemalambi", "Vilambi", "Vikari", "Sharvari", "Plava", "Shubhakrit", "Shobhakrit", "Krodhi", "Vishvavasu", "Parabhava",
        "Plavanga", "Kilaka", "Saumya", "Sadharana", "Virodhakrit", "Paridhavi", "Pramadi", "Ananda", "Rakshasa", "Nala",
        "Pingala", "Kalayukta", "Siddharthi", "Raudra", "Durmati", "Dundubhi", "Rudhirodgari", "Raktakshi", "Krodhana", "Kshaya"
    )

    val monthNamesHi = listOf(
        "जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )

    val monthNamesEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
}
