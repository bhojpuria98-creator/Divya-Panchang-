package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.db.*
import com.example.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class DivyaBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val preferences: UserPreferences,
    val savedKundlis: List<SavedKundliRecord>,
    val favoriteMantraIds: List<String>,
    val mantraRepeatCounts: Map<String, Int>,
    val reminders: List<ReminderItem>,
    val favoriteBbhagtiVideoIds: List<String>
)

class BackupRepository(
    private val context: Context,
    private val prefsRepo: UserPreferencesRepository,
    private val kundliDao: KundliDao,
    private val mantraStateDao: MantraStateDao,
    private val reminderDao: ReminderDao,
    private val bbhagtiDao: BbhagtiDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToUri(uri: Uri): Result<Int> = runCatching {
        val prefs = prefsRepo.preferencesFlow.first()
        val kundlis = kundliDao.getAllKundlisOnce().map { it.toDomain() }
        val mantraStates = mantraStateDao.getAllStatesOnce()
        val reminders = reminderDao.getAllRemindersOnce().map { it.toDomain() }
        val bbhagtiFavs = bbhagtiDao.getVideoUserStatesOnce().filter { it.isFavorite }.map { it.videoId }

        val payload = DivyaBackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            preferences = prefs,
            savedKundlis = kundlis,
            favoriteMantraIds = mantraStates.filter { it.isFavorite }.map { it.mantraId },
            mantraRepeatCounts = mantraStates.associate { it.mantraId to it.lastRepeatCount },
            reminders = reminders,
            favoriteBbhagtiVideoIds = bbhagtiFavs
        )

        val serialized = json.encodeToString(payload)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(serialized.toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open destination file")

        kundlis.size + reminders.size + bbhagtiFavs.size
    }

    suspend fun importFromUri(uri: Uri): Result<Int> = runCatching {
        val content = context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("Unable to read backup file")

        val payload = json.decodeFromString<DivyaBackupPayload>(content)
        prefsRepo.restoreFromBackup(payload.preferences)

        payload.savedKundlis.forEach { k ->
            kundliDao.insertKundli(
                SavedKundliEntity(
                    name = k.name,
                    year = k.year,
                    month = k.month,
                    day = k.day,
                    hour24 = k.hour24,
                    minute = k.minute,
                    cityName = k.cityName,
                    latitude = k.latitude,
                    longitude = k.longitude,
                    timeZoneId = k.timeZoneId,
                    lagnaNameHi = k.lagnaNameHi,
                    rashiNameHi = k.rashiNameHi,
                    nakshatraNameHi = k.nakshatraNameHi,
                    createdAtMillis = k.createdAtMillis
                )
            )
        }

        val allMantraIds = (payload.favoriteMantraIds + payload.mantraRepeatCounts.keys).distinct()
        allMantraIds.forEach { id ->
            mantraStateDao.upsertState(
                MantraUserStateEntity(
                    mantraId = id,
                    isFavorite = id in payload.favoriteMantraIds,
                    lastRepeatCount = payload.mantraRepeatCounts[id] ?: 0
                )
            )
        }

        payload.reminders.forEach { r ->
            reminderDao.insertReminder(
                ReminderEntity(
                    title = r.title,
                    message = r.message,
                    triggerAtMillis = r.triggerAtMillis,
                    typeName = r.type.name,
                    isEnabled = r.isEnabled,
                    relatedFestivalId = r.relatedFestivalId
                )
            )
        }

        payload.favoriteBbhagtiVideoIds.forEach { vid ->
            bbhagtiDao.upsertUserState(
                BbhagtiVideoUserStateEntity(videoId = vid, isFavorite = true)
            )
        }

        payload.savedKundlis.size + payload.reminders.size + payload.favoriteMantraIds.size
    }
}
