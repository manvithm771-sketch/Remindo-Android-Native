package com.remindo.app.platform.host

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.remindo.app.core.navigation.RemindoDestination

/**
 * Applies route-specific system-bar styling on the native Compose host.
 * Settings, FAQ and Permissions draw their page background behind both Android system bars.
 */
@Composable
internal fun ApplySystemBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = SystemBarPolicy.forDestination(route)
    val drawsBehindSystemBars = route == RemindoDestination.Profile.route ||
        route == RemindoDestination.SettingsFaq.route ||
        route == RemindoDestination.SettingsPermissions.route ||
        route == RemindoDestination.SettingsFeatureRequest.route ||
        route == RemindoDestination.TodoProgress.route ||
        route == RemindoDestination.ReminderCalendar.route ||
        route == RemindoDestination.TodoCalendar.route

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, !drawsBehindSystemBars)
        window.statusBarColor =
            if (drawsBehindSystemBars) android.graphics.Color.TRANSPARENT else style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            style.useDarkIcons

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            (drawsBehindSystemBars ||
                route == RemindoDestination.OnboardingGate.route ||
                route == RemindoDestination.OnboardingAccountSetup.route ||
                route == RemindoDestination.AccountSetup.route)
        ) {
            // Keep the onboarding blue system-bar surfaces exact, without Android contrast scrims.
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }
}

@Composable
internal fun ApplyNavigationBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = NavigationBarPolicy.forDestination(route)
    val drawsBehindSystemBars = route == RemindoDestination.Profile.route ||
        route == RemindoDestination.SettingsFaq.route ||
        route == RemindoDestination.SettingsPermissions.route ||
        route == RemindoDestination.TodoProgress.route ||
        route == RemindoDestination.ReminderCalendar.route ||
        route == RemindoDestination.TodoCalendar.route
    val drawsBehindDashboardNavigationBar =
        route == RemindoDestination.Reminders.route ||
            route == RemindoDestination.Todo.route

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        if (drawsBehindDashboardNavigationBar) {
            // Let the Reminder page paper continue beneath the Android navigation area.
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
        window.navigationBarColor =
            if (drawsBehindSystemBars || drawsBehindDashboardNavigationBar) {
                android.graphics.Color.TRANSPARENT
            } else style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars =
            if (drawsBehindSystemBars) false else style.useDarkIcons
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            (drawsBehindSystemBars || drawsBehindDashboardNavigationBar)
        ) {
            window.isNavigationBarContrastEnforced = false
        }
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
