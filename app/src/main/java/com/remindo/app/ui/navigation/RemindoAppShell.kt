package com.remindo.app.ui.navigation

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.remindo.app.common.designsystem.theme.RemindoTheme
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.platform.audio.NavigationTabSoundPlayer
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.platform.diagnostics.CrashDiagnostics

/** Root Compose shell: owns dashboard navigation and the last-crash diagnostic viewer. */
@Composable
fun RemindoAppShell(
    appContainer: RemindoAppContainer,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    RemindoTheme {
        val context = LocalContext.current
        val clipboard = LocalClipboardManager.current
        var crashReport by remember {
            mutableStateOf(CrashDiagnostics.readLastCrash(context))
        }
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

        crashReport?.let { report ->
            AlertDialog(
                onDismissRequest = { crashReport = null },
                title = { Text("Remindo crash report") },
                text = {
                    Text(
                        text = report.takeLast(14000),
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(report))
                        }
                    ) {
                        Text("Copy report")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            CrashDiagnostics.clearLastCrash(context)
                            crashReport = null
                        }
                    ) {
                        Text("Clear report")
                    }
                }
            )
        }
    }
}
