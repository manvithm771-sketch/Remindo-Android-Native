package com.pixel.callreminderprototype.features.weather.data.repository

import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import com.pixel.callreminderprototype.core.data.local.room.toDomain
import com.pixel.callreminderprototype.core.data.local.room.toEntity
import com.pixel.callreminderprototype.features.weather.data.mapper.SpokenWeatherReportMapper
import android.content.Context
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.features.weather.domain.scheduling.WeatherAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Room-backed weather preferences with the existing forecast and alarm services. */
class WeatherRepositoryImpl(
    private val database: RemindoDatabase,
    private val alarmController: WeatherAlarmController
) : WeatherRepository {
    constructor(context: Context, alarmController: WeatherAlarmController) :
        this(RemindoDatabaseProvider.get(context), alarmController)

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

    override suspend fun getSpokenWeatherReportInput(city: String): SpokenWeatherReportInput =
        withContext(Dispatchers.IO) {
            val forecast = OpenMeteoWeatherDataSource.fetchForecast(
                city, forecastDays = 1, includeHourly = false
            )
            SpokenWeatherReportMapper.map(forecast.city, forecast.forecast)
        }

    override suspend fun getDetailedWeather(city: String): DetailedWeather =
        withContext(Dispatchers.IO) { OpenMeteoWeatherDataSource.fetchDetailedWeather(city) }
}
