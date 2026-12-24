package com.example.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.BackupRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.model.*
import com.example.notifications.ReminderScheduler
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val reminders: List<ReminderItem> = emptyList(),
    val statusMessage: String? = null,
    val isBusy: Boolean = false
)

class SettingsViewModel(
    application: Application,
    private val prefsRepository: UserPreferencesRepository,
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler,
    private val backupRepository: BackupRepository
) : AndroidViewModel(application) {

    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isBusy = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        prefsRepository.preferencesFlow,
        reminderRepository.remindersFlow,
        _statusMessage,
        _isBusy
    ) { prefs, reminders, msg, busy ->
        SettingsUiState(
            preferences = prefs,
            reminders = reminders,
            statusMessage = msg,
            isBusy = busy
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(lang) }
    }

    fun setLocation(city: LocationCity) {
        viewModelScope.launch {
            prefsRepository.setLocation(city)
            _statusMessage.value = if (uiState.value.preferences.language == AppLanguage.HI) {
                "स्थान अद्यतन: ${city.nameHi}"
            } else {
                "Location updated: ${city.nameEn}"
            }
        }
    }

    fun setTradition(tradition: RegionalTradition) {
        viewModelScope.launch { prefsRepository.setTradition(tradition) }
    }

    fun setAnimationMode(mode: AnimationMode) {
        viewModelScope.launch { prefsRepository.setAnimationMode(mode) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun updateNotificationPrefs(
        daily: Boolean,
        ekadashi: Boolean,
        pradosh: Boolean,
        festival: Boolean,
        hour: Int,
        minute: Int
    ) {
        viewModelScope.launch {
            prefsRepository.updateNotificationSettings(daily, ekadashi, pradosh, festival, hour, minute)
            if (daily) {
                reminderScheduler.scheduleDailyPanchangWorker(hour, minute)
            } else {
                reminderScheduler.cancelDailyPanchangAlerts()
            }
        }
    }

    fun setBbhagtiVideoNotifEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setBbhagtiVideoNotifEnabled(enabled)
            if (enabled) {
                reminderScheduler.scheduleBbhagtiNewVideoWorker()
            } else {
                reminderScheduler.cancelBbhagtiNewVideoWorker()
            }
            val hi = uiState.value.preferences.language == AppLanguage.HI
            _statusMessage.value = if (enabled) {
                if (hi) "BBHAGTI नए वीडियो सूचनाएं चालू की गईं।" else "BBHAGTI new video alerts enabled."
            } else {
                if (hi) "BBHAGTI नए वीडियो सूचनाएं बंद की गईं।" else "BBHAGTI new video alerts disabled."
            }
        }
    }

    fun sendTestNotification() {
        reminderScheduler.triggerTestPanchangNotificationNow()
        val hi = uiState.value.preferences.language == AppLanguage.HI
        _statusMessage.value = if (hi) "दैनिक पंचांग परीक्षण सूचना भेजी गई।" else "Test daily Panchang notification queued."
    }

    fun checkBbhagtiNewVideoNow() {
        reminderScheduler.triggerTestBbhagtiVideoNotificationNow()
        val hi = uiState.value.preferences.language == AppLanguage.HI
        _statusMessage.value = if (hi) "BBHAGTI नए वीडियो की जांच शुरू की गई।" else "Checking @bbhagti for the latest video."
    }

    fun addCustomReminder(title: String, message: String, triggerAtMillis: Long) {
        viewModelScope.launch {
            val item = ReminderItem(
                title = title,
                message = message,
                triggerAtMillis = triggerAtMillis,
                type = ReminderType.CUSTOM,
                isEnabled = true
            )
            val id = reminderRepository.addReminder(item)
            reminderScheduler.scheduleReminderAlarm(item.copy(id = id))
        }
    }

    fun toggleReminder(item: ReminderItem) {
        viewModelScope.launch {
            val next = !item.isEnabled
            reminderRepository.setEnabled(item.id, next)
            if (next) {
                reminderScheduler.scheduleReminderAlarm(item.copy(isEnabled = true))
            } else {
                reminderScheduler.cancelReminderAlarm(item.id)
            }
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            reminderScheduler.cancelReminderAlarm(id)
            reminderRepository.deleteReminder(id)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = backupRepository.exportToUri(uri)
            val hi = uiState.value.preferences.language == AppLanguage.HI
            _statusMessage.value = res.fold(
                onSuccess = { count ->
                    if (hi) "बैकअप सुरक्षित किया गया ($count आइटम)।" else "Backup exported safely ($count records)."
                },
                onFailure = { err -> err.localizedMessage ?: "Export failed" }
            )
            _isBusy.value = false
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = backupRepository.importFromUri(uri)
            val hi = uiState.value.preferences.language == AppLanguage.HI
            _statusMessage.value = res.fold(
                onSuccess = { count ->
                    val prefs = prefsRepository.preferencesFlow.first()
                    reminderScheduler.rescheduleAllEnabled(
                        dailyEnabled = prefs.dailyPanchangNotifEnabled,
                        dailyHour = prefs.dailyNotifHour,
                        dailyMinute = prefs.dailyNotifMinute,
                        bbhagtiEnabled = prefs.bbhagtiVideoNotifEnabled
                    )
                    if (hi) "बैकअप सफलतापूर्वक पुनर्स्थापित हुआ ($count आइटम)।" else "Backup restored successfully ($count records)."
                },
                onFailure = { err -> err.localizedMessage ?: "Restore failed" }
            )
            _isBusy.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun detectCoarseLocation() {
        val context = getApplication<Application>()
        _isBusy.value = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { loc ->
                viewModelScope.launch {
                    if (loc != null) {
                        val cityLabel = resolveCityName(loc.latitude, loc.longitude)
                        val tzId = TimeZone.getDefault().id
                        val gpsCity = LocationCity(
                            id = "gps_custom",
                            nameHi = cityLabel,
                            nameEn = cityLabel,
                            stateHi = "जीपीएस स्थान",
                            stateEn = "Device GPS",
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            timeZoneId = tzId,
                            isCustomGps = true
                        )
                        prefsRepository.setLocation(gpsCity)
                        _statusMessage.value = "GPS Location: $cityLabel (${String.format(Locale.US, "%.2f, %.2f", loc.latitude, loc.longitude)})"
                    } else {
                        _statusMessage.value = "Location unavailable — select a city manually."
                    }
                    _isBusy.value = false
                }
            }
            .addOnFailureListener {
                _statusMessage.value = "Unable to read GPS location."
                _isBusy.value = false
            }
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityName(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(getApplication(), Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var resolved = "Current Location"
                geocoder.getFromLocation(lat, lon, 1) { list ->
                    resolved = list.firstOrNull()?.locality ?: list.firstOrNull()?.subAdminArea ?: "Current Location"
                }
                resolved
            } else {
                val list = geocoder.getFromLocation(lat, lon, 1)
                list?.firstOrNull()?.locality ?: list?.firstOrNull()?.subAdminArea ?: "Current Location"
            }
        }.getOrDefault("Current Location")
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(
        private val application: Application,
        private val prefsRepository: UserPreferencesRepository,
        private val reminderRepository: ReminderRepository,
        private val reminderScheduler: ReminderScheduler,
        private val backupRepository: BackupRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(application, prefsRepository, reminderRepository, reminderScheduler, backupRepository) as T
    }
}
