package com.remindo.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.remindo.app.common.designsystem.theme.RemindoTheme
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.platform.audio.NavigationTabSoundPlayer

private val BottomBrown = Color(0xFF382315)
private val BottomTan = Color(0xFFF4D9B0)
private val BottomText = Color(0xFFEAD6BD)

/** Root Compose shell with the three dashboard tabs and separate Settings control. */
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
                RemindoDestination.Todo
            )
        }

        Scaffold(
            containerColor = Color(0xFF050505),
            bottomBar = {
                if (selectedDashboard != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF050505))
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(40.dp))
                                .background(BottomBrown)
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            dashboardTabs.forEach { destination ->
                                val selected = selectedDashboard == destination
                                val (icon, soundKey) = when (destination) {
                                    RemindoDestination.Automation -> Icons.Filled.AutoAwesome to "automation"
                                    RemindoDestination.Todo -> Icons.Filled.Checklist to "todo"
                                    else -> Icons.Filled.Alarm to "reminder"
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable {
                                            if (!selected) {
                                                NavigationTabSoundPlayer.play(soundKey)
                                                navController.navigate(destination.route) {
                                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.foundation.layout.Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(icon, contentDescription = destination.navigationLabel, tint = BottomTan, modifier = Modifier.size(24.dp))
                                        Text(destination.navigationLabel, color = BottomText, fontSize = 11.sp, lineHeight = 15.sp)
                                    }
                                }
                            }
                        }
                        val settingsSelected = selectedDashboard == RemindoDestination.Profile
                        Row(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(if (settingsSelected) BottomTan else BottomBrown)
                                .border(1.dp, BottomTan.copy(alpha = 0.35f), CircleShape)
                                .clickable {
                                    if (!settingsSelected) {
                                        NavigationTabSoundPlayer.play("settings")
                                        navController.navigate(RemindoDestination.Profile.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = if (settingsSelected) BottomBrown else BottomTan, modifier = Modifier.size(30.dp))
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
