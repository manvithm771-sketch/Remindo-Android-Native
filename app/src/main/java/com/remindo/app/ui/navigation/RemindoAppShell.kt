package com.remindo.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.theme.RemindoTheme
import com.remindo.app.core.navigation.RemindoDestination
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.platform.audio.NavigationTabSoundPlayer
import com.remindo.app.platform.host.ApplyNavigationBarStyle
import com.remindo.app.platform.host.ApplySystemBarStyle

private val BottomBrown = Color(0xFF382315)
private val BottomTan = Color(0xFFF4D9B0)
private val BottomText = Color(0xFFEAD6BD)
private val DashboardPaper = Color(0xFFFADFB6)

/** Dashboard navigation matching the four repository UI reference images. */
@Composable
fun RemindoAppShell(
    appContainer: RemindoAppContainer,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    RemindoTheme {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        ApplySystemBarStyle(currentRoute)
        ApplyNavigationBarStyle(currentRoute)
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
            containerColor = when {
                currentRoute == RemindoDestination.ReminderEditor.route -> DashboardPaper
                selectedDashboard == RemindoDestination.Profile ||
                    selectedDashboard == RemindoDestination.Reminders -> Color.Transparent
                selectedDashboard == RemindoDestination.Automation ||
                    selectedDashboard == RemindoDestination.Todo -> DashboardPaper
                else -> Color.Transparent
            },
            floatingActionButton = {
                if (selectedDashboard != null && currentRoute != RemindoDestination.Conversation.route) {
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(RemindoDestination.Conversation.route) },
                        containerColor = BottomBrown,
                        contentColor = BottomTan,
                        text = { Text("Talk to Remindo", fontFamily = RemindoFonts.Sniglet) }
                    )
                }
            },
            bottomBar = {
                if (selectedDashboard != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 53.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 356.dp)
                                .shadow(12.dp, RoundedCornerShape(40.dp))
                                .clip(RoundedCornerShape(40.dp))
                                .border(1.dp, Color(0xFF24140B), RoundedCornerShape(40.dp))
                                .background(BottomBrown)
                                .height(62.dp)
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            dashboardTabs.forEach { destination ->
                                val selected = selectedDashboard == destination
                                val (icon, soundKey) = when (destination) {
                                    RemindoDestination.Automation -> Icons.Filled.Share to "automation"
                                    RemindoDestination.Todo -> Icons.Filled.Checklist to "todo"
                                    else -> Icons.Filled.Alarm to "reminder"
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(32.dp))
                                        .background(if (selected) BottomTan else Color.Transparent)
                                        .then(
                                            if (selected) Modifier.border(
                                                width = 2.dp,
                                                color = BottomBrown,
                                                shape = RoundedCornerShape(32.dp)
                                            ) else Modifier
                                        )
                                        .clickable {
                                            NavigationTabSoundPlayer.play(soundKey)
                                            if (!selected) {
                                                navController.navigate(destination.route) {
                                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = destination.navigationLabel,
                                        tint = if (selected) BottomBrown else BottomTan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = destination.navigationLabel,
                                        color = if (selected) BottomBrown else BottomText,
                                        style = androidx.compose.ui.text.TextStyle(
                                            fontFamily = RemindoFonts.Sniglet,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                                            fontSize = 11.5.sp,
                                            lineHeight = 14.sp
                                        )
                                    )
                                }
                            }
                        }

                        val settingsSelected = selectedDashboard == RemindoDestination.Profile
                        Column(
                            modifier = Modifier
                                .size(60.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .border(1.dp, Color(0xFF24140B), CircleShape)
                                .background(if (settingsSelected) BottomTan else BottomBrown)
                                .clickable {
                                    NavigationTabSoundPlayer.play("settings")
                                    if (!settingsSelected) {
                                        navController.navigate(RemindoDestination.Profile.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = if (settingsSelected) BottomBrown else BottomTan,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            RemindoNavHost(
                navController = navController,
                appContainer = appContainer,
                modifier = if (currentRoute == RemindoDestination.Reminders.route ||
                    currentRoute == RemindoDestination.Profile.route ||
                    currentRoute == RemindoDestination.SettingsFaq.route ||
                    currentRoute == RemindoDestination.SettingsPermissions.route ||
                    currentRoute == RemindoDestination.SettingsFeatureRequest.route ||
                    currentRoute == RemindoDestination.TodoProgress.route ||
                    currentRoute == RemindoDestination.ReminderCalendar.route ||
                    currentRoute == RemindoDestination.TodoCalendar.route) {
                    Modifier
                } else if (currentRoute == RemindoDestination.Automation.route) {
                    Modifier.padding(top = innerPadding.calculateTopPadding())
                } else {
                    Modifier.padding(innerPadding)
                },
                startDestination = startDestination
            )
        }
    }
}
