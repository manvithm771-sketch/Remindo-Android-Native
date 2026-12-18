package com.remindo.app.features.automation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.remindo.app.domain.automation.repository.AutomationRepository
import com.remindo.app.domain.weather.repository.WeatherRepository

/** Creates the combined Automation and Weather presentation model. */
class AutomationViewModelFactory(
    private val repository: AutomationRepository,
    private val weatherRepository: WeatherRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AutomationViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return AutomationViewModel(repository, weatherRepository) as T
    }
}
