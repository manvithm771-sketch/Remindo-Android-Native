package com.remindo.app.features.automation.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings

/** Immutable UI state for Automation, including its Weather settings and forecast. */
data class AutomationState(
    val automations: RemindoUiState<List<AutomationItem>> = RemindoUiState.Loading,
    val settings: RemindoUiState<WeatherSettings> = RemindoUiState.Loading,
    val forecast: RemindoUiState<DetailedWeather> = RemindoUiState.Loading,
    val isSaving: Boolean = false
)

/** One-time effects consumed by Automation and Weather screens. */
sealed interface AutomationFeatureEvent {
    data class ShowMessage(val message: String) : AutomationFeatureEvent
}
