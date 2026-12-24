package com.example.domain.kundli

import com.example.domain.astronomy.AstronomicalEngine
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.PanchangNames
import com.example.domain.model.*
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

/**
 * Sidereal Vedic Kundli, Vimshottari Dasha, Manglik Dosha & 36-Guna Ashtakoota Milan Engine.
 * Discloses traditional guidance disclaimer cleanly in all reports.
 */
class KundliEngine(
    private val engine: AstronomicalEngine
) {

    // Vimshottari Mahadasha sequence (years): Ketu(7), Venus(20), Sun(6), Moon(10), Mars(7), Rahu(18), Jupiter(16), Saturn(19), Mercury(17)
    private val dashaOrder = listOf(
        Triple("ketu", LocalizedText("केतु", "Ketu"), 7.0),
        Triple("venus", LocalizedText("शुक्र", "Venus"), 20.0),
        Triple("sun", LocalizedText("सूर्य", "Sun"), 6.0),
        Triple("moon", LocalizedText("चन्द्र", "Moon"), 10.0),
        Triple("mars", LocalizedText("मंगल", "Mars"), 7.0),
        Triple("rahu", LocalizedText("राहु", "Rahu"), 18.0),
        Triple("jupiter", LocalizedText("गुरु", "Jupiter"), 16.0),
        Triple("saturn", LocalizedText("शनि", "Saturn"), 19.0),
        Triple("mercury", LocalizedText("बुध", "Mercury"), 17.0)
    )

    fun generateKundli(birth: BirthDetails, currentEpochMillis: Long = System.currentTimeMillis()): KundliChart {
        val cal = DateTimeUtil.createCalendar(
            birth.year, birth.month, birth.day, birth.hour24, birth.minute, birth.timeZoneId
        )
        val birthMillis = cal.timeInMillis
        val ayan = engine.lahiriAyanamshaDeg(birthMillis)

        val lagnaDeg = engine.calculateSiderealAscendantDeg(birthMillis, birth.latitude, birth.longitude)
        val lagnaRashiIdx = floor(lagnaDeg / 30.0).toInt().coerceIn(0, 11)
        val nakSpan = 360.0 / 27.0
        val lagnaNakNum = floor(lagnaDeg / nakSpan).toInt().coerceIn(0, 26) + 1

        val planets = engine.calculatePlanetaryPositions(birthMillis)
        val moon = planets.first { it.id == "moon" }
        val mars = planets.first { it.id == "mars" }

        // Build 12 Whole-Sign Bhava Houses starting from Lagna Rashi
        val houses = (1..12).map { houseNum ->
            val rashiIdx = (lagnaRashiIdx + houseNum - 1) % 12
            val planetsInThisHouse = planets.filter { it.rashiIndex == rashiIdx }.map { it.id }
            BhavaHouse(
                houseNumber = houseNum,
                rashiIndex = rashiIdx,
                rashiName = PanchangNames.rashis[rashiIdx],
                planetsInHouse = planetsInThisHouse
            )
        }

        // Vimshottari Dasha from Moon's sidereal longitude
        val mahadashas = calculateVimshottariDasha(
            moonSiderealDeg = moon.siderealLongitudeDeg,
            birthCal = cal,
            currentEpochMillis = currentEpochMillis
        )

        // Manglik Dosha analysis: Mars in houses 1, 2, 4, 7, 8, 12 from Lagna or Moon
        val marsFromLagna = ((mars.rashiIndex - lagnaRashiIdx).mod(12)) + 1
        val marsFromMoon = ((mars.rashiIndex - moon.rashiIndex).mod(12)) + 1
        val manglikHouses = setOf(1, 2, 4, 7, 8, 12)
        val fromLagna = marsFromLagna in manglikHouses
        val fromMoon = marsFromMoon in manglikHouses

        val severity = when {
            fromLagna && fromMoon -> LocalizedText("पूर्ण मांगलिक (लग्न व चन्द्र दोनों से)", "Full Manglik (Lagna & Moon)")
            fromLagna -> LocalizedText("लग्न मांगलिक (भाव $marsFromLagna)", "Manglik from Lagna (House $marsFromLagna)")
            fromMoon -> LocalizedText("चन्द्र मांगलिक / आंशिक (भाव $marsFromMoon)", "Chandra Manglik (House $marsFromMoon)")
            else -> LocalizedText("अमांगलिक (मांगलिक दोष नहीं)", "Non-Manglik (No Dosha)")
        }
        val explanation = if (fromLagna || fromMoon) {
            LocalizedText(
                "लग्न से मंगल भाव $marsFromLagna और चन्द्र से भाव $marsFromMoon में स्थित है। पारंपरिक ज्योतिष में उच्च/स्वराशि मंगल या गुरु दृष्टि से दोष परिहार भी देखा जाता है।",
                "Mars sits in House $marsFromLagna from Lagna and House $marsFromMoon from Moon. Traditional Jyotish also checks sign dignity and Jupiter's aspect for cancellation."
            )
        } else {
            LocalizedText(
                "लग्न से मंगल भाव $marsFromLagna और चन्द्र से भाव $marsFromMoon में है, अतः पारंपरिक कुण्डली में मांगलिक दोष नहीं बनता।",
                "Mars is placed in House $marsFromLagna from Lagna and House $marsFromMoon from Moon; no Manglik Dosha is indicated."
            )
        }

        return KundliChart(
            birthDetails = birth,
            lagnaRashiIndex = lagnaRashiIdx,
            lagnaRashiName = PanchangNames.rashis[lagnaRashiIdx],
            lagnaDegrees = lagnaDeg,
            lagnaNakshatra = PanchangNames.nakshatras[lagnaNakNum - 1],
            moonRashiIndex = moon.rashiIndex,
            moonRashiName = moon.rashiName,
            janmaNakshatra = moon.nakshatraName,
            janmaNakshatraPada = moon.pada,
            houses = houses,
            grahas = planets,
            mahadashas = mahadashas,
            dashaMethodologyNote = LocalizedText(
                "विंशोत्तरी महादशा (120 वर्ष चक्र) • लाहिड़ी अयनांश आधारित चन्द्र नक्षत्र भोग्यांश गणना (365.2425 दिन/वर्ष)।",
                "Vimshottari Mahadasha (120-year cycle) • Computed from Moon's remaining arc in Janma Nakshatra (Lahiri Ayanamsha, 365.2425 days/yr)."
            ),
            manglikAnalysis = ManglikAnalysis(
                isManglikFromLagna = fromLagna,
                isManglikFromMoon = fromMoon,
                marsHouseFromLagna = marsFromLagna,
                marsHouseFromMoon = marsFromMoon,
                severityLabel = severity,
                explanation = explanation
            ),
            ayanamshaDegrees = ayan
        )
    }

    private fun calculateVimshottariDasha(
        moonSiderealDeg: Double,
        birthCal: GregorianCalendar,
        currentEpochMillis: Long
    ): List<DashaPeriod> {
        val nakSpan = 360.0 / 27.0
        val nakIdx0 = floor(moonSiderealDeg / nakSpan).toInt().coerceIn(0, 26)
        val fractionTraversed = (moonSiderealDeg - nakIdx0 * nakSpan) / nakSpan
        val fractionRemaining = (1.0 - fractionTraversed).coerceIn(0.0, 1.0)
        val startLordIdx = nakIdx0 % 9

        val periods = mutableListOf<DashaPeriod>()
        var cursorMillis = birthCal.timeInMillis
        val msPerYear = 365.2425 * 86_400_000.0
        val tzId = birthCal.timeZone.id

        for (step in 0 until 9) {
            val idx = (startLordIdx + step) % 9
            val (id, name, fullYears) = dashaOrder[idx]
            val years = if (step == 0) fullYears * fractionRemaining else fullYears
            val endMillis = cursorMillis + (years * msPerYear).toLong()
            val isCurrent = currentEpochMillis in cursorMillis..endMillis

            periods.add(
                DashaPeriod(
                    planetId = id,
                    planetName = name,
                    startDateIso = formatCalDate(cursorMillis, tzId),
                    endDateIso = formatCalDate(endMillis, tzId),
                    durationYears = years,
                    isCurrent = isCurrent
                )
            )
            cursorMillis = endMillis
        }
        return periods
    }

    private fun formatCalDate(millis: Long, tzId: String): String {
        val cal = GregorianCalendar(java.util.TimeZone.getTimeZone(tzId)).apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%02d-%02d-%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR)
        )
    }

    /**
     * Classical Ashtakoota 36-Guna Marriage Compatibility Matching.
     */
    fun calculateGunaMilan(groom: KundliChart, bride: KundliChart): GunaMilanResult {
        val gMoon = groom.grahas.first { it.id == "moon" }
        val bMoon = bride.grahas.first { it.id == "moon" }

        val gRashi = gMoon.rashiIndex // 0..11
        val bRashi = bMoon.rashiIndex
        val gNak = gMoon.nakshatraNumber - 1 // 0..26
        val bNak = bMoon.nakshatraNumber - 1

        // 1. Varna (1 pt) - Brahmin(3): Cancer,Scorpio,Pisces; Kshatriya(2): Aries,Leo,Sag; Vaishya(1): Taurus,Virgo,Cap; Shudra(0): Gemini,Libra,Aquarius
        val varnaRank = intArrayOf(2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3)
        val varnaScore = if (varnaRank[gRashi] >= varnaRank[bRashi]) 1.0 else 0.0

        // 2. Vashya (2 pts) - Quadruped(0), Human(1), Water(2), Vanachara/Leo(3), Keeta/Scorpio(4)
        val vashyaGroup = intArrayOf(0, 0, 1, 2, 3, 1, 1, 4, 0, 2, 1, 2)
        val vashyaScore = when {
            vashyaGroup[gRashi] == vashyaGroup[bRashi] -> 2.0
            (vashyaGroup[gRashi] == 1 && vashyaGroup[bRashi] == 2) || (vashyaGroup[gRashi] == 2 && vashyaGroup[bRashi] == 1) -> 1.0
            vashyaGroup[gRashi] == 3 || vashyaGroup[bRashi] == 3 -> 0.5
            else -> 1.0
        }

        // 3. Tara (3 pts) - count from bride to groom and groom to bride mod 9
        val taraBtoG = ((gNak - bNak).mod(27)) % 9
        val taraGtoB = ((bNak - gNak).mod(27)) % 9
        val badTaras = setOf(2, 4, 6) // Vipat (3rd, 0-based 2), Pratyari (5th, idx 4), Naidhana (7th, idx 6)
        val taraScore = when {
            taraBtoG !in badTaras && taraGtoB !in badTaras -> 3.0
            taraBtoG !in badTaras || taraGtoB !in badTaras -> 1.5
            else -> 0.0
        }

        // 4. Yoni (4 pts) - 14 animal types across 27 nakshatras
        // 0:Horse, 1:Elephant, 2:Sheep, 3:Serpent, 4:Dog, 5:Cat, 6:Rat, 7:Cow, 8:Buffalo, 9:Tiger, 10:Hare, 11:Monkey, 12:Mongoose, 13:Lion
        val yoniMap = intArrayOf(0, 1, 2, 3, 3, 4, 5, 2, 5, 6, 6, 7, 8, 9, 8, 9, 10, 10, 4, 11, 12, 11, 13, 0, 13, 7, 1)
        val gYoni = yoniMap[gNak]
        val bYoni = yoniMap[bNak]
        val enemyPairs = setOf(
            setOf(7, 9), setOf(1, 13), setOf(0, 8), setOf(4, 10), setOf(3, 12), setOf(11, 2), setOf(5, 6)
        )
        val yoniScore = when {
            gYoni == bYoni -> 4.0
            setOf(gYoni, bYoni) in enemyPairs -> 0.0
            else -> 2.0
        }

        // 5. Graha Maitri (5 pts) - Rashi lords: 0=Mars,1=Ven,2=Mer,3=Moon,4=Sun,5=Mer,6=Ven,7=Mars,8=Jup,9=Sat,10=Sat,11=Jup
        val lordOfRashi = intArrayOf(0, 1, 2, 3, 4, 2, 1, 0, 5, 6, 6, 5) // 0:Mars,1:Ven,2:Mer,3:Moon,4:Sun,5:Jup,6:Sat
        val gLord = lordOfRashi[gRashi]
        val bLord = lordOfRashi[bRashi]
        val friends = mapOf(
            0 to setOf(4, 3, 5),
            1 to setOf(2, 6),
            2 to setOf(4, 1),
            3 to setOf(4, 2),
            4 to setOf(3, 0, 5),
            5 to setOf(4, 3, 0),
            6 to setOf(2, 1)
        )
        val maitriScore = when {
            gLord == bLord -> 5.0
            bLord in (friends[gLord] ?: emptySet()) && gLord in (friends[bLord] ?: emptySet()) -> 5.0
            bLord in (friends[gLord] ?: emptySet()) || gLord in (friends[bLord] ?: emptySet()) -> 4.0
            else -> 1.5
        }

        // 6. Gana (6 pts) - 0:Deva, 1:Manushya, 2:Rakshasa
        val ganaMap = intArrayOf(0, 1, 2, 1, 0, 1, 0, 0, 2, 2, 1, 1, 0, 2, 0, 2, 0, 2, 2, 1, 1, 0, 2, 2, 1, 1, 0)
        val gGana = ganaMap[gNak]
        val bGana = ganaMap[bNak]
        val ganaScore = when {
            gGana == bGana -> 6.0
            (gGana == 0 && bGana == 1) || (gGana == 1 && bGana == 0) -> 5.0
            (gGana == 2 && bGana == 0) || (gGana == 0 && bGana == 2) -> 1.0
            else -> 0.0
        }

        // 7. Bhakoot (7 pts) - distance between moon rashis (1-based 1..12)
        val distGtoB = ((bRashi - gRashi).mod(12)) + 1
        val badBhakoot = distGtoB in setOf(2, 5, 6, 8, 9, 12)
        val bhakootScore = if (badBhakoot && gLord != bLord) 0.0 else 7.0
        val bhakootDosha = bhakootScore == 0.0

        // 8. Nadi (8 pts) - Adi(0), Madhya(1), Antya(2)
        val nadiMap = intArrayOf(
            0, 1, 2, 2, 1, 0, 0, 1, 2,
            2, 1, 0, 0, 1, 2, 2, 1, 0,
            0, 1, 2, 2, 1, 0, 0, 1, 2
        )
        val nadiSame = nadiMap[gNak] == nadiMap[bNak]
        val nadiScore = if (nadiSame) 0.0 else 8.0

        val kootas = listOf(
            KootaScore(LocalizedText("वर्ण (Varna)", "Varna"), 1.0, varnaScore, LocalizedText("स्वभाव एवं कार्य-सामंजस्य", "Temperament & spiritual affinity")),
            KootaScore(LocalizedText("वश्य (Vashya)", "Vashya"), 2.0, vashyaScore, LocalizedText("पारस्परिक आकर्षण व सहयोग", "Mutual attraction & harmony")),
            KootaScore(LocalizedText("तारा (Tara)", "Tara"), 3.0, taraScore, LocalizedText("स्वास्थ्य एवं भाग्य अनुकूलता", "Wellbeing & destiny alignment")),
            KootaScore(LocalizedText("योनि (Yoni)", "Yoni"), 4.0, yoniScore, LocalizedText("दांपत्य एवं प्रकृति अनुकूलता", "Intimate & biological compatibility")),
            KootaScore(LocalizedText("ग्रहमैत्री (Graha Maitri)", "Graha Maitri"), 5.0, maitriScore, LocalizedText("मानसिक व वैचारिक मित्रता", "Mental harmony & planetary friendship")),
            KootaScore(LocalizedText("गण (Gana)", "Gana"), 6.0, ganaScore, LocalizedText("दैनिक आचरण व व्यवहार", "Behavioral & social temperament")),
            KootaScore(LocalizedText("भकूट (Bhakoot)", "Bhakoot"), 7.0, bhakootScore, LocalizedText("परिवार एवं आर्थिक समृद्धि", "Family & prosperity alignment")),
            KootaScore(LocalizedText("नाड़ी (Nadi)", "Nadi"), 8.0, nadiScore, LocalizedText("संतान व स्वास्थ्य अनुकूलता", "Vitality & progeny compatibility"))
        )

        val total = kootas.sumOf { it.obtainedScore }
        val verdict = when {
            total >= 28.0 -> LocalizedText("उत्तम मिलान (${formatScore(total)} / 36 गुण)", "Excellent Match (${formatScore(total)} / 36)")
            total >= 18.0 -> LocalizedText("मध्यम / शुभ मिलान (${formatScore(total)} / 36 गुण)", "Good / Acceptable Match (${formatScore(total)} / 36)")
            else -> LocalizedText("सामान्य से कम (${formatScore(total)} / 36 गुण) — विद्वान से परामर्श लें", "Low Score (${formatScore(total)} / 36) — Consult Scholar")
        }

        val manglikNote = when {
            groom.manglikAnalysis.isManglikFromLagna && bride.manglikAnalysis.isManglikFromLagna ->
                LocalizedText("दोनों कुण्डलियां मांगलिक हैं — पारंपरिक रूप से मांगलिक संतुलन उपस्थित है।", "Both charts show Manglik placement — traditionally considered balanced.")
            !groom.manglikAnalysis.isManglikFromLagna && !bride.manglikAnalysis.isManglikFromLagna ->
                LocalizedText("दोनों कुण्डलियों में लग्न से मांगलिक दोष नहीं है।", "Neither chart has Manglik Dosha from Lagna.")
            else ->
                LocalizedText("एक कुण्डली मांगलिक व दूसरी अमांगलिक है — विवाह पूर्व योग्य आचार्य से परिहार अवश्य जांचें।", "One chart is Manglik and the other is non-Manglik — verify traditional cancellations.")
        }

        return GunaMilanResult(
            groomName = groom.birthDetails.name,
            brideName = bride.birthDetails.name,
            totalScore = total,
            maxTotalScore = 36.0,
            kootas = kootas,
            compatibilityVerdict = verdict,
            manglikComparisonNote = manglikNote,
            nadiDoshaPresent = nadiSame,
            bhakootDoshaPresent = bhakootDosha
        )
    }

    private fun formatScore(score: Double): String =
        if (score % 1.0 == 0.0) score.toInt().toString() else String.format(Locale.US, "%.1f", score)
}
