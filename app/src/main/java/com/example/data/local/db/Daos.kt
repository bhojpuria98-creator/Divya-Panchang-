package com.example.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KundliDao {
    @Query("SELECT * FROM saved_kundlis ORDER BY createdAtMillis DESC")
    fun getAllKundlis(): Flow<List<SavedKundliEntity>>

    @Query("SELECT * FROM saved_kundlis ORDER BY createdAtMillis DESC")
    suspend fun getAllKundlisOnce(): List<SavedKundliEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKundli(entity: SavedKundliEntity): Long

    @Query("DELETE FROM saved_kundlis WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MantraStateDao {
    @Query("SELECT * FROM mantra_user_states")
    fun getAllStates(): Flow<List<MantraUserStateEntity>>

    @Query("SELECT * FROM mantra_user_states")
    suspend fun getAllStatesOnce(): List<MantraUserStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(state: MantraUserStateEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY triggerAtMillis ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1 ORDER BY triggerAtMillis ASC")
    suspend fun getEnabledRemindersOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders ORDER BY triggerAtMillis ASC")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(entity: ReminderEntity): Long

    @Query("UPDATE reminders SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BbhagtiDao {
    @Query("SELECT * FROM bbhagti_playlists WHERE ownerChannelId = :strictChannelId ORDER BY title ASC")
    fun getChannelPlaylists(strictChannelId: String): Flow<List<BbhagtiPlaylistEntity>>

    @Query("SELECT * FROM bbhagti_videos WHERE ownerChannelId = :strictChannelId ORDER BY publishedAtIso DESC")
    fun getChannelVideos(strictChannelId: String): Flow<List<BbhagtiVideoEntity>>

    @Query("SELECT * FROM bbhagti_video_user_state")
    fun getVideoUserStates(): Flow<List<BbhagtiVideoUserStateEntity>>

    @Query("SELECT * FROM bbhagti_video_user_state")
    suspend fun getVideoUserStatesOnce(): List<BbhagtiVideoUserStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylists(items: List<BbhagtiPlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideos(items: List<BbhagtiVideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserState(state: BbhagtiVideoUserStateEntity)

    @Query("DELETE FROM bbhagti_playlists WHERE ownerChannelId != :strictChannelId")
    suspend fun purgeForeignPlaylists(strictChannelId: String)

    @Query("DELETE FROM bbhagti_videos WHERE ownerChannelId != :strictChannelId")
    suspend fun purgeForeignVideos(strictChannelId: String)
}

data class CalendarCacheStatsRow(
    val verifiedCoreYears: Int,
    val totalYears: Int,
    val totalDays: Int,
    val totalFestivals: Int
)

@Dao
interface CalendarCacheDao {

    @Query(
        """
        SELECT * FROM calendar_days
        WHERE locationId = :locationId AND traditionName = :traditionName
          AND year = :year AND month = :month
        ORDER BY dayOfMonth ASC
        """
    )
    suspend fun getMonthDays(
        locationId: String,
        traditionName: String,
        year: Int,
        month: Int
    ): List<CalendarDayCacheEntity>

    @Query(
        """
        SELECT * FROM calendar_festivals
        WHERE locationId = :locationId AND traditionName = :traditionName
          AND year = :year AND month = :month
        ORDER BY dayOfMonth ASC
        """
    )
    suspend fun getMonthFestivals(
        locationId: String,
        traditionName: String,
        year: Int,
        month: Int
    ): List<CalendarFestivalCacheEntity>

    @Query(
        """
        SELECT COUNT(*) FROM calendar_year_manifests
        WHERE locationId = :locationId AND traditionName = :traditionName
        """
    )
    fun observeCachedYearCount(locationId: String, traditionName: String): Flow<Int>

    @Query(
        """
        SELECT * FROM calendar_year_manifests
        WHERE locationId = :locationId AND traditionName = :traditionName
        ORDER BY year ASC
        """
    )
    fun observeManifests(locationId: String, traditionName: String): Flow<List<CalendarYearManifestEntity>>

    @Query(
        """
        SELECT year FROM calendar_year_manifests
        WHERE locationId = :locationId AND traditionName = :traditionName AND validationPassed = 1
        """
    )
    suspend fun getValidatedYears(locationId: String, traditionName: String): List<Int>

    @Query(
        """
        SELECT * FROM calendar_year_manifests
        WHERE locationId = :locationId AND traditionName = :traditionName AND year = :year
        LIMIT 1
        """
    )
    suspend fun getYearManifest(locationId: String, traditionName: String, year: Int): CalendarYearManifestEntity?

    @Query(
        """
        SELECT
          SUM(CASE WHEN year BETWEEN 1900 AND 2100 AND validationPassed = 1 THEN 1 ELSE 0 END) AS verifiedCoreYears,
          COUNT(*) AS totalYears,
          COALESCE(SUM(dayCount), 0) AS totalDays,
          COALESCE(SUM(festivalCount), 0) AS totalFestivals
        FROM calendar_year_manifests
        WHERE locationId = :locationId AND traditionName = :traditionName
        """
    )
    fun observeCacheStats(locationId: String, traditionName: String): Flow<CalendarCacheStatsRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDays(days: List<CalendarDayCacheEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFestivals(festivals: List<CalendarFestivalCacheEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManifest(manifest: CalendarYearManifestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManifests(manifests: List<CalendarYearManifestEntity>)

    @Query(
        """
        DELETE FROM calendar_festivals
        WHERE locationId = :locationId AND traditionName = :traditionName
          AND year = :year AND month = :month
        """
    )
    suspend fun deleteMonthFestivals(locationId: String, traditionName: String, year: Int, month: Int)

    @Query(
        """
        DELETE FROM calendar_festivals
        WHERE locationId = :locationId AND traditionName = :traditionName AND year = :year
        """
    )
    suspend fun deleteYearFestivals(locationId: String, traditionName: String, year: Int)

    @Transaction
    suspend fun saveValidatedMonth(
        locationId: String,
        traditionName: String,
        year: Int,
        month: Int,
        days: List<CalendarDayCacheEntity>,
        festivals: List<CalendarFestivalCacheEntity>
    ) {
        insertDays(days)
        deleteMonthFestivals(locationId, traditionName, year, month)
        if (festivals.isNotEmpty()) insertFestivals(festivals)
    }

    @Transaction
    suspend fun saveValidatedYear(
        locationId: String,
        traditionName: String,
        year: Int,
        days: List<CalendarDayCacheEntity>,
        festivals: List<CalendarFestivalCacheEntity>,
        manifest: CalendarYearManifestEntity
    ) {
        insertDays(days)
        deleteYearFestivals(locationId, traditionName, year)
        if (festivals.isNotEmpty()) insertFestivals(festivals)
        insertManifest(manifest)
    }

    @Query(
        """
        SELECT * FROM daily_panchang_cache
        WHERE locationId = :locationId AND traditionName = :traditionName AND isoDate = :isoDate
        LIMIT 1
        """
    )
    suspend fun getDailyPanchang(locationId: String, traditionName: String, isoDate: String): DailyPanchangCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyPanchang(entity: DailyPanchangCacheEntity)
}
