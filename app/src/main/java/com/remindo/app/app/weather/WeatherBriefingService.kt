package com.remindo.app.app.weather

import android.content.Context
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.features.weather.data.provider.WeatherApiProvider

/**
 * Builds the spoken report from the same single forecast response used by the
 * Weather screen. No separate current-weather request is made.
 */
class WeatherBriefingService private constructor(context: Context) {
    private val weatherProvider = WeatherApiProvider(context)

    suspend fun createSpokenReport(city: String, language: String = "en"): String {
        val weather = weatherProvider.getDetailedWeather(city, language)
        return buildSpokenReport(weather)
    }

    private fun buildSpokenReport(weather: DetailedWeather): String {
        val location = listOf(weather.city, weather.country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { "your selected city" }
        val rain = if (weather.rainChancePercent > 0) {
            "The chance of rain is ${weather.rainChancePercent} percent."
        } else {
            "The forecast shows a low chance of rain."
        }
        return buildString {
            append("Weather report for ").append(location).append(". ")
            append("Weather data provided by WeatherAPI.com. ")
            append("Current temperature is ").append(weather.temperatureC)
                .append(" degrees Celsius, and it feels like ")
                .append(weather.feelsLikeC).append(" degrees. ")
            append("Current conditions: ").append(weather.condition).append(". ")
            append("Today's high is ").append(weather.highC)
                .append(" degrees and the low is ").append(weather.lowC).append(" degrees. ")
            append(rain).append(" ")
            append("Humidity is ").append(weather.humidityPercent)
                .append(" percent, with wind at ").append(weather.windKmh)
                .append(" kilometres per hour. ")
            if (weather.sunrise.isNotBlank() && weather.sunrise != "Unavailable") {
                append("Sunrise is ").append(weather.sunrise).append(". ")
            }
            if (weather.sunset.isNotBlank() && weather.sunset != "Unavailable") {
                append("Sunset is ").append(weather.sunset).append(".")
            }
            append("This information is for general use only. Forecasts may not be accurate for your exact location or time. Do not rely on it for safety-critical decisions.")
        }.trim()
    }

    companion object {
        fun create(context: Context): WeatherBriefingService =
            WeatherBriefingService(context.applicationContext)
    }
}
