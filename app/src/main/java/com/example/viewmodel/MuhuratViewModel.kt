package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.PanchangRepository
import com.example.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MuhuratUiState(
    val isLoading: Boolean = true,
    val selectedType: MuhuratType = MuhuratType.MARRIAGE,
    val year: Int = 2027,
    val month: Int = 1,
    val windows: List<MuhuratWindow> = emptyList(),
    val preferences: UserPreferences = UserPreferences()
)

class MuhuratViewModel(
    private val panchangRepository: PanchangRepository,
    private val prefsRepository: UserPreferencesRepository
) : ViewModel() {

    private val _type = MutableStateFlow(MuhuratType.MARRIAGE)
    private val _year = MutableStateFlow(2027)
    private val _month = MutableStateFlow(2)

    private val _uiState = MutableStateFlow(MuhuratUiState())
    val uiState: StateFlow<MuhuratUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefsRepository.preferencesFlow,
                _type,
                _year,
                _month
            ) { prefs, t, y, m ->
                Quad(prefs, t, y, m)
            }.collectLatest { (prefs, t, y, m) ->
                _uiState.update { it.copy(isLoading = true, selectedType = t, year = y, month = m, preferences = prefs) }
                val windows = panchangRepository.getMuhuratWindows(t, y, m, prefs.location, prefs.tradition)
                _uiState.update { it.copy(isLoading = false, windows = windows) }
            }
        }
    }

    fun selectType(type: MuhuratType) {
        _type.value = type
    }

    fun nextMonth() {
        if (_month.value == 12) {
            _year.value = (_year.value + 1).coerceAtMost(com.example.domain.astronomy.DateTimeUtil.MAX_YEAR)
            _month.value = 1
        } else {
            _month.value += 1
        }
    }

    fun prevMonth() {
        if (_month.value == 1) {
            _year.value = (_year.value - 1).coerceAtLeast(com.example.domain.astronomy.DateTimeUtil.MIN_YEAR)
            _month.value = 12
        } else {
            _month.value -= 1
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    class Factory(
        private val panchangRepository: PanchangRepository,
        private val prefsRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MuhuratViewModel(panchangRepository, prefsRepository) as T
    }
}
