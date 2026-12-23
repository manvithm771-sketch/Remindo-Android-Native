package com.remindo.app.app.navigation

import com.remindo.app.core.navigation.RemindoDestination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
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
                    navController.navigate(RemindoDestination.TodoTaskDetails.route)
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


        composable(RemindoDestination.TodoTaskDetails.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            val item = todoViewModel.selectedTask()
            if (item != null) {
                TaskDetailsScreen(
                    item = item,
                    onBack = { navController.popBackStack() },
                    onEdit = { id, title -> todoViewModel.updateTitle(id, title) },
                    onDelete = {
                        todoViewModel.deleteTask(it)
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
