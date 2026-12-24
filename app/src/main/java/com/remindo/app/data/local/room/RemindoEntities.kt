package com.remindo.app.core.data.local.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "reminders", indices = [Index("enabled"), Index("timeMillis")])
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val timeMillis: Long,
    val language: String,
    val repeat: String,
    val enabled: Boolean,
    val description: String,
    val completedOccurrenceAt: Long?,
    val hiddenFromHome: Boolean,
    val startAt: Long?,
    val followUpMinutes: List<Int> = emptyList()
)

@Entity(tableName = "automations", indices = [Index("enabled"), Index("type")])
data class AutomationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val city: String,
    val hour: Int,
    val minute: Int,
    val language: String,
    val enabled: Boolean,
    val category: String,
    val subtitle: String,
    val mealTiming: String,
    val days: List<Int>,
    val startAt: Long?
)

@Entity(tableName = "todos", indices = [Index("completed"), Index("missed"), Index("dueAt")])
data class TodoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val completed: Boolean,
    val createdAt: Long,
    val dueAt: Long?,
    val missed: Boolean
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val createdAt: Long
)

@Entity(tableName = "weather_settings")
data class WeatherSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val city: String,
    val language: String,
    val enabled: Boolean
)

@Entity(tableName = "storage_metadata")
data class StorageMetadataEntity(
    @PrimaryKey val key: String,
    val value: String
)
