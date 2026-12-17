package com.pixel.callreminderprototype.features.todo.presentation

import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.remindo.app.domain.todo.model.TodoItem

data class TodoFeatureState(
    val todos: RemindoUiState<List<TodoItem>> = RemindoUiState.Loading
)

sealed interface TodoFeatureEvent {
    data class ShowMessage(val message: String) : TodoFeatureEvent
}
