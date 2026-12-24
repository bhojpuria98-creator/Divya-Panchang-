package com.example.data.repository

import com.example.data.local.db.*
import com.example.domain.astronomy.AstronomicalEngine
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.calendar.CalendarDataValidator
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.model.*
import com.example.domain.muhurat.MuhuratEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

class PanchangRepository(
    private val engine: AstronomicalEngine,
    private val calendarEngine: HinduCalendarEngine,
    private val muhuratEngine: MuhuratEngine,
    private val calendarCacheDao: CalendarCacheDao? = null
) {

    private data class PipelineProgressInternal(
        val isRunning: Boolean = false,
        val progressFraction: Float = 0f,
        val activePhaseLabel: String = "",
        val lastValidationPassed: Boolean = true,
        val lastValidatedSummary: String = ""
    )

    private val _pipelineState = MutableStateFlow(PipelineProgressInternal())

    fun observePipelineStatus(
        location: LocationCity,
        tradition: RegionalTradition
    ): Flow<CalendarPipelineStatus> {
        val dbFlow = calendarCacheDao?.observeCacheStats(location.id, tradition.name)
            ?: flowOf(CalendarCacheStatsRow(0, 0, 0, 0))
        return combine(dbFlow, _pipelineState) { stats, run ->
            CalendarPipelineStatus(
                verifiedCoreYearsCached = stats.verifiedCoreYears,
                totalYearsCached = stats.totalYears,
                totalDaysCached = stats.totalDays,
                totalFestivalsCached = stats.totalFestivals,
                isRunningPipeline = run.isRunning,
                progressFraction = run.progressFraction,
                activePhaseLabel = run.activePhaseLabel,
                lastValidationPassed = run.lastValidationPassed,
                lastValidatedSummary = run.lastValidatedSummary
            )
        }
    }

    suspend fun getDailyPanchang(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): DailyPanchang = withContext(Dispatchers.Default) {
        val (cy, cm, cd) = DateTimeUtil.clampDate(year, month, day)
        val isoDate = DateTimeUtil.toIsoDate(cy, cm, cd)
        calendarCacheDao?.getDailyPanchang(location.id, tradition.name, isoDate)?.let { cached ->
            return@withContext runCatching { cached.toDomain() }.getOrNull() ?: computeAndCacheDaily(cy, cm, cd, location, tradition)
        }
        computeAndCacheDaily(cy, cm, cd, location, tradition)
    }

    private suspend fun computeAndCacheDaily(
        year: Int,
        month: Int,
        day: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): DailyPanchang {
        val computed = engine.calculateDailyPanchang(year, month, day, location, tradition)
        calendarCacheDao?.insertDailyPanchang(
            DailyPanchangCacheEntity.fromDomain(computed, location.id, tradition.name)
        )
        return computed
    }

    suspend fun getTodayPanchang(
        location: LocationCity,
        tradition: RegionalTradition
    ): DailyPanchang = withContext(Dispatchers.Default) {
        val (y, m, d) = DateTimeUtil.todayParts(location.timeZoneId)
        getDailyPanchang(y, m, d, location, tradition)
    }

    /**
     * Lazy-loads month calendar data from Room using composite indexed queries.
     * On cache miss (or if Moonrise/Moonset hasn't been computed yet for the month),
     * computes & validates the month and persists it atomically to Room.
     */
    suspend fun getMonthCalendar(
        year: Int,
        month: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): Pair<List<CalendarDaySummary>, List<HinduFestival>> = withContext(Dispatchers.Default) {
        val (cy, cm, _) = DateTimeUtil.clampDate(year, month, 1)
        val expectedDays = DateTimeUtil.daysInMonth(cy, cm)

        if (calendarCacheDao != null) {
            val cachedDays = calendarCacheDao.getMonthDays(location.id, tradition.name, cy, cm)
            if (cachedDays.size == expectedDays && cachedDays.all { it.hasMoonRiseSetComputed && it.validationPassed }) {
                val cachedFestivals = calendarCacheDao.getMonthFestivals(location.id, tradition.name, cy, cm)
                    .mapNotNull { runCatching { it.toDomain() }.getOrNull() }
                val festsByDate = cachedFestivals.groupBy { it.isoDate }
                val domainDays = cachedDays.map { entity ->
                    entity.toDomain(festsByDate[entity.isoDate].orEmpty())
                }
                return@withContext domainDays to cachedFestivals
            }
        }

        val (days, festivals) = calendarEngine.generateMonthCalendar(
            year = cy,
            month = cm,
            location = location,
            tradition = tradition,
            includeMoonRiseSet = true
        )

        if (calendarCacheDao != null) {
            val dayEntities = days.map {
                CalendarDayCacheEntity.fromDomain(
                    day = it,
                    year = cy,
                    month = cm,
                    locationId = location.id,
                    traditionName = tradition.name,
                    hasMoonRiseSet = true
                )
            }
            val festEntities = festivals.map {
                CalendarFestivalCacheEntity.fromDomain(
                    fest = it,
                    year = cy,
                    locationId = location.id,
                    traditionName = tradition.name
                )
            }
            calendarCacheDao.saveValidatedMonth(
                locationId = location.id,
                traditionName = tradition.name,
                year = cy,
                month = cm,
                days = dayEntities,
                festivals = festEntities
            )
        }
        days to festivals
    }

    /**
     * Two-phase automated calendar generation & validation pipeline:
     * - Phase 1: Verified 1900–2100 AD core dataset (201 years)
     * - Phase 2: Full 1000–3000 AD range extension (2,001 years / 730,850 days)
     */
    suspend fun runAutomatedCalendarPipeline(
        location: LocationCity,
        tradition: RegionalTradition,
        verifiedCoreOnly: Boolean = false
    ): List<YearValidationReport> = withContext(Dispatchers.Default) {
        val reports = mutableListOf<YearValidationReport>()
        val targetYears = if (verifiedCoreOnly) {
            (DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR).toList()
        } else {
            val core = (DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR).toList()
            val historical = (DateTimeUtil.MIN_YEAR until DateTimeUtil.VERIFIED_CORE_START_YEAR).toList()
            val future = ((DateTimeUtil.VERIFIED_CORE_END_YEAR + 1)..DateTimeUtil.MAX_YEAR).toList()
            core + historical + future
        }

        val existingValidated = calendarCacheDao?.getValidatedYears(location.id, tradition.name)?.toSet() ?: emptySet()
        val totalCount = targetYears.size.coerceAtLeast(1)

        _pipelineState.value = PipelineProgressInternal(
            isRunning = true,
            progressFraction = 0f,
            activePhaseLabel = "Phase 1/2: 1900–2100 AD Verified Core",
            lastValidationPassed = true,
            lastValidatedSummary = ""
        )

        var processed = 0
        var allPassed = true

        for (yr in targetYears) {
            val phaseLabel = if (yr in DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR) {
                "Phase 1/2: 1900–2100 AD ($yr)"
            } else if (yr < 1900) {
                "Phase 2/2: Historical 1000–1899 AD ($yr)"
            } else {
                "Phase 2/2: Future 2101–3000 AD ($yr)"
            }

            if (yr !in existingValidated) {
                val (days, festivals) = calendarEngine.generateYearCalendar(
                    year = yr,
                    location = location,
                    tradition = tradition,
                    includeMoonRiseSet = false
                )
                val report = CalendarDataValidator.validateYear(yr, days, festivals)
                reports.add(report)
                if (!report.passed) allPassed = false

                if (calendarCacheDao != null) {
                    val dayEntities = days.map { day ->
                        val (_, m, _) = DateTimeUtil.parseIsoDate(day.isoDate)
                        CalendarDayCacheEntity.fromDomain(
                            day = day,
                            year = yr,
                            month = m,
                            locationId = location.id,
                            traditionName = tradition.name,
                            hasMoonRiseSet = false
                        )
                    }
                    val festEntities = festivals.map { fest ->
                        CalendarFestivalCacheEntity.fromDomain(
                            fest = fest,
                            year = yr,
                            locationId = location.id,
                            traditionName = tradition.name
                        )
                    }
                    val phaseTag = if (yr in DateTimeUtil.VERIFIED_CORE_START_YEAR..DateTimeUtil.VERIFIED_CORE_END_YEAR) {
                        "VERIFIED_1900_2100"
                    } else {
                        "EXTENDED_1000_3000"
                    }
                    val manifest = CalendarYearManifestEntity(
                        manifestId = "${location.id}|${tradition.name}|$yr",
                        locationId = location.id,
                        traditionName = tradition.name,
                        year = yr,
                        datasetPhase = phaseTag,
                        dayCount = days.size,
                        festivalCount = festivals.size,
                        ekadashiCount = report.ekadashiCount,
                        pradoshCount = report.pradoshCount,
                        validationPassed = report.passed,
                        eraRuleModeName = report.eraRuleMode.name,
                        confidenceName = report.confidence.name
                    )
                    calendarCacheDao.saveValidatedYear(
                        locationId = location.id,
                        traditionName = tradition.name,
                        year = yr,
                        days = dayEntities,
                        festivals = festEntities,
                        manifest = manifest
                    )
                }
            }

            processed++
            if (processed % 5 == 0 || processed == totalCount) {
                _pipelineState.value = PipelineProgressInternal(
                    isRunning = processed < totalCount,
                    progressFraction = processed.toFloat() / totalCount.toFloat(),
                    activePhaseLabel = phaseLabel,
                    lastValidationPassed = allPassed,
                    lastValidatedSummary = if (processed == totalCount) {
                        val rangeLabel = if (verifiedCoreOnly) "1900–2100 AD" else "1000–3000 AD"
                        "$rangeLabel: $totalCount yrs validated (${if (allPassed) "PASS" else "ISSUES"})"
                    } else {
                        ""
                    }
                )
            }
        }
        reports
    }

    suspend fun getUpcomingFestivals(
        fromYear: Int,
        fromMonth: Int,
        fromDay: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): List<HinduFestival> = withContext(Dispatchers.Default) {
        val (cy, cm, cd) = DateTimeUtil.clampDate(fromYear, fromMonth, fromDay)
        val startIso = DateTimeUtil.toIsoDate(cy, cm, cd)
        val collected = mutableListOf<HinduFestival>()
        var y = cy
        var m = cm
        repeat(3) {
            if (y <= DateTimeUtil.MAX_YEAR) {
                val (_, monthFests) = getMonthCalendar(y, m, location, tradition)
                collected.addAll(monthFests.filter { it.isoDate >= startIso })
            }
            m++
            if (m > 12) {
                m = 1
                y++
            }
        }
        collected.sortedBy { it.isoDate }
    }

    suspend fun getMuhuratWindows(
        type: MuhuratType,
        year: Int,
        month: Int,
        location: LocationCity,
        tradition: RegionalTradition
    ): List<MuhuratWindow> = withContext(Dispatchers.Default) {
        val (cy, cm, _) = DateTimeUtil.clampDate(year, month, 1)
        muhuratEngine.findAuspiciousMuhurats(type, cy, cm, location, tradition)
    }
}
