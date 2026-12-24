package com.example.data.repository

import com.example.data.local.SeedMantras
import com.example.data.local.db.MantraStateDao
import com.example.data.local.db.MantraUserStateEntity
import com.example.domain.model.MantraItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MantraRepository(
    private val mantraStateDao: MantraStateDao
) {
    val mantrasFlow: Flow<List<MantraItem>> = mantraStateDao.getAllStates().map { states ->
        val stateMap = states.associateBy { it.mantraId }
        SeedMantras.all.map { seed ->
            val st = stateMap[seed.id]
            seed.copy(
                isFavorite = st?.isFavorite ?: false,
                lastRepeatCount = st?.lastRepeatCount ?: 0
            )
        }
    }

    suspend fun toggleFavorite(mantraId: String, currentFavorite: Boolean, currentCount: Int) {
        mantraStateDao.upsertState(
            MantraUserStateEntity(
                mantraId = mantraId,
                isFavorite = !currentFavorite,
                lastRepeatCount = currentCount
            )
        )
    }

    suspend fun updateRepeatCount(mantraId: String, count: Int, isFavorite: Boolean) {
        mantraStateDao.upsertState(
            MantraUserStateEntity(
                mantraId = mantraId,
                isFavorite = isFavorite,
                lastRepeatCount = count
            )
        )
    }
}
