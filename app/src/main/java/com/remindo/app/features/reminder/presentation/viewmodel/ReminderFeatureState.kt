package com.remindo.app.features.reminders.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.reminders.domain.model.ReminderItem

data class ReminderFeatureState(
    val reminders: RemindoUiState<List<ReminderItem>> = RemindoUiState.Loading
)

sealed interface ReminderFeatureEvent {
    data class ShowMessage(val message: String) : ReminderFeatureEvent
}
