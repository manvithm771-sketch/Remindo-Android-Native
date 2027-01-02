package com.remindo.app.features.conversation.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.di.RemindoAppContainer

fun NavGraphBuilder.registerConversationDestination(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
    composable(RemindoDestination.Conversation.route) {
        RemindoConversationScreen(
            appContainer = appContainer,
            onBack = { navController.popBackStack() }
        )
    }
}
