package com.example.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.*
import kotlinx.serialization.json.Json

private val roomJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Entity(tableName = "saved_kundlis")
data class SavedKundliEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour24: Int,
    val minute: Int,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val lagnaNameHi: String,
    val rashiNameHi: String,
    val nakshatraNameHi: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain() = SavedKundliRecord(
        id = id,
        name = name,
        year = year,
        month = month,
        day = day,
        hour24 = hour24,
        minute = minute,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = timeZoneId,
        lagnaNameHi = lagnaNameHi,
        rashiNameHi = rashiNameHi,
        nakshatraNameHi = nakshatraNameHi,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "mantra_user_states")
data class MantraUserStateEntity(
    @PrimaryKey val mantraId: String,
    val isFavorite: Boolean = false,
    val lastRepeatCount: Int = 0
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    val typeName: String,
    val isEnabled: Boolean = true,
    val relatedFestivalId: String? = null
) {
    fun toDomain() = ReminderItem(
        id = id,
        title = title,
        message = message,
        triggerAtMillis = triggerAtMillis,
        type = ReminderType.entries.firstOrNull { it.name == typeName } ?: ReminderType.CUSTOM,
        isEnabled = isEnabled,
        relatedFestivalId = relatedFestivalId
    )
}

@Entity(tableName = "bbhagti_playlists")
data class BbhagtiPlaylistEntity(
    @PrimaryKey val playlistId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val itemCount: Int,
    val ownerChannelId: String
)

@Entity(tableName = "bbhagti_videos")
data class BbhagtiVideoEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val publishedAtIso: String,
    val durationFormatted: String,
    val durationSeconds: Int,
    val isShort: Boolean,
    val categoryName: String,
    val ownerChannelId: String,
    val playlistId: String?
)

@Entity(tableName = "bbhagti_video_user_state")
data class BbhagtiVideoUserStateEntity(
    @PrimaryKey val videoId: String,
    val isFavorite: Boolean = false,
    val lastPlayedMillis: Long = 0L
)

@Entity(
    tableName = "calendar_days",
    indices = [
        Index(value = ["locationId", "traditionName", "year", "month", "dayOfMonth"], unique = true),
        Index(value = ["locationId", "traditionName", "year"]),
        Index(value = ["isoDate"])
    ]
)
data class CalendarDayCacheEntity(
    @PrimaryKey val id: String,
    val locationId: String,
    val traditionName: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val isoDate: String,
    val tithiNumber: Int,
    val tithiShortHi: String,
    val tithiShortEn: String,
    val pakshaHi: String,
    val pakshaEn: String,
    val isShukla: Boolean,
    val nakshatraNumber: Int,
    val nakshatraHi: String,
    val nakshatraEn: String,
    val yogaNumber: Int,
    val yogaHi: String,
    val yogaEn: String,
    val karanaNumber: Int,
    val karanaHi: String,
    val karanaEn: String,
    val varaHi: String,
    val varaEn: String,
    val masaIndex: Int,
    val masaHi: String,
    val masaEn: String,
    val isAdhikaMasa: Boolean,
    val vikramSamvat: Int,
    val shakaSamvat: Int,
    val sunriseFormatted: String,
    val sunsetFormatted: String,
    val moonriseFormatted: String,
    val moonsetFormatted: String,
    val hasMoonRiseSetComputed: Boolean,
    val isEkadashi: Boolean,
    val isPradosh: Boolean,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val eraRuleModeName: String,
    val confidenceName: String,
    val deltaTSeconds: Double,
    val validationPassed: Boolean
) {
    fun toDomain(festivals: List<HinduFestival>): CalendarDaySummary = CalendarDaySummary(
        isoDate = isoDate,
        dayOfMonth = dayOfMonth,
        tithiShortHi = tithiShortHi,
        tithiShortEn = tithiShortEn,
        isShukla = isShukla,
        isEkadashi = isEkadashi,
        isPradosh = isPradosh,
        isPurnima = isPurnima,
        isAmavasya = isAmavasya,
        festivals = festivals,
        tithiNumber = tithiNumber,
        pakshaHi = pakshaHi,
        pakshaEn = pakshaEn,
        nakshatraNumber = nakshatraNumber,
        nakshatraHi = nakshatraHi,
        nakshatraEn = nakshatraEn,
        yogaNumber = yogaNumber,
        yogaHi = yogaHi,
        yogaEn = yogaEn,
        karanaNumber = karanaNumber,
        karanaHi = karanaHi,
        karanaEn = karanaEn,
        varaHi = varaHi,
        varaEn = varaEn,
        masaIndex = masaIndex,
        masaHi = masaHi,
        masaEn = masaEn,
        isAdhikaMasa = isAdhikaMasa,
        vikramSamvat = vikramSamvat,
        shakaSamvat = shakaSamvat,
        sunriseFormatted = sunriseFormatted,
        sunsetFormatted = sunsetFormatted,
        moonriseFormatted = moonriseFormatted,
        moonsetFormatted = moonsetFormatted,
        eraRuleMode = EraRuleMode.entries.firstOrNull { it.name == eraRuleModeName } ?: EraRuleMode.VERIFIED_CORE_1900_2100,
        confidence = CalculationConfidence.entries.firstOrNull { it.name == confidenceName } ?: CalculationConfidence.MEDIUM_CALCULATED,
        deltaTSeconds = deltaTSeconds,
        validationPassed = validationPassed
    )

    companion object {
        fun fromDomain(
            day: CalendarDaySummary,
            year: Int,
            month: Int,
            locationId: String,
            traditionName: String,
            hasMoonRiseSet: Boolean
        ) = CalendarDayCacheEntity(
            id = "${locationId}|${traditionName}|${day.isoDate}",
            locationId = locationId,
            traditionName = traditionName,
            year = year,
            month = month,
            dayOfMonth = day.dayOfMonth,
            isoDate = day.isoDate,
            tithiNumber = day.tithiNumber,
            tithiShortHi = day.tithiShortHi,
            tithiShortEn = day.tithiShortEn,
            pakshaHi = day.pakshaHi,
            pakshaEn = day.pakshaEn,
            isShukla = day.isShukla,
            nakshatraNumber = day.nakshatraNumber,
            nakshatraHi = day.nakshatraHi,
            nakshatraEn = day.nakshatraEn,
            yogaNumber = day.yogaNumber,
            yogaHi = day.yogaHi,
            yogaEn = day.yogaEn,
            karanaNumber = day.karanaNumber,
            karanaHi = day.karanaHi,
            karanaEn = day.karanaEn,
            varaHi = day.varaHi,
            varaEn = day.varaEn,
            masaIndex = day.masaIndex,
            masaHi = day.masaHi,
            masaEn = day.masaEn,
            isAdhikaMasa = day.isAdhikaMasa,
            vikramSamvat = day.vikramSamvat,
            shakaSamvat = day.shakaSamvat,
            sunriseFormatted = day.sunriseFormatted,
            sunsetFormatted = day.sunsetFormatted,
            moonriseFormatted = day.moonriseFormatted,
            moonsetFormatted = day.moonsetFormatted,
            hasMoonRiseSetComputed = hasMoonRiseSet,
            isEkadashi = day.isEkadashi,
            isPradosh = day.isPradosh,
            isPurnima = day.isPurnima,
            isAmavasya = day.isAmavasya,
            eraRuleModeName = day.eraRuleMode.name,
            confidenceName = day.confidence.name,
            deltaTSeconds = day.deltaTSeconds,
            validationPassed = day.validationPassed
        )
    }
}

@Entity(
    tableName = "calendar_festivals",
    indices = [
        Index(value = ["locationId", "traditionName", "year", "month"]),
        Index(value = ["isoDate"])
    ]
)
data class CalendarFestivalCacheEntity(
    @PrimaryKey val cacheId: String,
    val festivalId: String,
    val locationId: String,
    val traditionName: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val isoDate: String,
    val categoryName: String,
    val jsonPayload: String
) {
    fun toDomain(): HinduFestival = roomJson.decodeFromString(jsonPayload)

    companion object {
        fun fromDomain(
            fest: HinduFestival,
            year: Int,
            locationId: String,
            traditionName: String
        ) = CalendarFestivalCacheEntity(
            cacheId = "${locationId}|${traditionName}|${fest.id}",
            festivalId = fest.id,
            locationId = locationId,
            traditionName = traditionName,
            year = year,
            month = fest.month,
            dayOfMonth = fest.dayOfMonth,
            isoDate = fest.isoDate,
            categoryName = fest.category.name,
            jsonPayload = roomJson.encodeToString(fest)
        )
    }
}

@Entity(
    tableName = "calendar_year_manifests",
    indices = [
        Index(value = ["locationId", "traditionName", "year"], unique = true),
        Index(value = ["datasetPhase", "validationPassed"])
    ]
)
data class CalendarYearManifestEntity(
    @PrimaryKey val manifestId: String,
    val locationId: String,
    val traditionName: String,
    val year: Int,
    val datasetPhase: String, // "VERIFIED_1900_2100" | "EXTENDED_1000_3000"
    val dayCount: Int,
    val festivalCount: Int,
    val ekadashiCount: Int,
    val pradoshCount: Int,
    val validationPassed: Boolean,
    val eraRuleModeName: String,
    val confidenceName: String,
    val generatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_panchang_cache",
    indices = [
        Index(value = ["locationId", "traditionName", "isoDate"], unique = true)
    ]
)
data class DailyPanchangCacheEntity(
    @PrimaryKey val cacheId: String,
    val locationId: String,
    val traditionName: String,
    val isoDate: String,
    val jsonPayload: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): DailyPanchang = roomJson.decodeFromString(jsonPayload)

    companion object {
        fun fromDomain(
            panchang: DailyPanchang,
            locationId: String,
            traditionName: String
        ) = DailyPanchangCacheEntity(
            cacheId = "${locationId}|${traditionName}|${panchang.isoDate}",
            locationId = locationId,
            traditionName = traditionName,
            isoDate = panchang.isoDate,
            jsonPayload = roomJson.encodeToString(panchang)
        )
    }
}
