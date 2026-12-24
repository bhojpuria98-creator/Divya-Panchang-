package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "divya_panchang_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val LOCATION_ID = stringPreferencesKey("location_id")
        val LOCATION_NAME_HI = stringPreferencesKey("location_name_hi")
        val LOCATION_NAME_EN = stringPreferencesKey("location_name_en")
        val LOCATION_STATE_HI = stringPreferencesKey("location_state_hi")
        val LOCATION_STATE_EN = stringPreferencesKey("location_state_en")
        val LOCATION_LAT = doublePreferencesKey("location_lat")
        val LOCATION_LON = doublePreferencesKey("location_lon")
        val LOCATION_TZ = stringPreferencesKey("location_tz")
        val LOCATION_IS_GPS = booleanPreferencesKey("location_is_gps")
        val TRADITION = stringPreferencesKey("tradition")
        val DAILY_NOTIF = booleanPreferencesKey("daily_notif")
        val EKADASHI_NOTIF = booleanPreferencesKey("ekadashi_notif")
        val PRADOSH_NOTIF = booleanPreferencesKey("pradosh_notif")
        val FESTIVAL_NOTIF = booleanPreferencesKey("festival_notif")
        val BBHAGTI_VIDEO_NOTIF = booleanPreferencesKey("bbhagti_video_notif")
        val DAILY_NOTIF_HOUR = intPreferencesKey("daily_notif_hour")
        val DAILY_NOTIF_MINUTE = intPreferencesKey("daily_notif_minute")
        val ANIMATION_MODE = stringPreferencesKey("animation_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_BBHAGTI_VIDEO_ID = stringPreferencesKey("last_bbhagti_video_id")
        val LAST_DAILY_PANCHANG_DATE = stringPreferencesKey("last_daily_panchang_date")
        val NOTIF_PERMISSION_PROMPTED = booleanPreferencesKey("notif_permission_prompted")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val lang = prefs[Keys.LANGUAGE]?.let { code ->
                AppLanguage.entries.firstOrNull { it.code == code }
            } ?: AppLanguage.HI

            val tradition = prefs[Keys.TRADITION]?.let { name ->
                RegionalTradition.entries.firstOrNull { it.name == name }
            } ?: RegionalTradition.BIHAR

            val locId = prefs[Keys.LOCATION_ID] ?: PresetLocations.MOTIHARI.id
            val location = LocationCity(
                id = locId,
                nameHi = prefs[Keys.LOCATION_NAME_HI] ?: PresetLocations.MOTIHARI.nameHi,
                nameEn = prefs[Keys.LOCATION_NAME_EN] ?: PresetLocations.MOTIHARI.nameEn,
                stateHi = prefs[Keys.LOCATION_STATE_HI] ?: PresetLocations.MOTIHARI.stateHi,
                stateEn = prefs[Keys.LOCATION_STATE_EN] ?: PresetLocations.MOTIHARI.stateEn,
                latitude = prefs[Keys.LOCATION_LAT] ?: PresetLocations.MOTIHARI.latitude,
                longitude = prefs[Keys.LOCATION_LON] ?: PresetLocations.MOTIHARI.longitude,
                timeZoneId = prefs[Keys.LOCATION_TZ] ?: PresetLocations.MOTIHARI.timeZoneId,
                isCustomGps = prefs[Keys.LOCATION_IS_GPS] ?: false
            )

            val animMode = prefs[Keys.ANIMATION_MODE]?.let { name ->
                AnimationMode.entries.firstOrNull { it.name == name }
            } ?: AnimationMode.FULL

            val themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.LIGHT

            UserPreferences(
                language = lang,
                location = location,
                tradition = tradition,
                dailyPanchangNotifEnabled = prefs[Keys.DAILY_NOTIF] ?: true,
                ekadashiNotifEnabled = prefs[Keys.EKADASHI_NOTIF] ?: true,
                pradoshNotifEnabled = prefs[Keys.PRADOSH_NOTIF] ?: true,
                festivalNotifEnabled = prefs[Keys.FESTIVAL_NOTIF] ?: true,
                bbhagtiVideoNotifEnabled = prefs[Keys.BBHAGTI_VIDEO_NOTIF] ?: true,
                dailyNotifHour = prefs[Keys.DAILY_NOTIF_HOUR] ?: 6,
                dailyNotifMinute = prefs[Keys.DAILY_NOTIF_MINUTE] ?: 0,
                animationMode = animMode,
                themeMode = themeMode
            )
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setLocation(city: LocationCity) {
        context.dataStore.edit {
            it[Keys.LOCATION_ID] = city.id
            it[Keys.LOCATION_NAME_HI] = city.nameHi
            it[Keys.LOCATION_NAME_EN] = city.nameEn
            it[Keys.LOCATION_STATE_HI] = city.stateHi
            it[Keys.LOCATION_STATE_EN] = city.stateEn
            it[Keys.LOCATION_LAT] = city.latitude
            it[Keys.LOCATION_LON] = city.longitude
            it[Keys.LOCATION_TZ] = city.timeZoneId
            it[Keys.LOCATION_IS_GPS] = city.isCustomGps
        }
    }

    suspend fun setTradition(tradition: RegionalTradition) {
        context.dataStore.edit { it[Keys.TRADITION] = tradition.name }
    }

    suspend fun updateNotificationSettings(
        dailyEnabled: Boolean,
        ekadashiEnabled: Boolean,
        pradoshEnabled: Boolean,
        festivalEnabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        context.dataStore.edit {
            it[Keys.DAILY_NOTIF] = dailyEnabled
            it[Keys.EKADASHI_NOTIF] = ekadashiEnabled
            it[Keys.PRADOSH_NOTIF] = pradoshEnabled
            it[Keys.FESTIVAL_NOTIF] = festivalEnabled
            it[Keys.DAILY_NOTIF_HOUR] = hour
            it[Keys.DAILY_NOTIF_MINUTE] = minute
        }
    }

    suspend fun setBbhagtiVideoNotifEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BBHAGTI_VIDEO_NOTIF] = enabled }
    }

    val lastNotifiedBbhagtiVideoIdFlow: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { it[Keys.LAST_BBHAGTI_VIDEO_ID] ?: "" }

    suspend fun setLastNotifiedBbhagtiVideoId(videoId: String) {
        context.dataStore.edit { it[Keys.LAST_BBHAGTI_VIDEO_ID] = videoId }
    }

    val lastDailyPanchangNotifDateFlow: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { it[Keys.LAST_DAILY_PANCHANG_DATE] ?: "" }

    suspend fun setLastDailyPanchangNotifDate(isoDate: String) {
        context.dataStore.edit { it[Keys.LAST_DAILY_PANCHANG_DATE] = isoDate }
    }

    val notifPermissionPromptedFlow: Flow<Boolean> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { it[Keys.NOTIF_PERMISSION_PROMPTED] ?: false }

    suspend fun setNotifPermissionPrompted(prompted: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_PERMISSION_PROMPTED] = prompted }
    }

    suspend fun setAnimationMode(mode: AnimationMode) {
        context.dataStore.edit { it[Keys.ANIMATION_MODE] = mode.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun restoreFromBackup(prefs: UserPreferences) {
        setLanguage(prefs.language)
        setLocation(prefs.location)
        setTradition(prefs.tradition)
        setAnimationMode(prefs.animationMode)
        setThemeMode(prefs.themeMode)
        setBbhagtiVideoNotifEnabled(prefs.bbhagtiVideoNotifEnabled)
        updateNotificationSettings(
            dailyEnabled = prefs.dailyPanchangNotifEnabled,
            ekadashiEnabled = prefs.ekadashiNotifEnabled,
            pradoshEnabled = prefs.pradoshNotifEnabled,
            festivalEnabled = prefs.festivalNotifEnabled,
            hour = prefs.dailyNotifHour,
            minute = prefs.dailyNotifMinute
        )
    }
}
