package com.remindo.app.features.reminders.presentation

import androidx.lifecycle.viewModelScope
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.core.presentation.state.RemindoViewModel
import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository
import kotlinx.coroutines.launch

/** Owns reminder feature state and delegates persistence/scheduling to its repository. */
class ReminderViewModel(
    private val repository: ReminderRepository
) : RemindoViewModel<ReminderFeatureState, ReminderFeatureEvent>(ReminderFeatureState()) {

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            // Keep the last successful list visible while refreshing after navigation or
            // returning to the foreground. Only the initial load should show Loading.
            try {
                val reminders = repository.getAll()
                updateUiState { it.copy(reminders = RemindoUiState.Success(reminders)) }
            } catch (_: Exception) {
                val hasExistingData = uiState.value.reminders is RemindoUiState.Success
                if (!hasExistingData) {
                    updateUiState { it.copy(reminders = RemindoUiState.Error("Unable to load reminders.")) }
                    sendUiEvent(ReminderFeatureEvent.ShowMessage("Unable to load reminders."))
                } else {
                    sendUiEvent(ReminderFeatureEvent.ShowMessage("Unable to refresh reminders. Showing the last saved list."))
                }
            }
        }
    }

    fun save(item: ReminderItem, onSaved: () -> Unit = {}) {
        if (item.title.isBlank()) {
            emitMessage("Enter a reminder name.")
            return
        }
        if (item.description.isBlank()) {
            emitMessage("Enter what you want to be reminded about.")
            return
        }
        if (item.timeMillis < System.currentTimeMillis() + 60_000L) {
            emitMessage("Choose a time in the next minute or later.")
            return
        }
        mutate("Unable to save reminder.", onSuccess = onSaved) { repository.save(item) }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        mutate("Unable to update reminder.") { repository.setEnabled(id, enabled) }
    }

    fun delete(id: String) {
        mutate("Unable to delete reminder.") { repository.delete(id) }
    }

    private fun mutate(message: String, onSuccess: () -> Unit = {}, operation: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                operation()
                val reminders = repository.getAll()
                updateUiState { it.copy(reminders = RemindoUiState.Success(reminders)) }
                onSuccess()
                sendUiEvent(ReminderFeatureEvent.ShowMessage("Reminder updated."))
            } catch (_: Exception) {
                sendUiEvent(ReminderFeatureEvent.ShowMessage(message))
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch { sendUiEvent(ReminderFeatureEvent.ShowMessage(message)) }
    }
}
