package com.example.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MantraRepository
import com.example.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale

data class MantraUiState(
    val preferences: UserPreferences = UserPreferences(),
    val items: List<MantraItem> = emptyList(),
    val selectedCategory: MantraCategory? = null,
    val favoritesOnly: Boolean = false,
    val searchQuery: String = "",
    val activeMantra: MantraItem? = null,
    val repeatTarget: RepeatTarget = RepeatTarget.ONE_HUNDRED_EIGHT,
    val currentJapaCount: Int = 0,
    val isSpeaking: Boolean = false,
    val ttsReady: Boolean = false
)

class MantraViewModel(
    application: Application,
    private val mantraRepository: MantraRepository,
    private val prefsRepository: UserPreferencesRepository
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val _selectedCategory = MutableStateFlow<MantraCategory?>(null)
    private val _favoritesOnly = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _activeMantraId = MutableStateFlow<String?>(null)
    private val _repeatTarget = MutableStateFlow(RepeatTarget.ONE_HUNDRED_EIGHT)
    private val _currentJapaCount = MutableStateFlow(0)
    private val _isSpeaking = MutableStateFlow(false)
    private val _ttsReady = MutableStateFlow(false)

    private var tts: TextToSpeech? = null

    val uiState: StateFlow<MantraUiState> = combine(
        prefsRepository.preferencesFlow,
        mantraRepository.mantrasFlow,
        _selectedCategory,
        _favoritesOnly,
        _searchQuery
    ) { prefs, allItems, cat, favOnly, query ->
        val q = query.trim().lowercase()
        val filtered = allItems.filter { item ->
            val catOk = cat == null || item.category == cat
            val favOk = !favOnly || item.isFavorite
            val searchOk = q.isEmpty() ||
                item.titleHi.lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q) ||
                item.deityHi.lowercase().contains(q) ||
                item.deityEn.lowercase().contains(q) ||
                item.devanagariText.lowercase().contains(q)
            catOk && favOk && searchOk
        }
        Triple(prefs, allItems, filtered)
    }.combine(
        combine(_activeMantraId, _repeatTarget, _currentJapaCount, _isSpeaking, _ttsReady) { id, target, count, speaking, ready ->
            listOf(id, target, count, speaking, ready)
        }
    ) { (prefs, allItems, filtered), extras ->
        val activeId = extras[0] as String?
        val target = extras[1] as RepeatTarget
        val count = extras[2] as Int
        val speaking = extras[3] as Boolean
        val ready = extras[4] as Boolean
        MantraUiState(
            preferences = prefs,
            items = filtered,
            selectedCategory = _selectedCategory.value,
            favoritesOnly = _favoritesOnly.value,
            searchQuery = _searchQuery.value,
            activeMantra = allItems.firstOrNull { it.id == activeId },
            repeatTarget = target,
            currentJapaCount = count,
            isSpeaking = speaking,
            ttsReady = ready
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MantraUiState())

    init {
        tts = TextToSpeech(application, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val hiResult = tts?.setLanguage(Locale("hi", "IN"))
            val supported = hiResult != TextToSpeech.LANG_MISSING_DATA &&
                hiResult != TextToSpeech.LANG_NOT_SUPPORTED
            if (!supported) {
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(0.85f)
            _ttsReady.value = true
        }
    }

    fun selectCategory(category: MantraCategory?) {
        _selectedCategory.value = category
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun openMantra(item: MantraItem?) {
        stopRecitation()
        _activeMantraId.value = item?.id
        _currentJapaCount.value = 0
    }

    fun selectRepeatTarget(target: RepeatTarget) {
        _repeatTarget.value = target
    }

    fun incrementJapa() {
        val next = _currentJapaCount.value + 1
        _currentJapaCount.value = next
        val active = uiState.value.activeMantra ?: return
        viewModelScope.launch {
            mantraRepository.updateRepeatCount(active.id, next, active.isFavorite)
        }
    }

    fun resetJapa() {
        _currentJapaCount.value = 0
    }

    fun toggleFavorite(item: MantraItem) {
        viewModelScope.launch {
            mantraRepository.toggleFavorite(item.id, item.isFavorite, item.lastRepeatCount)
        }
    }

    fun toggleRecitation(item: MantraItem) {
        if (_isSpeaking.value) {
            stopRecitation()
        } else if (_ttsReady.value) {
            tts?.speak(item.devanagariText, TextToSpeech.QUEUE_FLUSH, null, item.id)
            _isSpeaking.value = true
        }
    }

    fun stopRecitation() {
        tts?.stop()
        _isSpeaking.value = false
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    class Factory(
        private val application: Application,
        private val mantraRepository: MantraRepository,
        private val prefsRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MantraViewModel(application, mantraRepository, prefsRepository) as T
    }
}
