package com.remindo.app.features.automation.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.automation.domain.model.AutomationItem

/** Immutable screen state for the native daily automation feature. */
data class AutomationFeatureState(
    val automations: RemindoUiState<List<AutomationItem>> = RemindoUiState.Loading
)

/** One-time effects consumed by the Automation UI. */
sealed interface AutomationFeatureEvent {
    data class ShowMessage(val message: String) : AutomationFeatureEvent
}
