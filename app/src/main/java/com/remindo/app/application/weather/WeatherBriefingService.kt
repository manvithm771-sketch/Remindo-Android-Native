package com.remindo.app.application.weather

import android.content.Context
import com.remindo.app.application.di.RemindoAppContainer
import com.remindo.app.features.weather.domain.usecase.CreateSpokenWeatherBriefing

/**
 * Application-level entry point for weather briefings requested by Android
 * platform events. Concrete feature and platform implementations are assembled
 * here so Telecom adapters never reach into weather data internals.
 */
class WeatherBriefingService private constructor(
    private val createSpokenWeatherBriefing: CreateSpokenWeatherBriefing
) {
    suspend fun createSpokenReport(city: String): String =
        createSpokenWeatherBriefing(city)

    companion object {
        fun create(context: Context): WeatherBriefingService {
            val appContext = context.applicationContext
            val repository = RemindoAppContainer(appContext).weatherRepository
            return WeatherBriefingService(CreateSpokenWeatherBriefing(repository))
        }
    }
}
