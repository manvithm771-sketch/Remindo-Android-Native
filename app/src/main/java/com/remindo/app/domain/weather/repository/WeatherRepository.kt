package com.remindo.app.domain.weather.repository

import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings

/**
 * Domain-facing boundary for weather configuration, forecast retrieval and
 * reminder scheduling. A weather provider will be connected here later.
 */
interface WeatherRepository {
    suspend fun getSettings(): WeatherSettings
    suspend fun reconcileScheduledAlarm()
    suspend fun saveSettings(settings: WeatherSettings)
    suspend fun getDetailedWeather(city: String): DetailedWeather
}
