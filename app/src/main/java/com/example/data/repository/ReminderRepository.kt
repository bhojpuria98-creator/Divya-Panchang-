package com.example.data.repository

import com.example.data.local.db.ReminderDao
import com.example.data.local.db.ReminderEntity
import com.example.domain.model.ReminderItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepository(
    private val reminderDao: ReminderDao
) {
    val remindersFlow: Flow<List<ReminderItem>> =
        reminderDao.getAllReminders().map { list -> list.map { it.toDomain() } }

    suspend fun addReminder(item: ReminderItem): Long {
        return reminderDao.insertReminder(
            ReminderEntity(
                id = item.id,
                title = item.title,
                message = item.message,
                triggerAtMillis = item.triggerAtMillis,
                typeName = item.type.name,
                isEnabled = item.isEnabled,
                relatedFestivalId = item.relatedFestivalId
            )
        )
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) = reminderDao.setEnabled(id, enabled)

    suspend fun deleteReminder(id: Long) = reminderDao.deleteById(id)

    suspend fun getEnabledOnce(): List<ReminderItem> =
        reminderDao.getEnabledRemindersOnce().map { it.toDomain() }
}
