package com.remindo.app.features.weather.data.repository

import android.content.Context
import com.remindo.app.core.data.local.room.RemindoDatabase
import com.remindo.app.core.data.local.room.RemindoDatabaseProvider
import com.remindo.app.core.data.local.room.toDomain
import com.remindo.app.core.data.local.room.toEntity
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings
import com.remindo.app.domain.weather.repository.WeatherRepository
import com.remindo.app.domain.weather.provider.WeatherProvider
import com.remindo.app.features.weather.data.provider.WeatherApiProvider
import com.remindo.app.domain.weather.scheduling.WeatherAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Persists weather preferences and manages reminder scheduling.
 * Forecast retrieval remains intentionally unconfigured until the replacement
 * weather provider is selected and integrated.
 */
class WeatherRepositoryImpl(
    private val database: RemindoDatabase,
    private val alarmController: WeatherAlarmController,
    private val weatherProvider: WeatherProvider? = null
) : WeatherRepository {
    constructor(database: RemindoDatabase, alarmController: WeatherAlarmController, context: Context) :
        this(database, alarmController, WeatherApiProvider(context))

    constructor(context: Context, alarmController: WeatherAlarmController) :
        this(RemindoDatabaseProvider.get(context), alarmController, WeatherApiProvider(context))

    override suspend fun getSettings(): WeatherSettings = withContext(Dispatchers.IO) {
        database.weatherSettingsDao().get()?.toDomain() ?: WeatherSettings()
    }

    override suspend fun reconcileScheduledAlarm() {
        withContext(Dispatchers.IO) {
            val settings = database.weatherSettingsDao().get()?.toDomain() ?: WeatherSettings()
            val city = settings.city.trim()
            if (settings.enabled && city.isNotBlank()) {
                alarmController.scheduleNext(enabled = true, city = city)
            } else {
                alarmController.cancelScheduled()
            }
        }
    }

    override suspend fun saveSettings(settings: WeatherSettings) {
        withContext(Dispatchers.IO) {
            val normalized = settings.copy(city = settings.city.trim())
            database.weatherSettingsDao().save(normalized.toEntity())
            if (normalized.enabled && normalized.city.isNotBlank()) {
                alarmController.scheduleNext(enabled = true, city = normalized.city)
            } else {
                alarmController.cancelScheduled()
            }
        }
    }

    override suspend fun getDetailedWeather(city: String): DetailedWeather = withContext(Dispatchers.IO) {
        val language = database.weatherSettingsDao().get()?.toDomain()?.language ?: "en"
        requireNotNull(weatherProvider) { "Weather provider is not configured." }
            .getDetailedWeather(city, language)
    }
}
