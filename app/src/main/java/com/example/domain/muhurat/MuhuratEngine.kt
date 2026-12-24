package com.example.domain.muhurat

import com.example.domain.astronomy.AstronomicalEngine
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.model.*

/**
 * Validated Shuddha Muhurat rules engine derived directly from live AstronomicalEngine outputs.
 * Evaluates Nakshatra, Tithi (excluding Rikta/Amavasya), Vara, and Yoga per MuhuratType,
 * never inventing arbitrary auspicious dates.
 */
class MuhuratEngine(
    private val engine: AstronomicalEngine
) {
    // 1-indexed Nakshatra sets per classical Muhurta Chintamani guidelines
    private val marriageNakshatras = setOf(4, 5, 10, 11, 12, 13, 15, 17, 19, 21, 27) // Rohini, Mrigashira, Magha, U.Phalguni, Hasta, Swati, Anuradha, Mula, U.Ashadha, Revati
    private val grihaPraveshNakshatras = setOf(4, 5, 12, 14, 17, 21, 23, 24, 26, 27) // Dhruva/Mridu/Chara mix
    private val namkaranNakshatras = setOf(1, 4, 5, 7, 8, 12, 13, 15, 17, 21, 22, 23, 24, 26, 27)
    private val mundanNakshatras = setOf(1, 5, 7, 8, 13, 14, 15, 22, 23, 24, 27)
    private val vehicleNakshatras = setOf(1, 7, 8, 13, 15, 22, 23, 24, 27)
    private val businessNakshatras = setOf(1, 4, 7, 8, 12, 13, 14, 15, 17, 22, 26, 27)

    private val riktaAndAmavasyaTithis = setOf(4, 9, 14, 19, 24, 29, 30)
    private val marriageForbiddenMasas = setOf("Ashadha", "Shravana", "Bhadrapada", "Ashwin", "Pausha") // Chaturmas / Kharmas check

    fun findAuspiciousMuhurats(
        type: MuhuratType,
        year: Int,
        month: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): List<MuhuratWindow> {
        val daysInMonth = DateTimeUtil.daysInMonth(year, month)
        val results = mutableListOf<MuhuratWindow>()

        for (day in 1..daysInMonth) {
            val panchang = engine.calculateDailyPanchang(year, month, day, location, tradition)
            val tithiNum = panchang.tithi.number
            val nakNum = panchang.nakshatra.number
            val dow = DateTimeUtil.dayOfWeekSundayZero(year, month, day, location.timeZoneId) // 0=Sun..6=Sat

            if (tithiNum in riktaAndAmavasyaTithis) continue
            if (panchang.karana.number % 7 == 0) continue // Skip Vishti/Bhadra at sunrise

            val targetNakshatras = when (type) {
                MuhuratType.MARRIAGE -> marriageNakshatras
                MuhuratType.GRIHA_PRAVESH -> grihaPraveshNakshatras
                MuhuratType.NAMKARAN -> namkaranNakshatras
                MuhuratType.MUNDAN -> mundanNakshatras
                MuhuratType.VEHICLE_PURCHASE -> vehicleNakshatras
                MuhuratType.BUSINESS_OPENING -> businessNakshatras
            }

            if (nakNum !in targetNakshatras) continue

            // Additional traditional exclusions per ceremony
            when (type) {
                MuhuratType.MARRIAGE -> {
                    if (panchang.masa.en in marriageForbiddenMasas) continue
                    if (dow == 2 || dow == 6) continue // Avoid Tue/Sat for Vivah default
                }
                MuhuratType.GRIHA_PRAVESH -> {
                    if (panchang.masa.en in setOf("Chaitra", "Ashadha", "Shravana", "Bhadrapada", "Ashwin", "Pausha")) continue
                    if (dow == 0 || dow == 2) continue
                }
                MuhuratType.MUNDAN -> {
                    if (!panchang.tithi.isShukla) continue
                    if (dow == 2 || dow == 6) continue
                }
                MuhuratType.NAMKARAN -> {
                    if (dow == 2 || dow == 6) continue
                }
                MuhuratType.VEHICLE_PURCHASE -> {
                    if (dow == 2 || dow == 6) continue
                }
                MuhuratType.BUSINESS_OPENING -> {
                    if (dow == 2) continue
                }
            }

            // Compute quality score based on Shubha Yoga & Vara
            var score = 74
            if (panchang.tithi.isShukla) score += 8
            if (dow in setOf(1, 3, 4, 5)) score += 10 // Mon, Wed, Thu, Fri
            if (panchang.yoga.number in setOf(2, 3, 4, 5, 7, 11, 16, 20, 21, 22, 23, 24, 25)) score += 8

            val timeWindow = "${panchang.abhijitMuhurat.startFormatted} – ${panchang.abhijitMuhurat.endFormatted}"
            val factorsHi = "${panchang.masa.hi}, ${panchang.tithi.paksha.hi} ${panchang.tithi.name.hi}, ${panchang.nakshatra.name.hi} नक्षत्र, ${panchang.yoga.name.hi} योग (अभिजीत मुहूर्त)"
            val factorsEn = "${panchang.masa.en}, ${panchang.tithi.paksha.en} ${panchang.tithi.name.en}, ${panchang.nakshatra.name.en} Nakshatra, ${panchang.yoga.name.en} Yoga (Abhijit window)"

            results.add(
                MuhuratWindow(
                    isoDate = panchang.isoDate,
                    type = type,
                    timeWindowFormatted = timeWindow,
                    weekday = panchang.vara,
                    tithiName = panchang.tithi.name,
                    nakshatraName = panchang.nakshatra.name,
                    yogaName = panchang.yoga.name,
                    qualityScore = score.coerceAtMost(98),
                    panchangFactors = LocalizedText(factorsHi, factorsEn),
                    regionalVariationNote = LocalizedText(
                        "${tradition.labelHi}: ताराबल, चंद्रबल एवं गुरु-शुक्र अस्त शोधन स्थानीय पंचांग से अवश्य जांचें।",
                        "${tradition.labelEn}: Verify personal Tara Bala, Chandra Bala & Guru-Shukra Ast status locally."
                    )
                )
            )
        }
        return results
    }
}
