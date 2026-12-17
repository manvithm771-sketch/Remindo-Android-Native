package com.pixel.callreminderprototype.features.automation.data.repository

import androidx.room.withTransaction
import android.content.Context
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.core.data.local.room.toDomain
import com.pixel.callreminderprototype.core.data.local.room.toEntity
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.features.automation.domain.scheduling.AutomationAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Room-backed automation repository; database state is committed before alarm side effects. */
class AutomationRepositoryImpl(
    private val database: RemindoDatabase,
    private val alarmController: AutomationAlarmController
) : AutomationRepository {
    constructor(context: Context, alarmController: AutomationAlarmController) :
        this(RemindoDatabaseProvider.get(context), alarmController)

    private val dao get() = database.automationDao()

    override suspend fun getAll(): List<AutomationItem> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.toDomain() }
    }

    override suspend fun reconcileAlarms() {
        withContext(Dispatchers.IO) {
            dao.getAll().forEach {
                val item = it.toDomain()
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    override suspend fun replaceAll(items: List<AutomationItem>) {
        withContext(Dispatchers.IO) {
            val previous = database.withTransaction {
                val old = dao.getAll().map { it.toDomain() }
                dao.deleteAll()
                dao.upsertAll(items.map { it.copy(days = emptyList()).toEntity() })
                old
            }
            val nextIds = items.mapTo(mutableSetOf()) { it.id }
            previous.filter { it.id !in nextIds }.forEach { alarmController.cancel(it.id) }
            items.forEach { item ->
                if (item.enabled) alarmController.schedule(item.copy(days = emptyList()))
                else alarmController.cancel(item.id)
            }
        }
    }

    override suspend fun save(item: AutomationItem) {
        withContext(Dispatchers.IO) {
            val daily = item.copy(days = emptyList())
            dao.upsert(daily.toEntity())
            if (daily.enabled) alarmController.schedule(daily) else alarmController.cancel(daily.id)
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = dao.getAll().firstOrNull { it.id == id }?.toDomain() ?: return@withContext
            dao.setEnabled(id, enabled)
            if (enabled) alarmController.schedule(existing.copy(enabled = true, days = emptyList()))
            else alarmController.cancel(id)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            dao.delete(id)
            alarmController.cancel(id)
        }
    }
}
