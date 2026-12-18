package com.remindo.app.features.automation.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem

/** Immutable UI state for the Automation dashboard and its category screens. */
data class AutomationState(
    val automations: RemindoUiState<List<AutomationItem>> = RemindoUiState.Loading
)

/** One-time effects consumed by the Automation UI. */
sealed interface AutomationFeatureEvent {
    data class ShowMessage(val message: String) : AutomationFeatureEvent
}
