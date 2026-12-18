package com.remindo.app.features.automation.presentation

import androidx.lifecycle.viewModelScope
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.core.presentation.state.RemindoViewModel
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.repository.AutomationRepository
import com.remindo.app.domain.weather.model.WeatherSettings
import com.remindo.app.domain.weather.repository.WeatherRepository
import kotlinx.coroutines.launch

/**
 * Owns Automation and Weather presentation state. Persistence, forecasts and
 * alarm scheduling remain delegated to their domain repository contracts.
 */
class AutomationViewModel(
    private val repository: AutomationRepository,
    private val weatherRepository: WeatherRepository
) : RemindoViewModel<AutomationState, AutomationFeatureEvent>(AutomationState()) {

    init {
        refresh()
        refreshWeather()
    }

    fun refresh() {
        viewModelScope.launch {
            updateUiState { it.copy(automations = RemindoUiState.Loading) }
            try {
                val items = repository.getAll()
                updateUiState { it.copy(automations = RemindoUiState.Success(items)) }
            } catch (_: Exception) {
                updateUiState {
                    it.copy(automations = RemindoUiState.Error("Unable to load automations."))
                }
                emitMessage("Unable to load automations.")
            }
        }
    }

    fun save(item: AutomationItem) {
        val validationMessage = validate(item)
        if (validationMessage != null) {
            emitMessage(validationMessage)
            return
        }
        mutate(
            successMessage = "Automation saved.",
            errorMessage = "Unable to save automation."
        ) {
            repository.save(item.copy(days = emptyList()))
        }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        if (id.isBlank()) {
            emitMessage("Unable to identify this automation.")
            return
        }
        mutate(
            successMessage = if (enabled) "Automation enabled." else "Automation paused.",
            errorMessage = "Unable to update automation."
        ) {
            repository.setEnabled(id, enabled)
        }
    }

    fun delete(id: String) {
        if (id.isBlank()) {
            emitMessage("Unable to identify this automation.")
            return
        }
        mutate(
            successMessage = "Automation deleted.",
            errorMessage = "Unable to delete automation."
        ) {
            repository.delete(id)
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            updateUiState {
                it.copy(
                    settings = if (it.settings is RemindoUiState.Success) it.settings else RemindoUiState.Loading,
                    forecast = if (it.forecast is RemindoUiState.Success) it.forecast else RemindoUiState.Loading
                )
            }
            try {
                val weatherSettings = weatherRepository.getSettings()
                updateUiState { it.copy(settings = RemindoUiState.Success(weatherSettings)) }
                loadForecast(weatherSettings.city)
            } catch (_: Exception) {
                updateUiState {
                    it.copy(
                        settings = RemindoUiState.Error("Unable to load weather settings."),
                        forecast = RemindoUiState.Error("Weather settings are unavailable.")
                    )
                }
                emitMessage("Unable to load weather settings.")
            }
        }
    }

    fun saveWeatherSettings(city: String, language: String, enabled: Boolean) {
        val normalizedCity = city.trim()
        val normalizedLanguage = language.trim().ifBlank { "en" }
        if (enabled && normalizedCity.isBlank()) {
            emitMessage("Enter a city before enabling weather reminders.")
            return
        }

        viewModelScope.launch {
            updateUiState { it.copy(isSaving = true) }
            try {
                val weatherSettings = WeatherSettings(
                    city = normalizedCity,
                    language = normalizedLanguage,
                    enabled = enabled
                )
                weatherRepository.saveSettings(weatherSettings)
                updateUiState {
                    it.copy(
                        settings = RemindoUiState.Success(weatherSettings),
                        isSaving = false
                    )
                }
                loadForecast(weatherSettings.city)
                emitMessage("Weather settings saved.")
            } catch (_: Exception) {
                updateUiState { it.copy(isSaving = false) }
                emitMessage("Unable to save weather settings.")
            }
        }
    }

    fun retryForecast() {
        val weatherSettings = (uiState.value.settings as? RemindoUiState.Success)?.data
        if (weatherSettings == null || weatherSettings.city.isBlank()) {
            refreshWeather()
        } else {
            viewModelScope.launch { loadForecast(weatherSettings.city) }
        }
    }

    private suspend fun loadForecast(city: String) {
        if (city.isBlank()) {
            updateUiState {
                it.copy(forecast = RemindoUiState.Error("Add a city to view its forecast."))
            }
            return
        }
        updateUiState { it.copy(forecast = RemindoUiState.Loading) }
        try {
            val weather = weatherRepository.getDetailedWeather(city)
            updateUiState { it.copy(forecast = RemindoUiState.Success(weather)) }
        } catch (_: Exception) {
            updateUiState {
                it.copy(
                    forecast = RemindoUiState.Error(
                        "Unable to load the forecast. Check the city and connection, then retry."
                    )
                )
            }
            emitMessage("Unable to load the weather forecast.")
        }
    }

    private fun validate(item: AutomationItem): String? {
        if (item.id.isBlank()) return "Unable to identify this automation."
        if (item.type != "REMINDER" && item.type != "WEATHER") {
            return "Choose a supported automation type."
        }
        if (item.hour !in 0..23 || item.minute !in 0..59) {
            return "Choose a valid daily time."
        }
        if (item.type == "WEATHER" && item.city.isBlank()) {
            return "Enter a city for the weather automation."
        }
        if (item.type == "REMINDER" && item.title.isBlank()) {
            return "Enter an automation title."
        }
        return null
    }

    private fun mutate(
        successMessage: String,
        errorMessage: String,
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
                val items = repository.getAll()
                updateUiState { it.copy(automations = RemindoUiState.Success(items)) }
                emitMessage(successMessage)
            } catch (_: Exception) {
                emitMessage(errorMessage)
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(AutomationFeatureEvent.ShowMessage(message))
        }
    }
}
