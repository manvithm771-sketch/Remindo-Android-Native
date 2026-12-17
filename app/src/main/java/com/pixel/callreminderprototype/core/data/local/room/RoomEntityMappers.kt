package com.pixel.callreminderprototype.core.data.local.room

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings

internal fun ReminderEntity.toDomain() = ReminderItem(
    id, title, timeMillis, language, repeat, enabled, description,
    completedOccurrenceAt, hiddenFromHome, startAt
)

internal fun ReminderItem.toEntity() = ReminderEntity(
    id, title, timeMillis, language, repeat, enabled, description,
    completedOccurrenceAt, hiddenFromHome, startAt
)

internal fun AutomationEntity.toDomain() = AutomationItem(
    id, type, title, city, hour, minute, language, enabled,
    category, subtitle, mealTiming, days, startAt
)

internal fun AutomationItem.toEntity() = AutomationEntity(
    id, type, title, city, hour, minute, language, enabled,
    category, subtitle, mealTiming, days, startAt
)

internal fun TodoEntity.toDomain() = TodoItem(
    id, title, completed, createdAt, dueAt, missed
)

internal fun TodoItem.toEntity() = TodoEntity(
    id, title, completed, createdAt, dueAt, missed
)

internal fun UserProfileEntity.toDomain() = UserProfile(
    name, phoneNumber, email, city, createdAt
)

internal fun UserProfile.toEntity() = UserProfileEntity(
    id = 1,
    name = name,
    phoneNumber = phoneNumber,
    email = email,
    city = city,
    createdAt = createdAt
)

internal fun WeatherSettingsEntity.toDomain() = WeatherSettings(city, language, enabled)

internal fun WeatherSettings.toEntity() = WeatherSettingsEntity(
    id = 1, city = city, language = language, enabled = enabled
)
