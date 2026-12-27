package com.remindo.app.app.navigation

import com.remindo.app.core.navigation.RemindoDestination

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.automation.presentation.AutomationScreen
import com.remindo.app.features.automation.presentation.AutomationEditorScreen
import com.remindo.app.features.automation.presentation.familycare.FamilyCareScreen
import com.remindo.app.features.automation.presentation.hydration.HydrationScreen
import com.remindo.app.features.automation.presentation.hydration.AddHydrationReminderScreen
import com.remindo.app.features.automation.presentation.screens.tablets.TabletsScreen
import com.remindo.app.features.automation.presentation.screens.tablets.AddTabletReminderScreen
import com.remindo.app.features.automation.presentation.screens.auto.AutoScreen
import com.remindo.app.features.automation.presentation.screens.auto.BillReminderCategoryScreen
import com.remindo.app.features.automation.presentation.screens.auto.AddCreditReminderScreen
import com.remindo.app.features.automation.presentation.screens.auto.AddBillReminderScreen
import com.remindo.app.features.automation.presentation.screens.auto.AddEmiReminderScreen
import com.remindo.app.features.automation.presentation.screens.auto.AddAutoReminderScreen
import com.remindo.app.features.automation.presentation.screens.weather.add.AddWeatherReportScreen
import com.remindo.app.features.automation.presentation.AutomationViewModel
import com.remindo.app.features.weather.presentation.WeatherScreen
import com.remindo.app.features.profile.presentation.ProfileViewModel

/** Registers weather and automation destinations, including their shared editor route. */
fun NavGraphBuilder.registerAutomationDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
        composable(RemindoDestination.Weather.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            val automationState by automationViewModel.uiState.collectAsStateWithLifecycle()
            val scheduledWeatherReports = (automationState.automations as? RemindoUiState.Success)
                ?.data
                ?.filter { it.type == "WEATHER" }
                ?.sortedWith(compareBy({ it.hour }, { it.minute }))
                ?.map { item ->
                    com.remindo.app.features.weather.presentation.WeatherScheduledReport(
                        id = item.id,
                        city = item.city,
                        hour = item.hour,
                        minute = item.minute,
                        days = item.days.map { it.toString() },
                        enabled = item.enabled,
                        startAt = item.startAt,
                        followUpMinutes = item.followUpMinutes
                    )
                }
                .orEmpty()
            AutomationEventEffect(automationViewModel)
            WeatherScreen(
                viewModel = automationViewModel,
                scheduledReports = scheduledWeatherReports,
                onBack = { navController.popBackStack() },
                onAddWeatherReport = { navController.navigate(RemindoDestination.WeatherAdd.route + "?city=" + Uri.encode((automationViewModel.uiState.value.settings as? RemindoUiState.Success)?.data?.city.orEmpty())) },
                onOpenWeatherReportDetails = { reportId -> navController.navigate(RemindoDestination.WeatherDetails.route + "?id=" + Uri.encode(reportId)) }
            )
        }

        composable(
            route = RemindoDestination.WeatherDetails.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val weatherItems = (state.automations as? RemindoUiState.Success)?.data
                ?.filter { it.type == "WEATHER" }
                ?.sortedWith(compareBy({ it.hour }, { it.minute }))
                .orEmpty()
            val selected = weatherItems.firstOrNull { it.id == entry.arguments?.getString("id") }
            if (selected == null) {
                Text("Weather report could not be found.", modifier = Modifier.padding(24.dp))
            } else {
                com.remindo.app.features.weather.presentation.WeatherReportDetailsScreen(
                    item = selected,
                    index = weatherItems.indexOf(selected),
                    onBack = { navController.popBackStack() },
                    onEdit = { report ->
                        navController.navigate(RemindoDestination.WeatherAdd.route + "?id=" + Uri.encode(report.id))
                    },
                    onDelete = { reportId ->
                        vm.delete(reportId)
                        navController.popBackStack(RemindoDestination.Weather.route, false)
                    }
                )
            }
        }

        composable(RemindoDestination.Automation.route) {
            val automationViewModel: AutomationViewModel = viewModel(factory = appContainer.automationViewModelFactory)
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            AutomationEventEffect(automationViewModel)
            AutomationScreen(automationViewModel, profileViewModel) { category ->
                val destination = when (category) {
                    "weather" -> RemindoDestination.Weather
                    "tablets" -> RemindoDestination.Tablets
                    "hydration" -> RemindoDestination.Hydration
                    "digital_detox" -> RemindoDestination.DigitalDetox
                    "family_care" -> RemindoDestination.FamilyCare
                    else -> RemindoDestination.AutoReminder
                }
                navController.navigate(destination.route)
            }
        }

        composable(RemindoDestination.Tablets.route) {
            val parentEntry = remember(navController) { navController.getBackStackEntry(RemindoDestination.Automation.route) }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            TabletsScreen(
                vm,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(RemindoDestination.TabletsAdd.route) },
                onOpenDetails = { item ->
                    navController.navigate(RemindoDestination.TabletsDetails.route + "?id=" + Uri.encode(item.id))
                }
            )
        }
        composable(
            route = RemindoDestination.TabletsDetails.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            when (val result = state.automations) {
                RemindoUiState.Loading -> Text("Loading tablet reminder…", modifier = Modifier.padding(24.dp))
                is RemindoUiState.Error -> Text(result.message, modifier = Modifier.padding(24.dp))
                is RemindoUiState.Success -> {
                    val tabletItems = result.data
                        .filter { it.type == "REMINDER" && it.category == "tablets" }
                        .sortedWith(compareBy({ it.hour }, { it.minute }))
                    val selected = tabletItems.firstOrNull { it.id == entry.arguments?.getString("id") }
                    if (selected == null) {
                        Text("This tablet reminder could not be found.", modifier = Modifier.padding(24.dp))
                    } else {
                        com.remindo.app.features.automation.presentation.screens.tablets.TabletsReminderDetailsScreen(
                            item = selected,
                            index = tabletItems.indexOf(selected),
                            onBack = { navController.popBackStack() },
                            onEdit = { item ->
                                navController.navigate(RemindoDestination.TabletsAdd.route + "?id=" + Uri.encode(item.id))
                            },
                            onDelete = { itemId ->
                                vm.delete(itemId)
                                navController.popBackStack(RemindoDestination.Tablets.route, false)
                            }
                        )
                    }
                }
            }
        }
        composable(
            route = RemindoDestination.TabletsAdd.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull {
                it.id == entry.arguments?.getString("id") && it.category == "tablets"
            }
            AddTabletReminderScreen(
                selected,
                onBack = { navController.popBackStack() },
                onSave = { item ->
                    vm.save(item)
                    if (!navController.popBackStack(RemindoDestination.AutoReminder.route, false)) {
                        navController.popBackStack()
                    }
                },
                onDelete = { itemId ->
                    vm.delete(itemId)
                    navController.popBackStack(RemindoDestination.Tablets.route, false)
                }
            )
        }
        composable(RemindoDestination.AutoReminder.route) {
            val parentEntry=remember(navController){navController.getBackStackEntry(RemindoDestination.Automation.route)}
            val vm: AutomationViewModel=viewModel(parentEntry,factory=appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            AutoScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(RemindoDestination.AutoReminderAdd.route) },
                onEdit = { item ->
                    when (item.category) {
                        "bill" -> navController.navigate(RemindoDestination.BillReminderAdd.route + "?id=" + Uri.encode(item.id))
                        "emi" -> navController.navigate(RemindoDestination.EmiReminderAdd.route + "?id=" + Uri.encode(item.id))
                        "credit_card" -> navController.navigate(RemindoDestination.AutomationEditor.route + "?category=credit_card&id=" + Uri.encode(item.id) + "&city=")
                        else -> navController.navigate(RemindoDestination.AutoReminderAdd.route + "?id=" + Uri.encode(item.id))
                    }
                },
                onOpenCategory = { category ->
                    when (category) {
                        "bill" -> navController.navigate(RemindoDestination.BillReminderAdd.route)
                        "emi" -> navController.navigate(RemindoDestination.EmiReminderAdd.route)
                        "credit_card" -> navController.navigate(RemindoDestination.AutomationEditor.route + "?category=credit_card&city=")
                    }
                }
            )
        }
        composable(RemindoDestination.CreditCardReminders.route) {
            val parentEntry = remember(navController) { navController.getBackStackEntry(RemindoDestination.Automation.route) }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            val profileViewModel: ProfileViewModel = viewModel(parentEntry, factory = appContainer.profileViewModelFactory)
            AutomationEventEffect(vm)
            BillReminderCategoryScreen(vm, category = "credit_card", profileViewModel = profileViewModel, onBack = { navController.popBackStack() }, onAdd = {
                navController.navigate(RemindoDestination.AutomationEditor.route + "?category=credit_card&city=")
            }, onEdit = { item ->
                navController.navigate(RemindoDestination.AutomationEditor.route + "?category=credit_card&id=" + Uri.encode(item.id) + "&city=")
            })
        }
        composable(RemindoDestination.BillReminders.route) {
            val parentEntry = remember(navController) { navController.getBackStackEntry(RemindoDestination.Automation.route) }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            val profileViewModel: ProfileViewModel = viewModel(parentEntry, factory = appContainer.profileViewModelFactory)
            AutomationEventEffect(vm)
            BillReminderCategoryScreen(vm, category = "bill", profileViewModel = profileViewModel, onBack = { navController.popBackStack() }, onAdd = {
                navController.navigate(RemindoDestination.BillReminderAdd.route)
            }, onEdit = { item ->
                navController.navigate(RemindoDestination.BillReminderAdd.route + "?id=" + Uri.encode(item.id))
            })
        }
        composable(
            route = RemindoDestination.BillReminderAdd.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull {
                it.id == id && it.category == "bill"
            }
            AddBillReminderScreen(
                item = selected,
                onBack = { navController.popBackStack() },
                onSave = { item ->
                    vm.save(item)
                    if (!navController.popBackStack(RemindoDestination.AutoReminder.route, false)) {
                        navController.popBackStack()
                    }
                }
            )
        }
        composable(RemindoDestination.EmiReminders.route) {
            val parentEntry = remember(navController) { navController.getBackStackEntry(RemindoDestination.Automation.route) }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            val profileViewModel: ProfileViewModel = viewModel(parentEntry, factory = appContainer.profileViewModelFactory)
            AutomationEventEffect(vm)
            BillReminderCategoryScreen(vm, category = "emi", profileViewModel = profileViewModel, onBack = { navController.popBackStack() }, onAdd = {
                navController.navigate(RemindoDestination.EmiReminderAdd.route)
            }, onEdit = { item ->
                navController.navigate(RemindoDestination.EmiReminderAdd.route + "?id=" + Uri.encode(item.id))
            })
        }
        composable(
            route = RemindoDestination.EmiReminderAdd.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val vm: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull {
                it.id == id && it.category == "emi"
            }
            AddEmiReminderScreen(
                item = selected,
                onBack = { navController.popBackStack() },
                onSave = { item ->
                    vm.save(item)
                    if (!navController.popBackStack(RemindoDestination.AutoReminder.route, false)) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RemindoDestination.AutoReminderAdd.route + "?id={id}",arguments=listOf(navArgument("id"){type=NavType.StringType;nullable=true;defaultValue=null})){entry->
            val parentEntry=remember(navController){navController.getBackStackEntry(RemindoDestination.Automation.route)}
            val vm:AutomationViewModel=viewModel(parentEntry,factory=appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val selected=(state.automations as? RemindoUiState.Success)?.data?.firstOrNull{it.id==entry.arguments?.getString("id") && it.category=="auto"}
            AddAutoReminderScreen(selected,onBack={navController.popBackStack()},onSave={vm.save(it);navController.popBackStack()},onDelete={vm.delete(it);navController.popBackStack()})
        }
        composable(RemindoDestination.FamilyCare.route) {
            FamilyCareScreen(
                onBack = { navController.popBackStack() },
                onOpenTablets = { navController.navigate(RemindoDestination.Tablets.route) },
                onOpenReminders = { navController.navigate(RemindoDestination.Reminders.route) }
            )
        }

        composable(RemindoDestination.DigitalDetox.route) {
            com.remindo.app.features.automation.presentation.digitaldetox.DigitalDetoxScreen(
                onBack = { navController.popBackStack() },
                onOpenAppOpening = { navController.navigate(RemindoDestination.DigitalDetoxAppOpening.route) },
                onOpenDoomScrolling = { navController.navigate(RemindoDestination.DigitalDetoxDoomScrolling.route) },
                onOpenAppUsage = { navController.navigate(RemindoDestination.DigitalDetoxAppUsage.route) }
            )
        }
        composable(RemindoDestination.DigitalDetoxAppOpening.route) {
            com.remindo.app.features.automation.presentation.digitaldetox.AppOpeningScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(RemindoDestination.DigitalDetoxDoomScrolling.route) {
            com.remindo.app.features.automation.presentation.digitaldetox.DoomScrollingScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(RemindoDestination.DigitalDetoxAppUsage.route) {
            com.remindo.app.features.automation.presentation.digitaldetox.AppUsageScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(RemindoDestination.Hydration.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            HydrationScreen(
                viewModel = automationViewModel,
                onBack = { navController.popBackStack() },
                onAddHydrationReminder = { navController.navigate(RemindoDestination.HydrationAdd.route) },
                onEditHydrationReminder = { item ->
                    navController.navigate(RemindoDestination.HydrationAdd.route + "?id=" + Uri.encode(item.id))
                }
            )
        }

        composable(
            route = RemindoDestination.HydrationAdd.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            val state by automationViewModel.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull {
                it.id == id && it.category == "hydration"
            }
            AddHydrationReminderScreen(
                item = selected,
                onBack = { navController.popBackStack() },
                onSave = { item ->
                    automationViewModel.save(item)
                    navController.popBackStack()
                },
                onDelete = { itemId ->
                    automationViewModel.delete(itemId)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = RemindoDestination.AutomationEditor.route + "?category={category}&id={id}&city={city}",
            arguments = listOf(
                navArgument("category") { type = NavType.StringType; defaultValue = "auto" },
                navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("city") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val category = entry.arguments?.getString("category") ?: "auto"
            val parentEntry = remember(navController, category) {
                navController.getBackStackEntry(
                    if (category == "weather") RemindoDestination.Weather.route else RemindoDestination.Automation.route
                )
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            val state by automationViewModel.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull { candidate ->
                candidate.id == id && (
                    if (category == "weather") candidate.type == "WEATHER"
                    else candidate.type == "REMINDER" && candidate.category == category
                )
            }
            when {
                id != null && state.automations !is RemindoUiState.Success -> {
                    Text("Loading automation…", modifier = Modifier.padding(24.dp))
                }
                id != null && selected == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("This automation could not be found.", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                category == "credit_card" -> AddCreditReminderScreen(
                    item = selected,
                    onBack = { navController.popBackStack() },
                    onSave = { item ->
                        automationViewModel.save(item)
                        if (!navController.popBackStack(RemindoDestination.AutoReminder.route, false)) {
                            navController.popBackStack()
                        }
                    },
                    onDelete = { itemId ->
                        automationViewModel.delete(itemId)
                        navController.popBackStack()
                    }
                )
                else -> AutomationEditorScreen(
                    category = category,
                    item = selected,
                    defaultCity = entry.arguments?.getString("city").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onSave = { item ->
                        automationViewModel.save(item)
                        navController.popBackStack()
                    },
                    onDelete = { itemId ->
                        automationViewModel.delete(itemId)
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(RemindoDestination.WeatherAdd.route + "?id={id}&city={city}",arguments=listOf(navArgument("id"){type=NavType.StringType;nullable=true;defaultValue=null},navArgument("city"){type=NavType.StringType;defaultValue=""})){entry->
            val parentEntry=remember(navController){navController.getBackStackEntry(RemindoDestination.Automation.route)}
            val vm:AutomationViewModel=viewModel(parentEntry,factory=appContainer.automationViewModelFactory)
            AutomationEventEffect(vm)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val selected=(state.automations as? RemindoUiState.Success)?.data?.firstOrNull{it.id==entry.arguments?.getString("id") && it.type=="WEATHER"}
            AddWeatherReportScreen(selected,entry.arguments?.getString("city").orEmpty(),onBack={navController.popBackStack()},onSave={vm.save(it);navController.popBackStack()},onDelete={vm.delete(it);navController.popBackStack()})
        }
}
