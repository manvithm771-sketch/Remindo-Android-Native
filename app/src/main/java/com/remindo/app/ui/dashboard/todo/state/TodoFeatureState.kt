package com.remindo.app.features.todo.presentation

import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.todo.model.TodoItem

data class TodoFeatureState(
    val todos: RemindoUiState<List<TodoItem>> = RemindoUiState.Loading
)

sealed interface TodoFeatureEvent {
    data class ShowMessage(val message: String) : TodoFeatureEvent
}
