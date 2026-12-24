package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.PanchangRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.model.*
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CalendarUiState(
    val isLoading: Boolean = true,
    val year: Int = 2027,
    val month: Int = 1,
    val eraRuleMode: EraRuleMode = EraRuleMode.VERIFIED_CORE_1900_2100,
    val confidence: CalculationConfidence = CalculationConfidence.HIGH_VERIFIED,
    val days: List<CalendarDaySummary> = emptyList(),
    val monthFestivals: List<HinduFestival> = emptyList(),
    val selectedCategory: FestivalCategory? = null,
    val selectedDay: CalendarDaySummary? = null,
    val selectedFestival: HinduFestival? = null,
    val pipelineStatus: CalendarPipelineStatus = CalendarPipelineStatus(),
    val preferences: UserPreferences = UserPreferences(),
    val reminderFeedback: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val panchangRepository: PanchangRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _year = MutableStateFlow(2027)
    private val _month = MutableStateFlow(1)
    private val _selectedCategory = MutableStateFlow<FestivalCategory?>(null)
    private val _selectedDay = MutableStateFlow<CalendarDaySummary?>(null)
    private val _selectedFestival = MutableStateFlow<HinduFestival?>(null)
    private val _reminderFeedback = MutableStateFlow<String?>(null)

    private var pipelineJob: Job? = null

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefsRepository.preferencesFlow,
                _year,
                _month,
                _selectedCategory
            ) { prefs, y, m, cat ->
                Quad(prefs, y, m, cat)
            }.collectLatest { (prefs, y, m, cat) ->
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        year = y,
                        month = m,
                        eraRuleMode = EraRuleMode.forYear(y),
                        confidence = DrikGanitaEngine.confidenceForYear(y, isRegionDependentEvent = false)
                    )
                }
                val (days, festivals) = panchangRepository.getMonthCalendar(
                    y, m, prefs.location, prefs.tradition
                )
                val filteredFestivals = if (cat == null) {
                    festivals
                } else {
                    festivals.filter { it.category == cat }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        year = y,
                        month = m,
                        eraRuleMode = EraRuleMode.forYear(y),
                        confidence = DrikGanitaEngine.confidenceForYear(y, isRegionDependentEvent = false),
                        days = days,
                        monthFestivals = filteredFestivals,
                        selectedCategory = cat,
                        preferences = prefs
                    )
                }
            }
        }

        viewModelScope.launch {
            prefsRepository.preferencesFlow
                .map { it.location to it.tradition }
                .distinctUntilChanged()
                .flatMapLatest { (loc, trad) ->
                    panchangRepository.observePipelineStatus(loc, trad)
                }
                .collect { status ->
                    _uiState.update { it.copy(pipelineStatus = status) }
                }
        }

        viewModelScope.launch {
            _selectedDay.collect { day ->
                _uiState.update { it.copy(selectedDay = day) }
            }
        }

        viewModelScope.launch {
            _selectedFestival.collect { fest ->
                _uiState.update { it.copy(selectedFestival = fest) }
            }
        }

        viewModelScope.launch {
            _reminderFeedback.collect { msg ->
                _uiState.update { it.copy(reminderFeedback = msg) }
            }
        }
    }

    fun setYearMonth(year: Int, month: Int) {
        _year.value = DateTimeUtil.clampYear(year)
        _month.value = month.coerceIn(1, 12)
    }

    fun shiftYear(delta: Int) {
        _year.value = DateTimeUtil.clampYear(_year.value + delta)
    }

    fun jumpToToday() {
        val (y, m, _) = DateTimeUtil.todayParts(_uiState.value.preferences.location.timeZoneId)
        _year.value = DateTimeUtil.clampYear(y)
        _month.value = m
    }

    fun nextMonth() {
        val m = _month.value
        if (m == 12) {
            if (_year.value < DateTimeUtil.MAX_YEAR) {
                _year.value = _year.value + 1
                _month.value = 1
            }
        } else {
            _month.value = m + 1
        }
    }

    fun previousMonth() {
        val m = _month.value
        if (m == 1) {
            if (_year.value > DateTimeUtil.MIN_YEAR) {
                _year.value = _year.value - 1
                _month.value = 12
            }
        } else {
            _month.value = m - 1
        }
    }

    fun selectCategory(category: FestivalCategory?) {
        _selectedCategory.value = category
    }

    fun openDayDetail(day: CalendarDaySummary?) {
        _selectedDay.value = day
    }

    fun openFestivalDetail(festival: HinduFestival?) {
        _selectedFestival.value = festival
    }

    fun runAutomatedPipeline(verifiedCoreOnly: Boolean) {
        if (pipelineJob?.isActive == true) return
        val prefs = _uiState.value.preferences
        pipelineJob = viewModelScope.launch {
            panchangRepository.runAutomatedCalendarPipeline(
                location = prefs.location,
                tradition = prefs.tradition,
                verifiedCoreOnly = verifiedCoreOnly
            )
        }
    }

    fun scheduleFestivalReminder(festival: HinduFestival) {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            val (y, m, d) = DateTimeUtil.parseIsoDate(festival.isoDate)
            val cal = DateTimeUtil.createCalendar(y, m, d, 6, 0, prefs.location.timeZoneId)
            val triggerMillis = cal.timeInMillis

            val item = ReminderItem(
                title = festival.title.get(prefs.language),
                message = "${festival.tithiSummary.get(prefs.language)} • ${festival.description.get(prefs.language)}",
                triggerAtMillis = triggerMillis,
                type = when (festival.category) {
                    FestivalCategory.EKADASHI -> ReminderType.EKADASHI
                    FestivalCategory.PRADOSH -> ReminderType.PRADOSH
                    else -> ReminderType.FESTIVAL
                },
                isEnabled = true,
                relatedFestivalId = festival.id
            )
            val id = reminderRepository.addReminder(item)
            reminderScheduler.scheduleReminderAlarm(item.copy(id = id))
            _reminderFeedback.value = if (prefs.language == AppLanguage.HI) {
                "${festival.title.hi} का स्मरण सहेजा गया (${festival.isoDate})"
            } else {
                "Reminder saved for ${festival.title.en} (${festival.isoDate})"
            }
        }
    }

    fun clearReminderFeedback() {
        _reminderFeedback.value = null
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    class Factory(
        private val panchangRepository: PanchangRepository,
        private val prefsRepository: UserPreferencesRepository,
        private val reminderRepository: ReminderRepository,
        private val reminderScheduler: ReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CalendarViewModel(panchangRepository, prefsRepository, reminderRepository, reminderScheduler) as T
    }
}
