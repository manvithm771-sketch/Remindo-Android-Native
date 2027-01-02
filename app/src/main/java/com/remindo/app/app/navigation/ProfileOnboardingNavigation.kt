package com.remindo.app.app.navigation

import com.remindo.app.core.navigation.RemindoDestination

import android.content.Context
import android.widget.Toast
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.core.presentation.events.NativeUiEventBus
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.onboarding.presentation.OnboardingFeatureEvent
import com.remindo.app.features.onboarding.presentation.OnboardingGateScreen
import com.remindo.app.features.onboarding.presentation.OnboardingPermissionAction
import com.remindo.app.features.onboarding.presentation.OnboardingPermissionsScreen
import com.remindo.app.features.onboarding.presentation.OnboardingViewModel
import com.remindo.app.features.profile.presentation.AccountSetupScreen
import com.remindo.app.features.profile.presentation.CityLocationRequest
import com.remindo.app.platform.location.CityLocationPermissionHost
import com.remindo.app.platform.auth.GoogleFirebaseSignIn
import com.remindo.app.features.profile.presentation.SettingsScreen
import com.remindo.app.features.profile.presentation.ProfileViewModel
import com.remindo.app.ui.dashboard.settings.screens.faq.FaqScreen
import com.remindo.app.ui.dashboard.settings.screens.permissions.PermissionsScreen
import com.remindo.app.ui.dashboard.settings.screens.feature_request.FeatureRequestAndIssueScreen
import com.remindo.app.platform.permission.NativeOnboardingPermissionHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private fun CityLocationPermissionHost?.asCityLocationRequest(): CityLocationRequest? =
    this?.let { host ->
        { onCityDetected, onError ->
            host.requestCityLocation(onCityDetected, onError)
        }
    }


/** Starts Google Identity sign-in, exchanges the ID token with Firebase, then saves the profile. */
private fun beginGoogleSignIn(
    context: Context,
    profileViewModel: ProfileViewModel,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            val firebaseUser = GoogleFirebaseSignIn.signIn(context)
            val email = firebaseUser.email
            if (email.isNullOrBlank()) {
                Toast.makeText(context, "Google did not return an email address. Try another account.", Toast.LENGTH_LONG).show()
                return@launch
            }
            profileViewModel.updateEmail(email)
            profileViewModel.saveProfile()
        } catch (error: Exception) {
            Log.e("RemindoGoogleAuth", "GOOGLE_FIREBASE_SIGN_IN_FAILED", error)
            val message = when {
                error is com.google.firebase.auth.FirebaseAuthException &&
                    error.errorCode.contains("OPERATION_NOT_ALLOWED") ->
                    "Google sign-in is disabled. Enable Google in Firebase Authentication > Sign-in method."
                error is androidx.credentials.exceptions.GetCredentialException ->
                    "Google account selection failed: ${error.message ?: error.javaClass.simpleName}"
                else -> "Google sign-in failed: ${error.localizedMessage ?: error.javaClass.simpleName}"
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
}

/** Registers account, profile and permission onboarding destinations. */
fun NavGraphBuilder.registerProfileAndOnboardingDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer,
    context: Context,
    sessionScope: CoroutineScope
) {
        composable(RemindoDestination.OnboardingGate.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val permissionHost = remember(context) {
                NativeOnboardingPermissionHost.find(context)
            }

            LaunchedEffect(permissionHost) {
                // Resolve the gate exactly once from the profile's initial load.
                // The gate and account form share a ProfileViewModel; observing
                // the whole state here would re-run this decision after account
                // edits/save and can race Account Setup -> Permissions.
                val initialProfileState = profileViewModel.uiState.first {
                    it.profile !is RemindoUiState.Loading
                }
                if (navController.currentDestination?.route != RemindoDestination.OnboardingGate.route) {
                    Log.w("RemindoOnboarding", "GATE_ABORT route=${navController.currentDestination?.route}")
                    OnboardingNavigationTrace.record("GATE ABORT route=${navController.currentDestination?.route}")
                    return@LaunchedEffect
                }

                val loadedProfile = initialProfileState.profile as? RemindoUiState.Success
                val profile = loadedProfile?.data
                val permissionStatus = profile?.let { permissionHost?.readPermissionStatus() }
                val gateDecision = NativeAppEntryPolicy.resolve(
                    profileLoaded = loadedProfile != null,
                    profileExists = profile != null,
                    city = profile?.city,
                    permissionCheckAvailable = permissionHost != null,
                    permissionsComplete = permissionStatus?.isComplete == true
                )
                Log.i("RemindoOnboarding", "GATE_DECISION decision=$gateDecision profileExists=${profile != null} cityPresent=${!profile?.city.isNullOrBlank()} permissionHost=${permissionHost != null} permissionsComplete=${permissionStatus?.isComplete} route=${navController.currentDestination?.route}")
                OnboardingNavigationTrace.record("GATE $gateDecision profile=${profile != null} city=${!profile?.city.isNullOrBlank()} perms=${permissionStatus?.isComplete}")
                when (
                    gateDecision
                ) {
                    NativeAppEntryPolicy.Decision.WAIT -> Unit
                    // The account form is rendered directly on the gate while the
                    // profile is new or incomplete; do not navigate through a loading page.
                    NativeAppEntryPolicy.Decision.ACCOUNT_SETUP -> Unit
                    NativeAppEntryPolicy.Decision.PERMISSIONS -> {
                        navController.navigate(RemindoDestination.OnboardingPermissions.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    NativeAppEntryPolicy.Decision.HOME -> {
                        navController.navigate(RemindoDestination.Reminders.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }

            val accountLoadState: RemindoUiState<Unit> = when (val state = profileState.profile) {
                RemindoUiState.Loading -> RemindoUiState.Loading
                is RemindoUiState.Error -> RemindoUiState.Error(state.message)
                is RemindoUiState.Success -> RemindoUiState.Success(Unit)
            }
            when (val loadedProfile = profileState.profile) {
                // Never render the Create Account form while the saved profile is
                // still loading. Showing it during this brief window caused the
                // form to flash on every cold app launch for existing users.
                RemindoUiState.Loading -> OnboardingGateScreen(
                    accountLoadState = RemindoUiState.Loading,
                    permissionCheckAvailable = permissionHost != null,
                    onRetry = profileViewModel::loadProfile
                )
                is RemindoUiState.Error -> OnboardingGateScreen(
                    accountLoadState = accountLoadState,
                    permissionCheckAvailable = permissionHost != null,
                    onRetry = profileViewModel::loadProfile
                )
                is RemindoUiState.Success -> {
                    val profile = loadedProfile.data
                    if (profile == null || profile.city.isBlank()) {
                        AccountSetupScreen(
                            viewModel = profileViewModel,
                            isEditing = profile != null,
                            onBack = {},
                            onContinueWithGoogle = { beginGoogleSignIn(context, profileViewModel, sessionScope) },
                            onSaved = {
                                if (navController.currentDestination?.route != RemindoDestination.OnboardingPermissions.route) {
                                    navController.navigate(RemindoDestination.OnboardingPermissions.route) {
                                        popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                sessionScope.launch {
                                    try {
                                        appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                                    } catch (_: Exception) {
                                        NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
                                    }
                                }
                            },
                            showCancel = false
                        )
                    } else {
                        OnboardingGateScreen(
                            accountLoadState = accountLoadState,
                            permissionCheckAvailable = permissionHost != null,
                            onRetry = profileViewModel::loadProfile
                        )
                    }
                }
            }
        }

        composable(RemindoDestination.OnboardingAccountSetup.route) {
            val onboardingEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.OnboardingGate.route)
            }
            val profileViewModel: ProfileViewModel = viewModel(onboardingEntry, factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            val cityLocationHost = remember(context) { CityLocationPermissionHost.find(context) }
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onRequestCityLocation = cityLocationHost.asCityLocationRequest(),
                onBack = { navController.popBackStack() },
                onContinueWithGoogle = { beginGoogleSignIn(context, profileViewModel, sessionScope) },
                onSaved = {
                    Log.i("RemindoOnboarding", "ACCOUNT_ON_SAVED routeBefore=${navController.currentDestination?.route} previous=${navController.previousBackStackEntry?.destination?.route}")
                    OnboardingNavigationTrace.record("ACCOUNT onSaved route=${navController.currentDestination?.route}")
                    // Move to permissions synchronously as soon as the save event
                    // arrives. Weather synchronization is secondary work and must
                    // never delay or block the onboarding navigation transition.
                    if (navController.currentDestination?.route != RemindoDestination.OnboardingPermissions.route) {
                        navController.navigate(RemindoDestination.OnboardingPermissions.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    Log.i("RemindoOnboarding", "ACCOUNT_NAVIGATED routeAfter=${navController.currentDestination?.route} previous=${navController.previousBackStackEntry?.destination?.route}")
                    OnboardingNavigationTrace.record("ACCOUNT navigate requested; current=${navController.currentDestination?.route}")
                    sessionScope.launch {
                        try {
                            appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
                        }
                    }
                },
                showCancel = false
            )
        }

        composable(RemindoDestination.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            SettingsScreen(
                viewModel = profileViewModel,
                onOpenAccountSetup = { navController.navigate(RemindoDestination.AccountSetup.route) },
                onOpenPermissions = {
                    Log.i("RemindoSettingsNavigation", "OPEN_PERMISSIONS requested route=${RemindoDestination.SettingsPermissions.route}")
                    navController.navigate(RemindoDestination.SettingsPermissions.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPage = { page ->
                    val destination = when (page) {
                        "voice" -> RemindoDestination.SettingsVoice
                        "faq" -> RemindoDestination.SettingsFaq
                        else -> RemindoDestination.SettingsFeatureRequest
                    }
                    navController.navigate(destination.route)
                }
            )
        }

        // Settings pages use their real native screens, not migration placeholders.
        composable(RemindoDestination.SettingsVoice.route) {
            com.remindo.app.features.profile.presentation.MithiVoiceSettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(RemindoDestination.SettingsFaq.route) {
            FaqScreen()
        }

        composable(RemindoDestination.SettingsFeatureRequest.route) {
            FeatureRequestAndIssueScreen()
        }

        composable(RemindoDestination.SettingsPermissions.route) {
            Log.i("RemindoSettingsNavigation", "PERMISSIONS_SCREEN composed route=${navController.currentDestination?.route}")
            PermissionsScreen()
        }

        composable(RemindoDestination.AccountSetup.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            val cityLocationHost = remember(context) { CityLocationPermissionHost.find(context) }
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onRequestCityLocation = cityLocationHost.asCityLocationRequest(),
                onBack = { navController.popBackStack() },
                onContinueWithGoogle = { beginGoogleSignIn(context, profileViewModel, sessionScope) },
                onSaved = {
                    sessionScope.launch {
                        try {
                            appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
                        }
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RemindoDestination.OnboardingPermissions.route) {
            Log.i("RemindoOnboarding", "PERMISSIONS_COMPOSED previous=${navController.previousBackStackEntry?.destination?.route}")
            OnboardingNavigationTrace.record("PERMISSIONS screen composed")
            val permissionHost = remember(context) {
                NativeOnboardingPermissionHost.find(context)
            }
            if (permissionHost == null) {
                Text("Unable to access Android permission settings from this screen.")
            } else {
                val onboardingViewModel: OnboardingViewModel = viewModel()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Refresh only while the native host is resumed. This also detects
                // permission changes made in Android Settings when the user returns.
                LaunchedEffect(lifecycleOwner, onboardingViewModel, permissionHost) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        while (true) {
                            onboardingViewModel.updatePermissionStatus(
                                permissionHost.readPermissionStatus()
                            )
                            delay(1_200L)
                        }
                    }
                }

                LaunchedEffect(onboardingViewModel, permissionHost) {
                    onboardingViewModel.uiEvents.collect { event ->
                        when (event) {
                            is OnboardingFeatureEvent.PerformPermissionAction -> {
                                when (event.action) {
                                    OnboardingPermissionAction.RequestNotifications -> permissionHost.requestNotifications()
                                    OnboardingPermissionAction.RequestPhoneState -> permissionHost.requestPhoneState()\n                                    OnboardingPermissionAction.RequestMicrophone -> permissionHost.requestMicrophone()
                                    OnboardingPermissionAction.OpenExactAlarmSettings -> permissionHost.openExactAlarmSettings()
                                    OnboardingPermissionAction.OpenCallingAccountSettings -> permissionHost.openCallingAccountSettings()
                                    OnboardingPermissionAction.OpenOverlaySettings -> permissionHost.openOverlaySettings()
                                    OnboardingPermissionAction.OpenUsageAccessSettings -> permissionHost.openUsageAccessSettings()
                                    OnboardingPermissionAction.OpenAccessibilitySettings -> permissionHost.openAccessibilitySettings()
                                }
                            }
                        }
                    }
                }

                OnboardingPermissionsScreen(
                    viewModel = onboardingViewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = {
                        // Onboarding must always finish at the main Reminders page.
                        // Do not pop to an arbitrary previous entry: that can return
                        // the user to Home or another stale destination.
                        navController.navigate(RemindoDestination.Reminders.route) {
                            popUpTo(navController.graph.id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    showBack = false
                )
            }
        }
}
