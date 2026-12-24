package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.KundliRepository
import com.example.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ChartStyle { NORTH_INDIAN, SOUTH_INDIAN }

data class KundliUiState(
    val preferences: UserPreferences = UserPreferences(),
    val activeChart: KundliChart? = null,
    val chartStyle: ChartStyle = ChartStyle.NORTH_INDIAN,
    val savedKundlis: List<SavedKundliRecord> = emptyList(),
    val gunaMilanResult: GunaMilanResult? = null,
    val isCalculating: Boolean = false,
    val statusMessage: String? = null
)

class KundliViewModel(
    private val kundliRepository: KundliRepository,
    private val prefsRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KundliUiState())
    val uiState: StateFlow<KundliUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefsRepository.preferencesFlow,
                kundliRepository.savedKundlis
            ) { prefs, saved -> prefs to saved }.collect { (prefs, saved) ->
                _uiState.update { it.copy(preferences = prefs, savedKundlis = saved) }
            }
        }
    }

    fun generateKundli(birth: BirthDetails) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculating = true) }
            val chart = withContext(Dispatchers.Default) {
                kundliRepository.calculateChart(birth)
            }
            _uiState.update { it.copy(activeChart = chart, isCalculating = false) }
        }
    }

    fun loadSavedKundli(record: SavedKundliRecord) {
        generateKundli(
            BirthDetails(
                name = record.name,
                year = record.year,
                month = record.month,
                day = record.day,
                hour24 = record.hour24,
                minute = record.minute,
                cityName = record.cityName,
                latitude = record.latitude,
                longitude = record.longitude,
                timeZoneId = record.timeZoneId
            )
        )
    }

    fun saveActiveChart() {
        val chart = _uiState.value.activeChart ?: return
        viewModelScope.launch {
            kundliRepository.saveChart(chart)
            val hi = _uiState.value.preferences.language == AppLanguage.HI
            _uiState.update {
                it.copy(
                    statusMessage = if (hi) "${chart.birthDetails.name} की कुण्डली सुरक्षित की गई।"
                    else "Kundli saved locally for ${chart.birthDetails.name}."
                )
            }
        }
    }

    fun deleteSavedKundli(id: Long) {
        viewModelScope.launch {
            kundliRepository.deleteKundli(id)
        }
    }

    fun toggleChartStyle(style: ChartStyle) {
        _uiState.update { it.copy(chartStyle = style) }
    }

    fun computeGunaMilan(groomBirth: BirthDetails, brideBirth: BirthDetails) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculating = true) }
            val result = withContext(Dispatchers.Default) {
                val gChart = kundliRepository.calculateChart(groomBirth)
                val bChart = kundliRepository.calculateChart(brideBirth)
                kundliRepository.calculateGunaMilan(gChart, bChart)
            }
            _uiState.update { it.copy(gunaMilanResult = result, isCalculating = false) }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    class Factory(
        private val kundliRepository: KundliRepository,
        private val prefsRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            KundliViewModel(kundliRepository, prefsRepository) as T
    }
}
