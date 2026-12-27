package com.remindo.app.app.weather

import android.content.Context

/**
 * Weather briefing entry point retained for the existing Android reminder
 * flow. It stays inactive until the replacement weather provider is integrated.
 */
class WeatherBriefingService private constructor() {
    suspend fun createSpokenReport(city: String): String {
        throw IllegalStateException("Weather provider is not configured.")
    }

    companion object {
        fun create(context: Context): WeatherBriefingService = WeatherBriefingService()
    }
}
