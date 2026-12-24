package com.example.domain.calendar

import com.example.domain.astronomy.AstronomicalEngine
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.model.*
import kotlin.math.floor

/**
 * Generates Hindu Calendar data across 1 January 1000 AD – 31 December 3000 AD (2,001 years)
 * from AstronomicalEngine (Drik Ganita & Lahiri Ayanamsha) with:
 * - Separate Historical (1000–1899 AD), Verified Core (1900–2100 AD), and Future (2101–3000 AD) rules
 * - Adhika Masa awareness (suppressing regular annual festivals during intercalary months)
 * - Bihar, Maithil, and Tirhut regional traditions
 * - Explicit calculation confidence & calculated-result disclaimers where observance is uncertain
 */
class HinduCalendarEngine(
    private val engine: AstronomicalEngine
) {

    fun generateMonthCalendar(
        year: Int,
        month: Int,
        location: LocationCity,
        tradition: RegionalTradition,
        includeMoonRiseSet: Boolean = true
    ): Pair<List<CalendarDaySummary>, List<HinduFestival>> {
        val (cy, cm, _) = DateTimeUtil.clampDate(year, month, 1)
        val daysInMonth = DateTimeUtil.daysInMonth(cy, cm)
        val summaries = ArrayList<CalendarDaySummary>(daysInMonth)
        val monthFestivals = mutableListOf<HinduFestival>()
        val ruleMode = EraRuleMode.forYear(cy)

        for (day in 1..daysInMonth) {
            val baseDay = engine.calculateCalendarDaySnapshot(
                year = cy,
                month = cm,
                day = day,
                location = location,
                tradition = tradition,
                includeMoonRiseSet = includeMoonRiseSet
            )

            val dayFestivals = when (ruleMode) {
                EraRuleMode.HISTORICAL_ASTRONOMICAL -> detectHistoricalAstronomicalEvents(
                    year = cy,
                    month = cm,
                    day = day,
                    summary = baseDay,
                    location = location
                )
                EraRuleMode.VERIFIED_CORE_1900_2100 -> detectVerifiedModernEvents(
                    year = cy,
                    month = cm,
                    day = day,
                    summary = baseDay,
                    location = location,
                    tradition = tradition
                )
                EraRuleMode.FUTURE_EXTRAPOLATED -> detectFutureProjectedEvents(
                    year = cy,
                    month = cm,
                    day = day,
                    summary = baseDay,
                    location = location
                )
            }

            monthFestivals.addAll(dayFestivals)
            summaries.add(baseDay.copy(festivals = dayFestivals))
        }
        return summaries to monthFestivals
    }

    fun generateYearCalendar(
        year: Int,
        location: LocationCity,
        tradition: RegionalTradition,
        includeMoonRiseSet: Boolean = false
    ): Pair<List<CalendarDaySummary>, List<HinduFestival>> {
        val cy = DateTimeUtil.clampYear(year)
        val allDays = ArrayList<CalendarDaySummary>(DateTimeUtil.daysInYear(cy))
        val allFestivals = mutableListOf<HinduFestival>()
        for (m in 1..12) {
            val (days, fests) = generateMonthCalendar(cy, m, location, tradition, includeMoonRiseSet)
            allDays.addAll(days)
            allFestivals.addAll(fests)
        }
        return allDays to allFestivals
    }

    fun generateYearFestivals(
        year: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): List<HinduFestival> = generateYearCalendar(year, location, tradition, includeMoonRiseSet = false).second

    /**
     * Rule Set 1: Historical Era (1000–1899 AD)
     * Computes only astronomical lunar/solar events (Ekadashi, Pradosh, Purnima, Amavasya, Solar Sankranti)
     * without fabricating uncertain historical regional festival decrees.
     */
    private fun detectHistoricalAstronomicalEvents(
        year: Int,
        month: Int,
        day: Int,
        summary: CalendarDaySummary,
        location: LocationCity
    ): List<HinduFestival> {
        val confidence = DrikGanitaEngine.confidenceForYear(year, isRegionDependentEvent = true)
        val disclaimerHi = "ऐतिहासिक खगोलीय गणना (${year} ई.): यह तिथि आधुनिक दृक् गणित एवं ΔT प्रक्षेपण से परिकलित है। ऐतिहासिक काल में सूर्य-सिद्धांत व स्थानीय पंचांग परंपरा के कारण वास्तविक ऐतिहासिक पालन में अंतर संभव था।"
        val disclaimerEn = "Calculated Astronomical Result (${year} AD): Derived via Drik Ganita & ΔT reconstruction. Historical Surya Siddhanta or regional calendar observances were not standardized and are not fabricated."

        return buildCoreAstronomicalMarkers(
            year = year,
            month = month,
            day = day,
            summary = summary,
            location = location,
            eraRuleMode = EraRuleMode.HISTORICAL_ASTRONOMICAL,
            confidence = confidence,
            isCalculatedProjection = true,
            noteHi = disclaimerHi,
            noteEn = disclaimerEn
        )
    }

    /**
     * Rule Set 3: Future Era (2101–3000 AD)
     * Computes pure astronomical alignments & marks every date explicitly as a calculated projection
     * with ΔT and future observance uncertainty—never fabricating guaranteed future festival dates.
     */
    private fun detectFutureProjectedEvents(
        year: Int,
        month: Int,
        day: Int,
        summary: CalendarDaySummary,
        location: LocationCity
    ): List<HinduFestival> {
        val confidence = DrikGanitaEngine.confidenceForYear(year, isRegionDependentEvent = true)
        val disclaimerHi = "भविष्य खगोलीय प्रक्षेपण (${year} ई.): यह दिनांक दृक् गणित व ΔT मॉडल से परिकलित खगोलीय परिणाम है। दीर्घकालिक ΔT अनिश्चितता व भावी धर्मसभा/पंचांग निर्णय के कारण वास्तविक पर्व-तिथि भिन्न हो सकती है।"
        val disclaimerEn = "Calculated Astronomical Projection (${year} AD): Computed from Drik Ganita & extrapolated ΔT. Long-term Earth rotation drift (ΔT) and future regional observance rules remain uncertain."

        return buildCoreAstronomicalMarkers(
            year = year,
            month = month,
            day = day,
            summary = summary,
            location = location,
            eraRuleMode = EraRuleMode.FUTURE_EXTRAPOLATED,
            confidence = confidence,
            isCalculatedProjection = true,
            noteHi = disclaimerHi,
            noteEn = disclaimerEn
        )
    }

    /**
     * Rule Set 2: Verified Modern Era (1900–2100 AD)
     * Full Bihar / Maithil / Tirhut regional calendar rules, Adhika Masa gating, and verified vrat/festival matching.
     */
    private fun detectVerifiedModernEvents(
        year: Int,
        month: Int,
        day: Int,
        summary: CalendarDaySummary,
        location: LocationCity,
        tradition: RegionalTradition
    ): List<HinduFestival> {
        val list = mutableListOf<HinduFestival>()
        val baseConfidence = CalculationConfidence.HIGH_VERIFIED
        val regionalConfidence = CalculationConfidence.MEDIUM_CALCULATED

        // Core astronomical events (Sankranti, Ekadashi, Pradosh, Purnima, Amavasya)
        list.addAll(
            buildCoreAstronomicalMarkers(
                year = year,
                month = month,
                day = day,
                summary = summary,
                location = location,
                eraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
                confidence = baseConfidence,
                isCalculatedProjection = false,
                noteHi = "उदया तिथि एवं दृक् गणित (1900–2100 सत्यापित रेंज) आधारित; स्मार्त/वैष्णव या क्षेत्रीय परंपरा में 1 दिन का अंतर संभव।",
                noteEn = "Verified 1900–2100 Drik Ganita calculation; regional Bihar/Maithil/Tirhut or Smarta/Vaishnava conventions may vary by 1 day."
            )
        )

        // Regional & Major Tithi Festivals (only in non-Adhika regular lunar months)
        if (!summary.isAdhikaMasa) {
            matchMajorAndBiharFestivals(
                summary = summary,
                month = month,
                day = day,
                tradition = tradition,
                confidence = regionalConfidence
            )?.let { list.addAll(it) }
        }

        return list
    }

    private fun buildCoreAstronomicalMarkers(
        year: Int,
        month: Int,
        day: Int,
        summary: CalendarDaySummary,
        location: LocationCity,
        eraRuleMode: EraRuleMode,
        confidence: CalculationConfidence,
        isCalculatedProjection: Boolean,
        noteHi: String,
        noteEn: String
    ): List<HinduFestival> {
        val list = mutableListOf<HinduFestival>()
        val iso = summary.isoDate
        val masaEn = summary.masaEn.removePrefix("Adhika ").trim()
        val masaHi = summary.masaHi

        // Solar Sankranti checks (Makara & Mesha)
        if (engine is DrikGanitaEngine) {
            val (sunrise, _) = engine.calculateSunriseSunsetMillis(
                year, month, day, location.latitude, location.longitude, location.timeZoneId
            )
            val prevRise = sunrise - 86_400_000L
            val sunRashiToday = floor(
                DrikGanitaEngine.norm360(
                    engine.sunTropicalLongitude(engine.julianDayTTFromEpochMillis(sunrise)) -
                        engine.lahiriAyanamshaDeg(sunrise)
                ) / 30.0
            ).toInt()
            val sunRashiYesterday = floor(
                DrikGanitaEngine.norm360(
                    engine.sunTropicalLongitude(engine.julianDayTTFromEpochMillis(prevRise)) -
                        engine.lahiriAyanamshaDeg(prevRise)
                ) / 30.0
            ).toInt()

            if (sunRashiYesterday == 8 && sunRashiToday == 9) {
                list.add(
                    HinduFestival(
                        id = "makar_sankranti_$iso",
                        isoDate = iso,
                        month = month,
                        dayOfMonth = day,
                        title = LocalizedText("मकर संक्रांति / उत्तरायण आरंभ", "Makar Sankranti (Calculated Solar Ingress)"),
                        category = FestivalCategory.MAJOR_FESTIVAL,
                        tithiSummary = LocalizedText("सूर्य मकर राशि प्रवेश • $masaHi", "Sun enters Makara • ${summary.masaEn}"),
                        description = LocalizedText(
                            "सूर्य का धनु से मकर राशि में प्रवेश (उत्तरायण आरंभ)। बिहार एवं मिथिला में तिल, गुड़, दही-चूड़ा और खिचड़ी का विशेष महत्व है।",
                            "Solar ingress into sidereal Capricorn (Uttarayana), marked across Bihar & Mithila with Til, Dahi-Chura and Khichdi."
                        ),
                        vratKatha = LocalizedText(
                            "मकर संक्रांति पर सूर्य देव उत्तरायण होते हैं और स्नान-तिल दान से विशेष पुण्य प्राप्त होता है।",
                            "Marks Surya's northward transition (Uttarayana), celebrated with holy bath and sesame charity."
                        ),
                        pujaVidhi = LocalizedText(
                            "प्रातः स्नान कर सूर्य को तांबे के लोटे से जल व तिल अर्पित करें तथा खिचड़ी-तिल दान करें।",
                            "Offer morning Arghya with water and sesame seeds to Surya and donate til and khichdi."
                        ),
                        isRegionDependent = true,
                        regionalVariationNote = LocalizedText(noteHi, noteEn),
                        eraRuleMode = eraRuleMode,
                        confidence = if (isCalculatedProjection) confidence else CalculationConfidence.MEDIUM_CALCULATED,
                        isCalculatedProjection = isCalculatedProjection
                    )
                )
            }

            if (sunRashiYesterday == 11 && sunRashiToday == 0) {
                list.add(
                    HinduFestival(
                        id = "jur_sital_$iso",
                        isoDate = iso,
                        month = month,
                        dayOfMonth = day,
                        title = LocalizedText("मेष संक्रांति / जुड़ शीतल (सतुआनी)", "Mesha Sankranti / Jur Sital (Calculated)"),
                        category = FestivalCategory.MAITHIL_TIRHUT,
                        tithiSummary = LocalizedText("मेष संक्रांति • $masaHi", "Mesha Sankranti • ${summary.masaEn}"),
                        description = LocalizedText(
                            "सूर्य का मीन से मेष राशि में प्रवेश — मिथिला व तिरहुत का पारंपरिक सौर नववर्ष और सतुआनी-जुड़ शीतल।",
                            "Sidereal solar ingress into Aries — observed in Maithil & Tirhut traditions as Satuani & Jur Sital."
                        ),
                        vratKatha = LocalizedText(
                            "ग्रीष्म के आगमन पर प्रकृति, वृक्षों और परिवार में शीतलता व आरोग्य की कामना का लोकपर्व।",
                            "Mithila solar New Year invoking coolness, health, and harmonious harvest."
                        ),
                        pujaVidhi = LocalizedText(
                            "प्रातः शीतल जल से आशीर्वाद, सत्तू-गुड़ का नैवेद्य व जलदान किया जाता है।",
                            "Blessings with cool dawn water and offerings of sattu and jaggery."
                        ),
                        isRegionDependent = true,
                        regionalVariationNote = LocalizedText(noteHi, noteEn),
                        appliesToTraditions = setOf(RegionalTradition.BIHAR, RegionalTradition.MAITHIL, RegionalTradition.TIRHUT),
                        eraRuleMode = eraRuleMode,
                        confidence = if (isCalculatedProjection) confidence else CalculationConfidence.MEDIUM_CALCULATED,
                        isCalculatedProjection = isCalculatedProjection
                    )
                )
            }
        }

        // Ekadashi
        if (summary.isEkadashi) {
            val ekaTitle = ekadashiName(masaEn, summary.isShukla, summary.isAdhikaMasa)
            list.add(
                HinduFestival(
                    id = "ekadashi_$iso",
                    isoDate = iso,
                    month = month,
                    dayOfMonth = day,
                    title = ekaTitle,
                    category = FestivalCategory.EKADASHI,
                    tithiSummary = LocalizedText("$masaHi ${summary.pakshaHi} एकादशी", "${summary.masaEn} ${summary.pakshaEn} Ekadashi"),
                    description = LocalizedText(
                        "भगवान श्रीविष्णु को समर्पित पावन एकादशी व्रत (उदया तिथि गणना)।",
                        "Sacred Ekadashi fast dedicated to Lord Vishnu (Udaya Tithi calculation)."
                    ),
                    vratKatha = LocalizedText(
                        "पद्म पुराण के अनुसार एकादशी व्रत से पापों का क्षय और मोक्ष की प्राप्ति होती है।",
                        "According to Padma Purana, Ekadashi observance purifies the mind and grants spiritual merit."
                    ),
                    pujaVidhi = LocalizedText(
                        "प्रातः संकल्प लेकर भगवान विष्णु को तुलसी दल, पीले पुष्प व फल अर्पित करें; द्वादशी को पारण करें।",
                        "Take morning sankalpa, offer Tulasi leaves to Lord Vishnu, and break fast on Dwadashi."
                    ),
                    isRegionDependent = true,
                    regionalVariationNote = LocalizedText(noteHi, noteEn),
                    eraRuleMode = eraRuleMode,
                    confidence = confidence,
                    isCalculatedProjection = isCalculatedProjection
                )
            )
        }

        // Pradosh Vrat (Sunset Trayodashi)
        if (summary.isPradosh) {
            val dow = DateTimeUtil.dayOfWeekSundayZero(year, month, day, location.timeZoneId)
            val prefixHi = listOf("रवि", "सोम", "भौम", "बुध", "गुरु", "शुक्र", "शनि")[dow]
            val prefixEn = listOf("Ravi", "Soma", "Bhauma", "Budha", "Guru", "Shukra", "Shani")[dow]
            list.add(
                HinduFestival(
                    id = "pradosh_$iso",
                    isoDate = iso,
                    month = month,
                    dayOfMonth = day,
                    title = LocalizedText("$prefixHi प्रदोष व्रत", "$prefixEn Pradosh Vrat"),
                    category = FestivalCategory.PRADOSH,
                    tithiSummary = LocalizedText("$masaHi ${summary.pakshaHi} त्रयोदशी (प्रदोष व्यापिनी)", "${summary.masaEn} ${summary.pakshaEn} Trayodashi (Sunset)"),
                    description = LocalizedText(
                        "सूर्यास्त के पश्चात प्रदोष काल में भगवान शिव एवं माता पार्वती की आराधना का व्रत।",
                        "Evening twilight fast dedicated to Lord Shiva and Goddess Parvati."
                    ),
                    vratKatha = LocalizedText(
                        "स्कंद पुराण के अनुसार प्रदोष काल में भगवान शिव कैलाश पर आनंद तांडव करते हैं।",
                        "Skanda Purana describes Pradosh Kaal as the sacred twilight hour of Shiva's grace."
                    ),
                    pujaVidhi = LocalizedText(
                        "सूर्यास्त के समय स्नान कर शिवलिंग पर बेलपत्र, जल, कच्चा दूध व शमी पत्र अर्पित करें।",
                        "Worship Shiva Lingam during twilight with Belpatra, water, raw milk, and Shami leaves."
                    ),
                    isRegionDependent = isCalculatedProjection,
                    regionalVariationNote = if (isCalculatedProjection) LocalizedText(noteHi, noteEn) else null,
                    eraRuleMode = eraRuleMode,
                    confidence = if (isCalculatedProjection) confidence else CalculationConfidence.HIGH_VERIFIED,
                    isCalculatedProjection = isCalculatedProjection
                )
            )
        }

        // Purnima
        if (summary.isPurnima) {
            val purnimaLabel = if (!isCalculatedProjection && !summary.isAdhikaMasa) {
                when (masaEn) {
                    "Ashadha" -> LocalizedText("गुरु पूर्णिमा / आषाढ़ पूर्णिमा", "Guru Purnima / Ashadha Purnima")
                    "Shravana" -> LocalizedText("रक्षाबंधन / श्रावणी पूर्णिमा", "Raksha Bandhan / Shravana Purnima")
                    "Kartika" -> LocalizedText("कार्तिक पूर्णिमा / देव दीपावली", "Kartika Purnima / Dev Deepawali")
                    "Phalguna" -> LocalizedText("होलिका दहन / फाल्गुन पूर्णिमा", "Holika Dahan / Phalguna Purnima")
                    "Vaishakha" -> LocalizedText("बुद्ध पूर्णिमा / वैशाख पूर्णिमा", "Buddha Purnima / Vaishakha Purnima")
                    else -> LocalizedText("$masaHi पूर्णिमा", "${summary.masaEn} Purnima")
                }
            } else {
                LocalizedText("$masaHi पूर्णिमा", "${summary.masaEn} Purnima (Calculated)")
            }
            list.add(
                HinduFestival(
                    id = "purnima_$iso",
                    isoDate = iso,
                    month = month,
                    dayOfMonth = day,
                    title = purnimaLabel,
                    category = if (!isCalculatedProjection && !summary.isAdhikaMasa && masaEn in listOf("Ashadha", "Shravana", "Kartika", "Phalguna")) {
                        FestivalCategory.MAJOR_FESTIVAL
                    } else {
                        FestivalCategory.PURNIMA_AMAVASYA
                    },
                    tithiSummary = LocalizedText("$masaHi शुक्ल पूर्णिमा", "${summary.masaEn} Shukla Purnima"),
                    description = LocalizedText(
                        "सत्यनारायण व्रत, स्नान-दान एवं चंद्र पूजन की पावन पूर्णिमा।",
                        "Sacred full-moon day for Satyanarayana Puja, charity, and holy bath."
                    ),
                    vratKatha = LocalizedText(
                        "पूर्णिमा पर श्री सत्यनारायण कथा श्रवण से परिवार में सुख-शांति एवं समृद्धि आती है।",
                        "Listening to Shri Satyanarayana Katha on Purnima brings peace and righteousness."
                    ),
                    pujaVidhi = LocalizedText(
                        "गंगा/सरोवर स्नान, दीपदान, सत्यनारायण पूजा व रात्रि में चंद्रमा को अर्घ्य दें।",
                        "Perform morning snan, light evening diyas, recite Satyanarayana Katha, and offer Moon Arghya."
                    ),
                    isRegionDependent = true,
                    regionalVariationNote = LocalizedText(noteHi, noteEn),
                    eraRuleMode = eraRuleMode,
                    confidence = confidence,
                    isCalculatedProjection = isCalculatedProjection
                )
            )
        }

        // Amavasya
        if (summary.isAmavasya) {
            val amavasyaLabel = if (!isCalculatedProjection && !summary.isAdhikaMasa) {
                when (masaEn) {
                    "Kartika" -> LocalizedText("दीपावली / लक्ष्मी पूजन (कार्तिक अमावस्या)", "Diwali / Lakshmi Puja (Kartika Amavasya)")
                    "Magha" -> LocalizedText("मौनी अमावस्या", "Mauni Amavasya")
                    "Ashwin" -> LocalizedText("सर्वपितृ अमावस्या (महालय)", "Sarva Pitru Amavasya (Mahalaya)")
                    "Jyeshtha" -> LocalizedText("वट सावित्री व्रत / ज्येष्ठ अमावस्या", "Vat Savitri Vrat / Jyeshtha Amavasya")
                    else -> LocalizedText("$masaHi अमावस्या", "${summary.masaEn} Amavasya")
                }
            } else {
                LocalizedText("$masaHi अमावस्या", "${summary.masaEn} Amavasya (Calculated)")
            }
            list.add(
                HinduFestival(
                    id = "amavasya_$iso",
                    isoDate = iso,
                    month = month,
                    dayOfMonth = day,
                    title = amavasyaLabel,
                    category = if (!isCalculatedProjection && !summary.isAdhikaMasa && masaEn in listOf("Kartika", "Ashwin", "Jyeshtha")) {
                        FestivalCategory.MAJOR_FESTIVAL
                    } else {
                        FestivalCategory.PURNIMA_AMAVASYA
                    },
                    tithiSummary = LocalizedText("$masaHi कृष्ण अमावस्या", "${summary.masaEn} Krishna Amavasya"),
                    description = LocalizedText(
                        "पितृ तर्पण, स्नान-दान एवं विशेष साधना की अमावस्या तिथि।",
                        "New-moon day sacred for Pitru Tarpan, charity, and contemplative worship."
                    ),
                    vratKatha = LocalizedText(
                        "अमावस्या पर पितरों के निमित्त तर्पण और दीपदान करने से कुल की उन्नति होती है।",
                        "Offering Tarpan and charity on Amavasya honors ancestors and brings blessings."
                    ),
                    pujaVidhi = LocalizedText(
                        "प्रातः जल में तिल डालकर पितृ तर्पण करें; कार्तिक अमावस्या पर प्रदोष काल में माता लक्ष्मी-गणेश पूजन करें।",
                        "Offer sesame-water Tarpan in the morning; on Kartika Amavasya worship Lakshmi-Ganesh in Pradosh."
                    ),
                    isRegionDependent = true,
                    regionalVariationNote = LocalizedText(noteHi, noteEn),
                    eraRuleMode = eraRuleMode,
                    confidence = confidence,
                    isCalculatedProjection = isCalculatedProjection
                )
            )
        }

        return list
    }

    private fun matchMajorAndBiharFestivals(
        summary: CalendarDaySummary,
        month: Int,
        day: Int,
        tradition: RegionalTradition,
        confidence: CalculationConfidence
    ): List<HinduFestival>? {
        val matches = mutableListOf<HinduFestival>()
        val masaEn = summary.masaEn
        val tithiNum = summary.tithiNumber
        val iso = summary.isoDate

        fun addFest(
            idPrefix: String,
            hi: String,
            en: String,
            cat: FestivalCategory,
            descHi: String,
            descEn: String,
            kathaHi: String,
            kathaEn: String,
            vidhiHi: String,
            vidhiEn: String,
            traditions: Set<RegionalTradition> = RegionalTradition.entries.toSet(),
            regionDependent: Boolean = true,
            regionNoteHi: String = "${tradition.labelHi} परंपरा व उदया तिथि आधारित; स्थानीय पंचांग से 1 दिन का अंतर संभव।",
            regionNoteEn: String = "Based on ${tradition.labelEn} & Udaya Tithi; local Panchang observance may vary by 1 day."
        ) {
            if (tradition !in traditions) return
            matches.add(
                HinduFestival(
                    id = "${idPrefix}_$iso",
                    isoDate = iso,
                    month = month,
                    dayOfMonth = day,
                    title = LocalizedText(hi, en),
                    category = cat,
                    tithiSummary = LocalizedText("${summary.masaHi} ${summary.pakshaHi} ${summary.tithiShortHi}", "${summary.masaEn} ${summary.pakshaEn} ${summary.tithiShortEn}"),
                    description = LocalizedText(descHi, descEn),
                    vratKatha = LocalizedText(kathaHi, kathaEn),
                    pujaVidhi = LocalizedText(vidhiHi, vidhiEn),
                    isRegionDependent = regionDependent,
                    regionalVariationNote = LocalizedText(regionNoteHi, regionNoteEn),
                    appliesToTraditions = traditions,
                    eraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
                    confidence = confidence,
                    isCalculatedProjection = false
                )
            )
        }

        when {
            masaEn == "Magha" && tithiNum == 5 -> addFest(
                "vasant_panchami",
                "वसंत पंचमी / सरस्वती पूजा", "Vasant Panchami / Saraswati Puja",
                FestivalCategory.MAJOR_FESTIVAL,
                "विद्या एवं संगीत की देवी माँ सरस्वती के प्राकट्य और वसंत ऋतु के आगमन का महापर्व। बिहार में अत्यंत धूमधाम से पूजन होता है।",
                "Sacred festival of Goddess Saraswati and arrival of spring, widely celebrated across Bihar.",
                "सृष्टि की रचना के समय ब्रह्माजी के कमंडल से माँ सरस्वती प्रकट हुईं और संसार को वाणी व ज्ञान प्रदान किया।",
                "Goddess Saraswati manifested with Veena and scriptures to bless creation with wisdom and speech.",
                "पीले वस्त्र धारण कर माँ सरस्वती को पीले पुष्प, आम का मोजर, बेर व बूंदी का भोग अर्पित करें।",
                "Wear yellow attire, offer yellow flowers, mango blossoms, and sweets to Goddess Saraswati."
            )
            masaEn == "Phalguna" && tithiNum == 29 -> addFest(
                "mahashivratri",
                "महाशिवरात्रि", "Mahashivratri",
                FestivalCategory.MAJOR_FESTIVAL,
                "शिव-शक्ति मिलन एवं निशीथ काल की महापर्व रात्रि। अरेराज (सोमेश्वरनाथ धाम) व पूर्वी चंपारण में विशाल मेला लगता है।",
                "The Great Night of Shiva, celebrated fervently including at Someshwarnath Temple, Areraj (East Champaran).",
                "इस पावन रात्रि को भगवान शिव ज्योतिर्लिंग रूप में प्रकट हुए और माता पार्वती संग विवाह संपन्न हुआ।",
                "Commemorates the manifestation of the Jyotirlinga and the divine marriage of Shiva and Parvati.",
                "चारों प्रहर रुद्राभिषेक, बेलपत्र, धतूरा, भांग, गंगाजल व रात्रि जागरण करें।",
                "Perform Rudrabhishek across four night prahars with Belpatra, Ganga water, and night vigil."
            )
            masaEn == "Chaitra" && tithiNum == 1 -> addFest(
                "chaitra_navratri_start",
                "चैत्र नवरात्रि आरंभ / नव संवत्सर", "Chaitra Navratri Begins / Vikram Samvat New Year",
                FestivalCategory.MAJOR_FESTIVAL,
                "हिन्दू नववर्ष विक्रम संवत् का प्रथम दिन एवं वसंत नवरात्रि कलश स्थापना।",
                "First day of Vikram Samvat Hindu New Year and Chaitra Navratri Kalash Sthapana.",
                "ब्रह्माजी ने चैत्र शुक्ल प्रतिपदा से ही सृष्टि रचना का शुभारंभ किया था।",
                "Marks the cosmic beginning of creation and nine nights of Shakti worship.",
                "अभिजीत मुहूर्त में घटस्थापना कर दुर्गा सप्तशती का पाठ प्रारंभ करें।",
                "Establish sacred Kalash in Abhijit Muhurat and begin Durga Saptashati recitation."
            )
            masaEn == "Chaitra" && tithiNum == 6 -> addFest(
                "chaiti_chhath",
                "चैती छठ (संध्या अर्घ्य)", "Chaiti Chhath Puja (Sandhya Arghya)",
                FestivalCategory.BIHAR_REGIONAL,
                "बिहार और पूर्वांचल में चैत्र शुक्ल षष्ठी को मनाया जाने वाला चार दिवसीय चैती छठ महापर्व।",
                "Spring Chhath Puja celebrated across Bihar & Mithila on Chaitra Shukla Shashthi.",
                "सूर्य देव और छठी मइया की उपासना से आरोग्य, संतान सुख और परिवार कल्याण प्राप्त होता है।",
                "Worship of Surya Dev and Chhathi Maiya for health, vitality, and family prosperity.",
                "ठेकुआ, ऋतुफल, सूप व दउरा सजाकर अस्ताचलगामी सूर्य को प्रथम अर्घ्य प्रदान करें।",
                "Prepare Thekua and seasonal fruits in bamboo soup; offer Sandhya Arghya to the setting Sun."
            )
            masaEn == "Chaitra" && tithiNum == 9 -> addFest(
                "ram_navami",
                "श्री राम नवमी", "Shri Ram Navami",
                FestivalCategory.MAJOR_FESTIVAL,
                "मर्यादा पुरुषोत्तम भगवान श्रीराम का मध्याह्न प्राकट्य महोत्सव।",
                "Birth celebration of Lord Shri Rama at midday.",
                "चैत्र शुक्ल नवमी, पुनर्वसु नक्षत्र व कर्क लग्न में अयोध्या में श्रीराम का प्राकट्य हुआ।",
                "Lord Rama appeared in Ayodhya on Chaitra Shukla Navami during midday.",
                "मध्याह्न में श्रीरामचरितमानस पाठ, भजन व पंचामृत प्रसाद वितरण करें।",
                "Recite Ramcharitmanas at noon, perform Aarti, and distribute Panchamrit prasad."
            )
            masaEn == "Vaishakha" && tithiNum == 3 -> addFest(
                "akshaya_tritiya",
                "अक्षय तृतीया", "Akshaya Tritiya",
                FestivalCategory.MAJOR_FESTIVAL,
                "स्वयंसिद्ध अबूझ मुहूर्त, परशुराम जयंती एवं दान-पुण्य की अक्षय तिथि।",
                "Self-auspicious Abujha Muhurat day celebrating Parashurama Jayanti and eternal merit.",
                "इस दिन किए गए जप, तप व दान का फल कभी क्षय नहीं होता।",
                "Charity and noble deeds performed on Akshaya Tritiya yield imperishable merit.",
                "प्रातः श्रीहरि पूजन, जल-घट व सत्तू दान एवं शुभ कार्यों का आरंभ करें।",
                "Worship Lord Vishnu, donate water vessels and food, and initiate auspicious ventures."
            )
            masaEn == "Shravana" && tithiNum == 5 -> addFest(
                "nag_panchami",
                "नाग पंचमी (मधुश्रावणी समापन)", "Nag Panchami / Madhushravani",
                FestivalCategory.MAITHIL_TIRHUT,
                "नाग देवता पूजन एवं मिथिलांचल की नवविवाहिताओं का प्रमुख 'मधुश्रावणी' पर्व समापन।",
                "Nag Panchami worship and culmination of Mithila's Madhushravani festival.",
                "माता मनसा, नागराज तक्षक व शिव-पार्वती की कथा का श्रावण माह में विशेष पूजन होता है।",
                "Dedicated to Nag Devtas and Goddess Vishahari/Manasa in Mithila tradition.",
                "दूध, लावा, पुष्प अर्पित करें और मधुश्रावणी कथा का श्रवण करें।",
                "Offer milk, puffed rice, and flowers while listening to traditional Madhushravani tales."
            )
            masaEn == "Bhadrapada" && tithiNum == 23 -> addFest(
                "janmashtami",
                "श्री कृष्ण जन्माष्टमी", "Shri Krishna Janmashtami",
                FestivalCategory.MAJOR_FESTIVAL,
                "भाद्रपद कृष्ण अष्टमी की मध्यरात्रि को भगवान श्रीकृष्ण के प्राकट्य का महापर्व।",
                "Midnight birth celebration of Lord Shri Krishna on Bhadrapada Krishna Ashtami.",
                "मथुरा के कारागार में रोहिणी नक्षत्र व मध्यरात्रि अष्टमी को भगवान श्रीकृष्ण ने अवतार लिया।",
                "Lord Krishna appeared at midnight in Mathura during Bhadrapada Krishna Ashtami.",
                "निराहार व्रत रखकर रात्रि 12 बजे लड्डू गोपाल का पंचामृत स्नान, झूला एवं आरती करें।",
                "Observe fast, bathe Bal Krishna with Panchamrit at midnight, and perform Aarti."
            )
            masaEn == "Bhadrapada" && tithiNum == 3 -> addFest(
                "hartalika_teej",
                "हरतालिका तीज", "Hartalika Teej",
                FestivalCategory.BIHAR_REGIONAL,
                "बिहार व पूर्वांचल की सुहागिन स्त्रियों द्वारा अखंड सौभाग्य हेतु निर्जला तीज महाव्रत।",
                "Major Nirjala Teej fast observed across Bihar for marital harmony and devotion.",
                "माता पार्वती ने भगवान शिव को पति रूप में पाने हेतु कठोर तप व बालू से शिवलिंग पूजन किया था।",
                "Goddess Parvati observed intense penance and worshipped a clay Shiva Lingam.",
                "मिट्टी के शिव-पार्वती-गणेश बनाकर सोलह शृंगार, गुजिया/पिरुकिया व रात्रि जागरण करें।",
                "Craft clay Shiva-Parvati idols, offer sweets and solah shringar, and keep night vigil."
            )
            masaEn == "Bhadrapada" && tithiNum == 4 -> addFest(
                "ganesh_chaturthi_chauth_chanda",
                "गणेश चतुर्थी / चौरचन (चौठ चन्दा)", "Ganesh Chaturthi / Chaurchan (Mithila)",
                FestivalCategory.MAITHIL_TIRHUT,
                "प्रथम पूज्य श्रीगणेश चतुर्थी एवं मिथिलांचल का सुप्रसिद्ध लोकपर्व 'चौरचन / चौठ चन्दा'।",
                "Ganesh Chaturthi and Mithila's renowned evening moon-worship festival Chaurchan.",
                "मिथिला में भाद्रपद शुक्ल चतुर्थी को दही, केला व मिठाई हाथ में लेकर चंद्र दर्शन से कलंक दोष दूर होता है।",
                "In Mithila, offering curd and fruits to the Moon on Chaurchan removes stigma and brings blessings.",
                "प्रातः गणेश स्थापना और संध्या समय आंगन में अरिपन बनाकर चंद्रमा को अर्घ्य अर्पित करें।",
                "Morning Ganesh Puja followed by evening Aripan courtyard worship and Moon Arghya."
            )
            masaEn == "Ashwin" && tithiNum == 23 -> addFest(
                "jitiya",
                "जिउतिया / जीवित्पुत्रिका व्रत", "Jitiya / Jivitputrika Vrat",
                FestivalCategory.BIHAR_REGIONAL,
                "बिहार, मिथिला व तिरहुत में माताओं द्वारा संतान की दीर्घायु व रक्षा हेतु 24 घंटे का कठोर निर्जला व्रत।",
                "Sacred 24-hour Nirjala fast observed by mothers in Bihar & Mithila for children's longevity.",
                "राजा जीमूतवाहन की करुणा व चील-सियारिन की प्रसिद्ध जिउतिया व्रत कथा का श्रवण किया जाता है।",
                "Based on King Jimutavahana's selfless compassion and the traditional Cheel-Siyarin katha.",
                "सप्तमी को नहाय-खाय (मड़ुआ रोटी व नोनी साग), अष्टमी को निर्जला व्रत एवं नवमी को पारण।",
                "Nahay-Khay with ragi roti & noni greens on Saptami, Nirjala fast on Ashtami, Parana on Navami."
            )
            masaEn == "Ashwin" && tithiNum == 1 -> addFest(
                "sharad_navratri",
                "शारदीय नवरात्रि आरंभ (कलश स्थापना)", "Sharad Navratri Begins (Kalash Sthapana)",
                FestivalCategory.MAJOR_FESTIVAL,
                "माँ दुर्गा की नौ दिवसीय उपासना व शक्ति पर्व का शुभारंभ।",
                "Beginning of nine sacred nights of Goddess Durga worship.",
                "महिषासुर मर्दिनी माँ आदिशक्ति के नौ स्वरूपों की आराधना का पर्व।",
                "Worship of the nine divine forms of Maa Durga.",
                "शुभ मुहूर्त में जौ बोकर कलश स्थापना व दुर्गा सप्तशती पाठ करें।",
                "Perform Kalash Sthapana with barley sowing and daily Durga Saptashati."
            )
            masaEn == "Ashwin" && tithiNum == 8 -> addFest(
                "maha_ashtami",
                "दुर्गा पूजा महाष्टमी", "Durga Puja Maha Ashtami",
                FestivalCategory.MAJOR_FESTIVAL,
                "माँ महागौरी पूजन, संधि पूजा, खोंइछा भराई और कन्या पूजन।",
                "Maha Ashtami worship of Maa Mahagauri, Sandhi Puja, and Kanya Pujan.",
                "अष्टमी-नवमी संधि काल में माँ चामुंडा ने चण्ड-मुण्ड का संहार किया।",
                "Marks Sandhi Puja when Maa Chamunda vanquished Chanda and Munda.",
                "पंडालों व घरों में पुष्पांजलि, संधि आरती एवं 9 कन्याओं का पूजन करें।",
                "Offer Pushpanjali, Sandhi Aarti, and honour nine young girls (Kanya Pujan)."
            )
            masaEn == "Ashwin" && tithiNum == 10 -> addFest(
                "dussehra",
                "विजयादशमी / दशहरा (नीलकंठ दर्शन)", "Vijayadashami / Dussehra",
                FestivalCategory.MAJOR_FESTIVAL,
                "अधर्म पर धर्म की विजय, अपराजिता पूजन व शमी-नीलकंठ दर्शन।",
                "Triumph of Dharma; Aparajita Puja, Shami worship, and Neelkanth sighting.",
                "प्रभु श्रीराम द्वारा रावण वध एवं माँ दुर्गा द्वारा महिषासुर मर्दन का विजयोत्सव।",
                "Celebrates Lord Rama's victory and Maa Durga's triumph over Mahishasura.",
                "शमी वृक्ष पूजन, जयंती धारण व बड़ों से विजया आशीर्वाद प्राप्त करें।",
                "Worship Shami tree, wear barley shoots (Jayanti), and seek elders' blessings."
            )
            masaEn == "Kartika" && tithiNum == 1 -> addFest(
                "govardhan_puja",
                "गोवर्धन पूजा / अन्नकूट", "Govardhan Puja / Annakut",
                FestivalCategory.MAJOR_FESTIVAL,
                "गौधन, गोवर्धन पर्वत एवं श्रीकृष्ण को 56 भोग अन्नकूट अर्पण।",
                "Worship of Govardhan Hill, sacred cows, and Annakut offering.",
                "भगवान श्रीकृष्ण ने कनिष्ठा अंगुली पर गोवर्धन पर्वत उठाकर ब्रजवासियों की रक्षा की।",
                "Lord Krishna lifted Govardhan Hill to shelter Braj from torrential storms.",
                "गोवर्धन जी की आकृति बनाकर अन्नकूट व गौ पूजन करें।",
                "Prepare Govardhan image, worship cows, and offer Annakut prasad."
            )
            masaEn == "Kartika" && tithiNum == 2 -> addFest(
                "bhai_dooj_chitragupta",
                "भैया दूज (गोधन / भरदुतिया) एवं चित्रगुप्त पूजा", "Bhai Dooj / Chitragupta Puja",
                FestivalCategory.BIHAR_REGIONAL,
                "बिहार में 'गोधन कूटने' व मिथिला में 'भरदुतिया' की अद्वितीय परंपरा, तथा कायस्थ समाज की चित्रगुप्त पूजा।",
                "Bhai Dooj, Bihar's Godhan / Mithila Bhardutiya, and Shri Chitragupta Puja.",
                "यमुना जी ने भाई यम को तिलक कर दीर्घायु का वरदान दिया; कर्मों के लेखाकार श्री चित्रगुप्त जी का पूजन होता है।",
                "Yamuna blessed brother Yama with longevity; devotees also worship Lord Chitragupta with pen and ledger.",
                "भाई की हथेली पर पिठार-सिंदूर लगाकर पान-सुपारी दें; कलम-दवात का पूजन करें।",
                "Apply tilak with rice paste & vermilion in Bhardutiya; perform Kalam-Dawat Puja."
            )
            masaEn == "Kartika" && tithiNum == 4 -> addFest(
                "chhath_nahay_khay",
                "छठ महापर्व: नहाय-खाय", "Chhath Puja Day 1: Nahay-Khay",
                FestivalCategory.BIHAR_REGIONAL,
                "बिहार, मिथिला व तिरहुत के महापर्व छठ का प्रथम दिवस (नहाय-खाय)।",
                "Day 1 of Bihar's grand Chhath Mahaparva — ritual bathing and pure sattvic meal.",
                "छठी मइया व प्रत्यक्ष देव भगवान भास्कर की 36 घंटे के कठोर अनुष्ठान की पवित्र शुरुआत।",
                "Sacred beginning of the four-day Surya & Chhathi Maiya austerity.",
                "स्नान कर कद्दू (लौकी)-चना दाल व अरवा चावल का सात्विक प्रसाद ग्रहण करें।",
                "Take purifying bath and partake in sattvic bottle-gourd, chana dal, and arwa rice."
            )
            masaEn == "Kartika" && tithiNum == 5 -> addFest(
                "chhath_kharna",
                "छठ महापर्व: खरना (लोहंडा)", "Chhath Puja Day 2: Kharna (Lohanda)",
                FestivalCategory.BIHAR_REGIONAL,
                "दिनभर निर्जला उपवास व संध्या को गुड़ की खीर-रोटी प्रसाद से 36 घंटे के निर्जला व्रत का आरंभ।",
                "Day 2 fasting followed by evening Gud Kheer & Roti prasad, starting the 36-hour Nirjala fast.",
                "खरना का अर्थ मन व तन का शुद्धिकरण कर छठी मइया का आह्वान करना है।",
                "Kharna purifies body and mind before the 36-hour waterless Surya observance.",
                "मिट्टी के चूल्हे पर आम की लकड़ी से गुड़-दूध की खीर व रोटी बनाकर अर्पित करें।",
                "Cook jaggery kheer and roti on earthen stove using mango wood and share prasad."
            )
            masaEn == "Kartika" && tithiNum == 6 -> addFest(
                "chhath_sandhya_arghya",
                "छठ महापर्व: संध्या अर्घ्य", "Chhath Puja Day 3: Sandhya Arghya",
                FestivalCategory.BIHAR_REGIONAL,
                "डूबते सूर्य को अर्घ्य—छठ महापर्व का मुख्य दिवस, जो जीवन में हर चरण के सम्मान का प्रतीक है।",
                "Main evening offering to the setting Sun at river ghats across Bihar & Mithila.",
                "यह विश्व का अनूठा पर्व है जिसमें उगते सूर्य से पहले अस्ताचलगामी सूर्य को अर्घ्य दिया जाता है।",
                "Unique spiritual tradition honoring the setting Sun before the rising Sun.",
                "गंगा, गंडक या पोखर घाट पर कमर तक जल में खड़े होकर ठेकुआ, गन्ना, डाभ-नींबू सहित अर्घ्य दें।",
                "Stand in sacred water at ghat offering Thekua, sugarcane, coconut, and citrus fruits at sunset."
            )
            masaEn == "Kartika" && tithiNum == 7 -> addFest(
                "chhath_usha_arghya",
                "छठ महापर्व: उषा अर्घ्य व पारण", "Chhath Puja Day 4: Usha Arghya & Parana",
                FestivalCategory.BIHAR_REGIONAL,
                "उदयमान सूर्य को अर्घ्य अर्पण के साथ 36 घंटे के कठोर छठ व्रत का पारण व समापन।",
                "Dawn offering to the rising Sun concluding the 36-hour Chhath austerity.",
                "अरुणोदय के समय भगवान भास्कर की पहली किरण को अर्घ्य देने से सभी मनोकामनाएं पूर्ण होती हैं।",
                "Offering Arghya to the first rays of Surya fulfills prayers for wellbeing.",
                "प्रातः उगते सूर्य को दूध-जल अर्घ्य देकर अदरक-गुड़ व ठेकुआ से पारण करें।",
                "Offer dawn Arghya to rising Sun, perform ghat Aarti, and break fast with ginger and prasad."
            )
            masaEn == "Kartika" && tithiNum == 14 -> addFest(
                "sama_chakeva",
                "सामा-चकेवा (मिथिला लोकपर्व)", "Sama Chakeva (Mithila Festival)",
                FestivalCategory.MAITHIL_TIRHUT,
                "मिथिला व तिरहुत में भाई-बहन के पावन स्नेह और प्रवासी पक्षियों के स्वागत का लोकपर्व।",
                "Traditional Mithila festival celebrating sibling bonds and welcoming migratory birds.",
                "भगवान श्रीकृष्ण की पुत्री सामा और भाई सांब के अटूट स्नेह से जुड़ी पौराणिक कथा।",
                "Rooted in the Puranic bond of Krishna's daughter Sama and brother Samba.",
                "बहनें मिट्टी की सामा-चकेवा, चुगला व सतभइया की मूर्तियां सजाकर लोकगीत गाती हैं और विसर्जन करती हैं।",
                "Sisters craft clay idols of Sama-Chakeva, sing Maithil folk songs, and immerse them on Purnima."
            )
            masaEn == "Margashirsha" && tithiNum == 5 -> addFest(
                "vivah_panchami",
                "विवाह पंचमी (सीता-राम विवाह महोत्सव)", "Vivah Panchami (Janakpur / Mithila)",
                FestivalCategory.MAITHIL_TIRHUT,
                "मिथिला धाम जनकपुर एवं सीतामढ़ी में माता जानकी और प्रभु श्रीराम के शुभ विवाह उत्सव का महापर्व।",
                "Sacred anniversary of Mata Sita and Lord Rama's wedding, celebrated grandly across Mithila.",
                "मार्गशीर्ष शुक्ल पंचमी को मिथिला नरेश जनक की पुत्री सीता का प्रभु श्रीराम संग पाणिग्रहण हुआ।",
                "Commemorates the divine wedding of Mata Janaki and Shri Rama in Mithila.",
                "राम-सीता विवाहोत्सव, सुंदरकांड पाठ, भजन व दीप उत्सव मनाएं।",
                "Recite Sita-Ram Vivah Prasang, light temple lamps, and sing Maithil wedding hymns."
            )
        }

        return matches.ifEmpty { null }
    }

    private fun ekadashiName(masaEn: String, isShukla: Boolean, isAdhika: Boolean): LocalizedText {
        if (isAdhika) {
            return if (isShukla) {
                LocalizedText("पद्मिनी (अधिक मास) एकादशी", "Padmini (Adhika Masa) Ekadashi")
            } else {
                LocalizedText("परमा (अधिक मास) एकादशी", "Parama (Adhika Masa) Ekadashi")
            }
        }
        val key = "${masaEn}_${if (isShukla) "S" else "K"}"
        return when (key) {
            "Pausha_S" -> LocalizedText("पौष पुत्रदा एकादशी", "Pausha Putrada Ekadashi")
            "Magha_K" -> LocalizedText("षट्तिला एकादशी", "Shattila Ekadashi")
            "Magha_S" -> LocalizedText("जया एकादशी", "Jaya Ekadashi")
            "Phalguna_K" -> LocalizedText("विजया एकादशी", "Vijaya Ekadashi")
            "Phalguna_S" -> LocalizedText("आमलकी / रंगभरी एकादशी", "Amalaki Ekadashi")
            "Chaitra_K" -> LocalizedText("पापमोचिनी एकादशी", "Papmochani Ekadashi")
            "Chaitra_S" -> LocalizedText("कामदा एकादशी", "Kamada Ekadashi")
            "Vaishakha_K" -> LocalizedText("वरुथिनी एकादशी", "Varuthini Ekadashi")
            "Vaishakha_S" -> LocalizedText("मोहिनी एकादशी", "Mohini Ekadashi")
            "Jyeshtha_K" -> LocalizedText("अचला / अपरा एकादशी", "Apara Ekadashi")
            "Jyeshtha_S" -> LocalizedText("निर्जला एकादशी", "Nirjala Ekadashi")
            "Ashadha_K" -> LocalizedText("योगिनी एकादशी", "Yogini Ekadashi")
            "Ashadha_S" -> LocalizedText("देवशयनी एकादशी", "Devshayani Ekadashi")
            "Shravana_K" -> LocalizedText("कामिका एकादशी", "Kamika Ekadashi")
            "Shravana_S" -> LocalizedText("श्रावण पुत्रदा एकादशी", "Shravana Putrada Ekadashi")
            "Bhadrapada_K" -> LocalizedText("अजा एकादशी", "Aja Ekadashi")
            "Bhadrapada_S" -> LocalizedText("परिवर्तिनी एकादशी", "Parivartini Ekadashi")
            "Ashwin_K" -> LocalizedText("इन्दिरा एकादशी", "Indira Ekadashi")
            "Ashwin_S" -> LocalizedText("पापांकुशा एकादशी", "Papankusha Ekadashi")
            "Kartika_K" -> LocalizedText("रमा एकादशी", "Rama Ekadashi")
            "Kartika_S" -> LocalizedText("देवोत्थान / प्रबोधिनी एकादशी", "Devutthana Ekadashi")
            "Margashirsha_K" -> LocalizedText("उत्पन्ना एकादशी", "Utpanna Ekadashi")
            "Margashirsha_S" -> LocalizedText("मोक्षदा एकादशी / गीता जयंती", "Mokshada Ekadashi / Gita Jayanti")
            else -> LocalizedText("सफला एकादशी", "Saphala Ekadashi")
        }
    }
}
