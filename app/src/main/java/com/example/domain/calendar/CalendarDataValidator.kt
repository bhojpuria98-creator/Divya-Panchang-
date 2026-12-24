package com.example.domain.calendar

import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.model.*

/**
 * Validates generated calendar data invariants across 1000–3000 AD:
 * - Exact day counts & leap-year boundaries
 * - ISO date uniqueness & chronological continuity
 * - Astronomical limb bounds (Tithi 1..30, Nakshatra 1..27, Yoga 1..27, Karana 1..60, Sunrise < Sunset)
 * - Lunar cycle counts (Ekadashi, Pradosh, Purnima, Amavasya)
 * - Strict separation of Historical/Future calculated markers vs Verified 1900–2100 observances
 */
object CalendarDataValidator {

    fun validateYear(
        year: Int,
        days: List<CalendarDaySummary>,
        festivals: List<HinduFestival>
    ): YearValidationReport {
        val issues = mutableListOf<String>()
        val expectedDays = DateTimeUtil.daysInYear(year)
        val expectedEra = EraRuleMode.forYear(year)
        val expectedBaseConfidence = when {
            year in DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR ->
                CalculationConfidence.HIGH_VERIFIED
            year in 1583..2500 -> CalculationConfidence.MEDIUM_CALCULATED
            else -> CalculationConfidence.LOW_DELTA_T_UNCERTAIN
        }

        if (year !in DateTimeUtil.MIN_YEAR..DateTimeUtil.MAX_YEAR) {
            issues.add("Year $year out of supported range 1000..3000")
        }

        if (days.size != expectedDays) {
            issues.add("Day count mismatch for $year: got ${days.size}, expected $expectedDays")
        }

        var prevIso: String? = null
        val seenDates = HashSet<String>(expectedDays + 16)
        for (d in days) {
            if (!seenDates.add(d.isoDate)) {
                issues.add("Duplicate date ${d.isoDate}")
                break
            }
            if (prevIso != null && d.isoDate <= prevIso) {
                issues.add("Non-monotonic date order: $prevIso -> ${d.isoDate}")
                break
            }
            prevIso = d.isoDate

            if (!d.validationPassed) {
                issues.add("Day astronomical invariant failed on ${d.isoDate}")
                break
            }
            if (d.tithiNumber !in 1..30 || d.nakshatraNumber !in 1..27 || d.yogaNumber !in 1..27 || d.karanaNumber !in 1..60) {
                issues.add("Out-of-bounds panchang index on ${d.isoDate}")
                break
            }
            if (d.eraRuleMode != expectedEra) {
                issues.add("EraRuleMode mismatch on ${d.isoDate}: ${d.eraRuleMode} != $expectedEra")
                break
            }
        }

        fun countDistinctEvents(predicate: (CalendarDaySummary) -> Boolean): Int {
            var count = 0
            var inEvent = false
            for (d in days) {
                val active = predicate(d)
                if (active && !inEvent) {
                    count++
                }
                inEvent = active
            }
            return count
        }

        val ekadashis = days.count { it.isEkadashi }
        val pradosh = days.count { it.isPradosh }
        val purnimas = days.count { it.isPurnima }
        val amavasyas = days.count { it.isAmavasya }

        val distinctEkadashis = countDistinctEvents { it.isEkadashi }
        val distinctPurnimas = countDistinctEvents { it.isPurnima }
        val distinctAmavasyas = countDistinctEvents { it.isAmavasya }

        if (distinctEkadashis !in 23..27 || ekadashis !in 23..30) {
            issues.add("Unexpected Ekadashi count in $year: days=$ekadashis, cycles=$distinctEkadashis")
        }
        if (pradosh !in 19..28) {
            issues.add("Unexpected Pradosh count in $year: $pradosh")
        }
        if (distinctPurnimas !in 12..13 || purnimas !in 12..16) {
            issues.add("Unexpected Purnima count in $year: days=$purnimas, cycles=$distinctPurnimas")
        }
        if (distinctAmavasyas !in 12..13 || amavasyas !in 12..16) {
            issues.add("Unexpected Amavasya count in $year: days=$amavasyas, cycles=$distinctAmavasyas")
        }

        // Verify strict separation: Historical (<1900) and Future (>2100) never claim HIGH_VERIFIED or non-projection
        if (expectedEra != EraRuleMode.VERIFIED_CORE_1900_2100) {
            val fabricated = festivals.firstOrNull { !it.isCalculatedProjection || it.confidence == CalculationConfidence.HIGH_VERIFIED }
            if (fabricated != null) {
                issues.add("Uncertain era $year fabricated non-projection festival ${fabricated.id}")
            }
        }

        return YearValidationReport(
            year = year,
            daysValidated = days.size,
            expectedDays = expectedDays,
            ekadashiCount = ekadashis,
            pradoshCount = pradosh,
            purnimaCount = purnimas,
            amavasyaCount = amavasyas,
            festivalCount = festivals.size,
            eraRuleMode = expectedEra,
            confidence = expectedBaseConfidence,
            passed = issues.isEmpty(),
            issues = issues
        )
    }
}
