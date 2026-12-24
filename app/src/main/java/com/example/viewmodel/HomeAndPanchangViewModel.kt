package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.PanchangRepository
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface PanchangUiState {
    data object Loading : PanchangUiState
    data class Success(
        val panchang: DailyPanchang,
        val nextFestival: HinduFestival?,
        val nextEkadashi: HinduFestival?,
        val preferences: UserPreferences
    ) : PanchangUiState
    data class Error(val message: String) : PanchangUiState
}

class HomeAndPanchangViewModel(
    private val panchangRepository: PanchangRepository,
    private val prefsRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedDateIso = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow<PanchangUiState>(PanchangUiState.Loading)
    val uiState: StateFlow<PanchangUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefsRepository.preferencesFlow,
                selectedDateIso
            ) { prefs, dateIso -> prefs to dateIso }
                .collectLatest { (prefs, dateIso) ->
                    loadPanchang(prefs, dateIso)
                }
        }
    }

    private suspend fun loadPanchang(prefs: UserPreferences, dateIso: String?) {
        _uiState.value = PanchangUiState.Loading
        runCatching {
            val (y, m, d) = if (dateIso != null) {
                DateTimeUtil.parseIsoDate(dateIso)
            } else {
                DateTimeUtil.todayParts(prefs.location.timeZoneId)
            }
            val panchang = panchangRepository.getDailyPanchang(y, m, d, prefs.location, prefs.tradition)
            val upcoming = panchangRepository.getUpcomingFestivals(y, m, d, prefs.location, prefs.tradition)
            val nextFest = upcoming.firstOrNull {
                it.category != FestivalCategory.EKADASHI && it.category != FestivalCategory.PRADOSH
            } ?: upcoming.firstOrNull()
            val nextEkadashi = upcoming.firstOrNull { it.category == FestivalCategory.EKADASHI }

            PanchangUiState.Success(
                panchang = panchang,
                nextFestival = nextFest,
                nextEkadashi = nextEkadashi,
                preferences = prefs
            )
        }.onSuccess {
            _uiState.value = it
        }.onFailure { err ->
            _uiState.value = PanchangUiState.Error(err.localizedMessage ?: "Panchang calculation error")
        }
    }

    fun selectDate(year: Int, month: Int, day: Int) {
        val (cy, cm, cd) = DateTimeUtil.clampDate(year, month, day)
        selectedDateIso.value = DateTimeUtil.toIsoDate(cy, cm, cd)
    }

    fun shiftDateBy(days: Int) {
        val success = _uiState.value as? PanchangUiState.Success ?: return
        selectedDateIso.value = DateTimeUtil.addDays(
            success.panchang.isoDate,
            days,
            success.preferences.location.timeZoneId
        )
    }

    fun resetToToday() {
        selectedDateIso.value = null
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val current = prefsRepository.preferencesFlow.first().language
            prefsRepository.setLanguage(if (current == AppLanguage.HI) AppLanguage.EN else AppLanguage.HI)
        }
    }

    class Factory(
        private val panchangRepository: PanchangRepository,
        private val prefsRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeAndPanchangViewModel(panchangRepository, prefsRepository) as T
    }
}
