package com.pixel.callreminderprototype.core.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timeMillis ASC")
    suspend fun getAll(): List<ReminderEntity>

    @Upsert
    suspend fun upsert(item: ReminderEntity)

    @Upsert
    suspend fun upsertAll(items: List<ReminderEntity>)

    @Query("UPDATE reminders SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE reminders SET hiddenFromHome = 1 WHERE id = :id")
    suspend fun hideFromHome(id: String)

    @Query("UPDATE reminders SET completedOccurrenceAt = :occurrenceTime WHERE id = :id AND (completedOccurrenceAt IS NULL OR completedOccurrenceAt < :occurrenceTime)")
    suspend fun markOccurrenceCompleted(id: String, occurrenceTime: Long)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automations ORDER BY hour ASC, minute ASC")
    suspend fun getAll(): List<AutomationEntity>

    @Upsert
    suspend fun upsert(item: AutomationEntity)

    @Upsert
    suspend fun upsertAll(items: List<AutomationEntity>)

    @Query("UPDATE automations SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM automations WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM automations")
    suspend fun deleteAll()
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    suspend fun getAll(): List<TodoEntity>

    @Upsert
    suspend fun upsert(item: TodoEntity)

    @Upsert
    suspend fun upsertAll(items: List<TodoEntity>)

    @Query("UPDATE todos SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean)

    @Query("UPDATE todos SET completed = 0, missed = 1, createdAt = :missedTime, dueAt = CASE WHEN dueAt IS NOT NULL THEN :missedTime ELSE NULL END WHERE id = :id")
    suspend fun markMissed(id: String, missedTime: Long)

    @Query("UPDATE todos SET title = :title WHERE id = :id")
    suspend fun updateTitle(id: String, title: String)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM todos WHERE completed = 1")
    suspend fun clearCompleted()

    @Query("DELETE FROM todos")
    suspend fun deleteAll()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun get(): UserProfileEntity?

    @Upsert
    suspend fun save(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clear()
}

@Dao
interface WeatherSettingsDao {
    @Query("SELECT * FROM weather_settings WHERE id = 1 LIMIT 1")
    suspend fun get(): WeatherSettingsEntity?

    @Upsert
    suspend fun save(settings: WeatherSettingsEntity)
}
