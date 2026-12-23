package com.remindo.app.app.navigation

import com.remindo.app.core.navigation.RemindoDestination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.features.todo.presentation.TodoCalendarScreen
import com.remindo.app.features.todo.presentation.AddTaskScreen
import com.remindo.app.features.todo.presentation.TodoListScreen
import com.remindo.app.features.todo.presentation.TodoProgressScreen
import com.remindo.app.features.todo.presentation.TaskDetailsScreen
import com.remindo.app.features.todo.presentation.TodoViewModel

/** Registers To-do destinations and preserves the list-scoped ViewModel shared by child screens. */
fun NavGraphBuilder.registerTodoDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
        composable(RemindoDestination.Todo.route) {
            val todoViewModel: TodoViewModel = viewModel(factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            TodoListScreen(
                viewModel = todoViewModel,
                onOpenAddTodo = { navController.navigate(RemindoDestination.TodoEditor.route) },
                onOpenCalendar = { navController.navigate(RemindoDestination.TodoCalendar.route) },
                onOpenProgress = { navController.navigate(RemindoDestination.TodoProgress.route) },
                onOpenTaskDetails = { taskId ->
                    todoViewModel.selectTask(taskId)
                    navController.navigate(RemindoDestination.TodoTaskDetails.route + "?id=" + taskId)
                }
            )
        }

        composable(RemindoDestination.TodoEditor.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            AddTaskScreen(
                onBack = { navController.popBackStack() },
                onSave = { title, dueAt ->
                    todoViewModel.addTask(title, dueAt)
                    navController.popBackStack()
                }
            )
        }

        composable(RemindoDestination.TodoCalendar.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            TodoCalendarScreen(todoViewModel, onBack = { navController.popBackStack() })
        }


        composable(
            route = RemindoDestination.TodoTaskDetails.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            val todoState by todoViewModel.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val items = (todoState.todos as? RemindoUiState.Success)?.data
            val selected = items?.firstOrNull { it.id == id }
            if (selected != null) {
                TaskDetailsScreen(
                    item = selected,
                    onBack = { navController.popBackStack() },
                    onEdit = { taskId, title -> todoViewModel.updateTitle(taskId, title) },
                    onDelete = { taskId ->
                        todoViewModel.deleteTask(taskId)
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(RemindoDestination.TodoProgress.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            TodoProgressScreen(todoViewModel, onBack = { navController.popBackStack() })
        }
}
