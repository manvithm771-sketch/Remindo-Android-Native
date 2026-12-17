package com.remindo.app.domain.weather.usecase

import com.remindo.app.domain.weather.repository.WeatherRepository
import com.remindo.app.domain.weather.policy.WeatherReportPolicy

/**
 * Builds the established spoken briefing from typed weather repository data.
 * The repository preserves the exact values and ISO timestamps used by the
 * existing spoken-weather flow; the policy remains pure Kotlin.
 */
class CreateSpokenWeatherBriefing(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(city: String): String {
        val input = weatherRepository.getSpokenWeatherReportInput(city)
        return WeatherReportPolicy.buildSpokenReport(input)
    }
}
