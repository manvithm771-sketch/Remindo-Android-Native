package com.remindo.app.features.weather.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.weather.domain.model.DetailedWeather
import com.remindo.app.features.weather.domain.model.WeatherSettings

/** Immutable state for Weather settings and forecast presentation. */
data class WeatherFeatureState(
    val settings: RemindoUiState<WeatherSettings> = RemindoUiState.Loading,
    val forecast: RemindoUiState<DetailedWeather> = RemindoUiState.Loading,
    val isSaving: Boolean = false
)

/** One-time effects emitted by WeatherViewModel. */
sealed interface WeatherFeatureEvent {
    data class ShowMessage(val message: String) : WeatherFeatureEvent
}
