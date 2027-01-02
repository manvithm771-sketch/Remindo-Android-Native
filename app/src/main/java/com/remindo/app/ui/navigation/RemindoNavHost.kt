package com.remindo.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.remindo.app.app.navigation.registerAutomationDestinations
import com.remindo.app.app.navigation.registerPlaceholderDestinations
import com.remindo.app.app.navigation.registerProfileAndOnboardingDestinations
import com.remindo.app.app.navigation.registerReminderDestinations
import com.remindo.app.app.navigation.registerTodoDestinations
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.features.conversation.presentation.registerConversationDestination

/** Composes the four dashboard graphs and their registered subpage destinations. */
@Composable
fun RemindoNavHost(
    navController: NavHostController,
    appContainer: RemindoAppContainer,
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        registerReminderDestinations(navController, appContainer)
        registerConversationDestination(navController, appContainer)
        registerTodoDestinations(navController, appContainer)
        registerAutomationDestinations(navController, appContainer)
        registerProfileAndOnboardingDestinations(navController, appContainer, context, sessionScope)
        registerPlaceholderDestinations()
    }
}
