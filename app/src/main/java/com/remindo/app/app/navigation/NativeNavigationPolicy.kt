package com.remindo.app.app.navigation

import com.remindo.app.core.navigation.RemindoDestination

/** Resolves which dashboard owns the currently visible root destination. */
internal object NativeNavigationPolicy {
    fun rootSelection(route: String?): RemindoDestination? = when (route) {
        RemindoDestination.Home.route,
        RemindoDestination.Reminders.route -> RemindoDestination.Reminders
        RemindoDestination.Automation.route -> RemindoDestination.Automation
        RemindoDestination.Todo.route -> RemindoDestination.Todo
        RemindoDestination.Profile.route -> RemindoDestination.Profile
        else -> null
    }
}
