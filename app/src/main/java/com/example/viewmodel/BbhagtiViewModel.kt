package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.BbhagtiRepository
import com.example.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BbhagtiUiState(
    val preferences: UserPreferences = UserPreferences(),
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val apiKeyMissing: Boolean = false,
    val errorMessage: String? = null,
    val channelInfo: BbhagtiChannelInfo = BbhagtiChannelInfo(),
    val playlists: List<BbhagtiPlaylist> = emptyList(),
    val allVerifiedVideos: List<BbhagtiVideo> = emptyList(),
    val filteredVideos: List<BbhagtiVideo> = emptyList(),
    val favoriteVideos: List<BbhagtiVideo> = emptyList(),
    val recentlyPlayed: List<BbhagtiVideo> = emptyList(),
    val selectedCategory: BbhagtiCategory = BbhagtiCategory.ALL,
    val selectedPlaylistId: String? = null,
    val searchQuery: String = "",
    val activeQueue: List<BbhagtiVideo> = emptyList(),
    val activeQueueIndex: Int = 0
)

class BbhagtiViewModel(
    application: Application,
    private val bbhagtiRepository: BbhagtiRepository,
    private val prefsRepository: UserPreferencesRepository
) : AndroidViewModel(application) {

    private val _selectedCategory = MutableStateFlow(BbhagtiCategory.ALL)
    private val _selectedPlaylistId = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _apiKeyMissing = MutableStateFlow(!bbhagtiRepository.hasValidApiKey())
    private val _channelInfo = MutableStateFlow(BbhagtiChannelInfo())
    private val _activeQueue = MutableStateFlow<List<BbhagtiVideo>>(emptyList())
    private val _activeQueueIndex = MutableStateFlow(0)

    val uiState: StateFlow<BbhagtiUiState> = combine(
        prefsRepository.preferencesFlow,
        bbhagtiRepository.playlistsFlow,
        bbhagtiRepository.videosFlow,
        _selectedCategory,
        _selectedPlaylistId
    ) { prefs, playlists, videos, cat, playlistId ->
        val strictVideos = videos.filter { it.ownerChannelId == BbhagtiChannelInfo.STRICT_CHANNEL_ID }
        val strictPlaylists = playlists.filter { it.ownerChannelId == BbhagtiChannelInfo.STRICT_CHANNEL_ID }
        listOf(prefs, strictPlaylists, strictVideos, cat, playlistId)
    }.combine(
        combine(_searchQuery, _isLoading, _errorMessage, _apiKeyMissing, _channelInfo) { q, loading, err, noKey, info ->
            listOf(q, loading, err, noKey, info)
        }
    ) { base, meta ->
        @Suppress("UNCHECKED_CAST")
        val prefs = base[0] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val playlists = base[1] as List<BbhagtiPlaylist>
        @Suppress("UNCHECKED_CAST")
        val allVideos = base[2] as List<BbhagtiVideo>
        val cat = base[3] as BbhagtiCategory
        val playlistId = base[4] as String?

        val query = (meta[0] as String).trim().lowercase()
        val loading = meta[1] as Boolean
        val err = meta[2] as String?
        val noKey = meta[3] as Boolean
        val info = meta[4] as BbhagtiChannelInfo

        val filtered = allVideos.filter { v ->
            val plMatch = playlistId == null || v.playlistId == playlistId
            val catMatch = when (cat) {
                BbhagtiCategory.ALL -> true
                BbhagtiCategory.SHORTS -> v.isShort
                else -> v.inferredCategory == cat
            }
            val searchMatch = query.isEmpty() ||
                v.title.lowercase().contains(query) ||
                v.description.lowercase().contains(query)
            plMatch && catMatch && searchMatch
        }

        BbhagtiUiState(
            preferences = prefs,
            isLoading = loading,
            isOffline = !isNetworkAvailable(),
            apiKeyMissing = noKey,
            errorMessage = err,
            channelInfo = info,
            playlists = playlists,
            allVerifiedVideos = allVideos,
            filteredVideos = filtered,
            favoriteVideos = allVideos.filter { it.isFavorite },
            recentlyPlayed = allVideos.filter { it.lastPlayedMillis > 0L }.sortedByDescending { it.lastPlayedMillis },
            selectedCategory = cat,
            selectedPlaylistId = playlistId,
            searchQuery = meta[0] as String,
            activeQueue = _activeQueue.value,
            activeQueueIndex = _activeQueueIndex.value
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BbhagtiUiState())

    init {
        refreshChannelCatalogue()
    }

    fun refreshChannelCatalogue() {
        viewModelScope.launch {
            if (!isNetworkAvailable()) {
                _errorMessage.value = null
                return@launch
            }
            _isLoading.value = true
            _errorMessage.value = null
            when (val res = bbhagtiRepository.syncChannelCatalogue()) {
                is BbhagtiRepository.SyncResult.Success -> {
                    _channelInfo.value = res.channelInfo
                    _apiKeyMissing.value = false
                }
                is BbhagtiRepository.SyncResult.ApiKeyMissing -> {
                    _apiKeyMissing.value = true
                }
                is BbhagtiRepository.SyncResult.Error -> {
                    _errorMessage.value = res.message
                }
            }
            _isLoading.value = false
        }
    }

    fun selectCategory(category: BbhagtiCategory) {
        _selectedCategory.value = category
    }

    fun selectPlaylist(playlistId: String?) {
        _selectedPlaylistId.value = playlistId
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(video: BbhagtiVideo) {
        viewModelScope.launch {
            bbhagtiRepository.toggleFavorite(video)
        }
    }

    fun recordPlay(video: BbhagtiVideo) {
        viewModelScope.launch {
            bbhagtiRepository.markPlayed(video)
        }
    }

    fun startPlayAll(shuffle: Boolean): BbhagtiVideo? {
        val list = uiState.value.filteredVideos.ifEmpty { uiState.value.allVerifiedVideos }
        if (list.isEmpty()) return null
        val queue = if (shuffle) list.shuffled() else list
        _activeQueue.value = queue
        _activeQueueIndex.value = 0
        val first = queue.first()
        recordPlay(first)
        return first
    }

    fun nextInQueue(): BbhagtiVideo? {
        val q = _activeQueue.value
        val nextIdx = _activeQueueIndex.value + 1
        if (nextIdx >= q.size) return null
        _activeQueueIndex.value = nextIdx
        val v = q[nextIdx]
        recordPlay(v)
        return v
    }

    fun clearQueue() {
        _activeQueue.value = emptyList()
        _activeQueueIndex.value = 0
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    class Factory(
        private val application: Application,
        private val bbhagtiRepository: BbhagtiRepository,
        private val prefsRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BbhagtiViewModel(application, bbhagtiRepository, prefsRepository) as T
    }
}
