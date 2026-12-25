package com.remindo.app.features.todo.presentation

import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.core.presentation.state.RemindoViewModel
import com.remindo.app.core.common.MotivationQuotes
import com.remindo.app.domain.todo.model.TodoItem
import com.remindo.app.domain.todo.repository.TodoRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns transient To-do screen state and coordinates repository operations.
 * It does not access Context, JSON, alarms, or Android platform services.
 */
class TodoViewModel(
    private val repository: TodoRepository
) : RemindoViewModel<TodoFeatureState, TodoFeatureEvent>(TodoFeatureState()) {

    var selectedTaskId by mutableStateOf<String?>(null)
        private set

    fun selectTask(id: String) { selectedTaskId = id }

    fun selectedTask(): TodoItem? =
        (uiState.value.todos as? RemindoUiState.Success)?.data?.firstOrNull { it.id == selectedTaskId }

    private var motivationQuoteIndex = -1
    private val _motivationQuote = MutableStateFlow(MotivationQuotes.all.firstOrNull())
    val motivationQuote = _motivationQuote.asStateFlow()

    /** Advances once whenever the To-do List destination is entered. */
    fun showNextMotivationQuote() {
        val quotes = MotivationQuotes.all
        if (quotes.isEmpty()) return
        motivationQuoteIndex = (motivationQuoteIndex + 1) % quotes.size
        _motivationQuote.value = quotes[motivationQuoteIndex]
    }

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            updateUiState { it.copy(todos = RemindoUiState.Loading) }
            try {
                val items = repository.getAll()
                updateUiState { it.copy(todos = RemindoUiState.Success(items)) }
                onSuccess()
            } catch (_: Exception) {
                updateUiState {
                    it.copy(todos = RemindoUiState.Error("Unable to load tasks."))
                }
                sendUiEvent(TodoFeatureEvent.ShowMessage("Unable to load tasks."))
            }
        }
    }

    fun addTask(title: String, dueAt: Long?, onSaved: () -> Unit = {}) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) {
            emitMessage("Enter a task first.")
            return
        }
        mutate("Unable to add task.", onSuccess = onSaved) { repository.add(trimmed, dueAt) }
    }

    fun markCompleted(id: String) {
        if (!isTaskEligibleForOutcome(id)) return
        mutate("Unable to update task.") { repository.markCompleted(id) }
    }

    fun markMissed(id: String) {
        if (!isTaskEligibleForOutcome(id)) return
        mutate("Unable to update task.") { repository.markMissed(id) }
    }

    fun updateTitle(id: String, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) {
            emitMessage("Enter a task first.")
            return
        }
        mutate("Unable to update task.") { repository.updateTitle(id, trimmed) }
    }

    fun deleteTask(id: String) {
        mutate("Unable to delete task.") { repository.delete(id) }
    }

    fun clearCompleted() {
        mutate("Unable to clear completed tasks.") { repository.clearCompleted() }
    }

    private fun isTaskEligibleForOutcome(id: String): Boolean {
        val items = (uiState.value.todos as? RemindoUiState.Success)?.data.orEmpty()
        val item: TodoItem = items.firstOrNull { it.id == id } ?: return false
        val taskDay = todoStartOfDay(item.dueAt ?: item.createdAt)
        val today = todoStartOfDay(System.currentTimeMillis())
        if (taskDay > today) {
            emitMessage("This task is not due yet.")
            return false
        }
        return true
    }

    private fun mutate(
        errorMessage: String,
        onSuccess: () -> Unit = {},
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
                val items = repository.getAll()
                updateUiState { it.copy(todos = RemindoUiState.Success(items)) }
            } catch (_: Exception) {
                sendUiEvent(TodoFeatureEvent.ShowMessage(errorMessage))
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(TodoFeatureEvent.ShowMessage(message))
        }
    }
}
