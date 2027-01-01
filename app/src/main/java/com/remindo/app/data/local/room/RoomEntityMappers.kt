package com.remindo.app.core.data.local.room

import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.settings.model.UserProfile
import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.todo.model.TodoItem
import com.remindo.app.domain.weather.model.WeatherSettings

private val supportedSpeechLanguages = setOf("hi", "kn", "te", "ta", "bn")

private fun normalizeSpeechLanguage(language: String): String =
    language.takeIf { it in supportedSpeechLanguages } ?: "hi"

internal fun ReminderEntity.toDomain() = ReminderItem(
    id, title, timeMillis, normalizeSpeechLanguage(language), repeat, enabled, description,
    completedOccurrenceAt, hiddenFromHome, startAt, followUpMinutes
)

internal fun ReminderItem.toEntity() = ReminderEntity(
    id, title, timeMillis, language, repeat, enabled, description,
    completedOccurrenceAt, hiddenFromHome, startAt, followUpMinutes
)

internal fun AutomationEntity.toDomain() = AutomationItem(
    id, type, title, city, hour, minute, normalizeSpeechLanguage(language), enabled,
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

internal fun WeatherSettingsEntity.toDomain() = WeatherSettings(city, normalizeSpeechLanguage(language), enabled)

internal fun WeatherSettings.toEntity() = WeatherSettingsEntity(
    id = 1, city = city, language = language, enabled = enabled
)
