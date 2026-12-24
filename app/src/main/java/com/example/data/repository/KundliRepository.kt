package com.example.data.repository

import com.example.data.local.db.KundliDao
import com.example.data.local.db.SavedKundliEntity
import com.example.domain.kundli.KundliEngine
import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class KundliRepository(
    private val kundliDao: KundliDao,
    private val kundliEngine: KundliEngine
) {
    val savedKundlis: Flow<List<SavedKundliRecord>> =
        kundliDao.getAllKundlis().map { list -> list.map { it.toDomain() } }

    fun calculateChart(birth: BirthDetails): KundliChart =
        kundliEngine.generateKundli(birth)

    fun calculateGunaMilan(groom: KundliChart, bride: KundliChart): GunaMilanResult =
        kundliEngine.calculateGunaMilan(groom, bride)

    suspend fun saveChart(chart: KundliChart): Long {
        val b = chart.birthDetails
        return kundliDao.insertKundli(
            SavedKundliEntity(
                name = b.name.ifBlank { "कुण्डली" },
                year = b.year,
                month = b.month,
                day = b.day,
                hour24 = b.hour24,
                minute = b.minute,
                cityName = b.cityName,
                latitude = b.latitude,
                longitude = b.longitude,
                timeZoneId = b.timeZoneId,
                lagnaNameHi = chart.lagnaRashiName.hi,
                rashiNameHi = chart.moonRashiName.hi,
                nakshatraNameHi = chart.janmaNakshatra.hi
            )
        )
    }

    suspend fun deleteKundli(id: Long) = kundliDao.deleteById(id)
}
