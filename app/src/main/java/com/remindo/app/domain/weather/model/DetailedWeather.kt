package com.remindo.app.domain.weather.model

/**
 * Weather data consumed by the native weather feature.
 * Provider-neutral weather values consumed by the native weather feature.
 */
data class DetailedWeather(
    val city: String,
    val country: String,
    val temperatureC: Int,
    val feelsLikeC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val rainChancePercent: Int,
    val sunrise: String,
    val sunset: String,
    val hourlySummary: String,
    val hourlySlots: List<HourlyWeatherSlot>
)
