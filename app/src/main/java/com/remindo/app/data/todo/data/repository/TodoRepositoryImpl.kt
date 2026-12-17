package com.pixel.callreminderprototype.features.todo.data.repository

import androidx.room.withTransaction
import android.content.Context
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.core.data.local.room.toDomain
import com.pixel.callreminderprototype.core.data.local.room.toEntity
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.todo.domain.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Room-backed task repository with transactional bulk replacement. */
class TodoRepositoryImpl(private val database: RemindoDatabase) : TodoRepository {
    constructor(context: Context) : this(RemindoDatabaseProvider.get(context))

    private val dao get() = database.todoDao()

    override suspend fun getAll(): List<TodoItem> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.toDomain() }
    }

    override suspend fun replaceAll(items: List<TodoItem>) {
        withContext(Dispatchers.IO) {
            val normalized = items.filter { it.id.isNotBlank() && it.title.isNotBlank() }
                .map { it.copy(id = it.id.trim(), title = it.title.trim()) }
            database.withTransaction {
                dao.deleteAll()
                dao.upsertAll(normalized.map { it.toEntity() })
            }
        }
    }

    override suspend fun add(title: String, dueAt: Long?) {
        withContext(Dispatchers.IO) {
            val trimmed = title.trim()
            if (trimmed.isNotBlank()) {
                val now = System.currentTimeMillis()
                dao.upsert(TodoItem(
                    id = java.util.UUID.randomUUID().toString(),
                    title = trimmed,
                    completed = false,
                    createdAt = now,
                    dueAt = dueAt
                ).toEntity())
            }
        }
    }

    override suspend fun markCompleted(id: String) {
        withContext(Dispatchers.IO) { dao.setCompleted(id, true) }
    }

    override suspend fun markMissed(id: String) {
        withContext(Dispatchers.IO) {
            val missedTime = System.currentTimeMillis() - 36 * 3600 * 1000L
            dao.markMissed(id, missedTime)
        }
    }

    override suspend fun updateTitle(id: String, title: String) {
        withContext(Dispatchers.IO) {
            val trimmed = title.trim()
            if (trimmed.isNotBlank()) dao.updateTitle(id, trimmed)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) { dao.delete(id) }
    }

    override suspend fun clearCompleted() {
        withContext(Dispatchers.IO) { dao.clearCompleted() }
    }
}
