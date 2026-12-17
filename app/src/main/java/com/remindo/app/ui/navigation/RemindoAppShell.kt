package com.remindo.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.remindo.app.common.designsystem.theme.RemindoTheme
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.platform.audio.NavigationTabSoundPlayer
import com.remindo.app.di.RemindoAppContainer

/** Root Compose shell: owns the five dashboard tabs and the application NavHost. */
@Composable
fun RemindoAppShell(
    appContainer: RemindoAppContainer,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    RemindoTheme {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val selectedDashboard = remember(currentRoute) {
            NativeNavigationPolicy.rootSelection(currentRoute)
        }
        val dashboardTabs = remember {
            listOf(
                RemindoDestination.Reminders,
                RemindoDestination.Automation,
                RemindoDestination.Todo,
                RemindoDestination.Profile,
                RemindoDestination.AccountSetup
            )
        }

        Scaffold(
            bottomBar = {
                if (selectedDashboard != null) {
                    NavigationBar {
                        dashboardTabs.forEach { destination ->
                            NavigationBarItem(
                                selected = selectedDashboard == destination,
                                onClick = {
                                    if (selectedDashboard != destination) {
                                        val soundKey = when (destination) {
                                            RemindoDestination.Automation -> "automation"
                                            RemindoDestination.Todo -> "todo"
                                            RemindoDestination.Profile -> "settings"
                                            RemindoDestination.AccountSetup -> "account"
                                            else -> "reminder"
                                        }
                                        NavigationTabSoundPlayer.play(soundKey)
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Text(destination.navigationMark) },
                                label = { Text(destination.navigationLabel) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            RemindoNavHost(
                navController = navController,
                appContainer = appContainer,
                modifier = Modifier.padding(innerPadding),
                startDestination = startDestination
            )
        }
    }
}
