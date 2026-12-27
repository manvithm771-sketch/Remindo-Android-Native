package com.remindo.app.domain.weather.provider

import com.remindo.app.domain.weather.model.DetailedWeather

/**
 * Provider boundary for weather data.
 *
 * Keep WeatherAPI-specific request/response details outside the domain layer so
 * another provider can replace it without changing UI or reminder scheduling.
 */
interface WeatherProvider {
    suspend fun getDetailedWeather(city: String, language: String = "en"): DetailedWeather
}
