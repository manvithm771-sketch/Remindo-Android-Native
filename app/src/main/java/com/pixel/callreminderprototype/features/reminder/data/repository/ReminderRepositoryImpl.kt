package com.pixel.callreminderprototype.features.reminders.data.repository

import androidx.room.withTransaction
import android.content.Context
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.core.data.local.room.toDomain
import com.pixel.callreminderprototype.core.data.local.room.toEntity
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.features.reminders.domain.scheduling.ReminderAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Room-backed reminder repository; alarm scheduling follows committed database changes. */
class ReminderRepositoryImpl(
    private val database: RemindoDatabase,
    private val alarmController: ReminderAlarmController
) : ReminderRepository {
    constructor(context: Context, alarmController: ReminderAlarmController) :
        this(RemindoDatabaseProvider.get(context), alarmController)

    private val dao get() = database.reminderDao()

    override suspend fun getAll(): List<ReminderItem> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.toDomain() }
    }

    override suspend fun save(item: ReminderItem) {
        withContext(Dispatchers.IO) {
            dao.upsert(item.toEntity())
            if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
        }
    }

    override suspend fun replaceAll(items: List<ReminderItem>) {
        withContext(Dispatchers.IO) {
            val previous = database.withTransaction {
                val old = dao.getAll().map { it.toDomain() }
                dao.deleteAll()
                dao.upsertAll(items.map { it.toEntity() })
                old
            }
            previous.filter { old -> items.none { it.id == old.id && it.enabled } }
                .forEach { alarmController.cancel(it.id) }
            items.forEach { if (it.enabled) alarmController.schedule(it) }
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = dao.getAll().firstOrNull { it.id == id } ?: return@withContext
            dao.setEnabled(id, enabled)
            if (enabled) alarmController.schedule(existing.toDomain().copy(enabled = true))
            else alarmController.cancel(id)
        }
    }

    override suspend fun hideOneTimeReminderFromHome(id: String) {
        withContext(Dispatchers.IO) { dao.hideFromHome(id) }
    }

    override suspend fun rescheduleRecurringReminder(id: String) {
        withContext(Dispatchers.IO) {
            dao.getAll().firstOrNull { it.id == id }?.toDomain()?.let { alarmController.schedule(it) }
        }
    }

    override suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long) {
        withContext(Dispatchers.IO) { dao.markOccurrenceCompleted(id, occurrenceTimeMillis) }
    }

    override suspend fun reconcileAlarms() {
        withContext(Dispatchers.IO) {
            dao.getAll().forEach { item ->
                val reminder = item.toDomain()
                if (reminder.enabled) alarmController.schedule(reminder) else alarmController.cancel(reminder.id)
            }
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            dao.delete(id)
            alarmController.cancel(id)
        }
    }
}
