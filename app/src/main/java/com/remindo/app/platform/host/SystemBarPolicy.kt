package com.remindo.app.platform.host

import com.remindo.app.core.navigation.RemindoDestination

/**
 * Single route-to-status-bar policy for the native Compose host.
 *
 * Navigation-bar styling is Activity-owned and intentionally excluded here.
 */
internal object SystemBarPolicy {
    data class Style(
        val color: Int,
        val useDarkIcons: Boolean
    )

    private const val TAN = 0xFFFADFB6.toInt()
    private const val ACCOUNT_NAVY = 0xFF171D69.toInt()
    private const val BLACK = 0xFF080809.toInt()
    private const val AUTOMATION_MINT = 0xFFCFF1D8.toInt()
    private const val WEATHER_MINT = 0xFFCFF1D8.toInt()

    fun forDestination(route: String?): Style = when (route) {
        RemindoDestination.ReminderCalendar.route,
        RemindoDestination.TodoCalendar.route,
        RemindoDestination.Profile.route -> Style(0x00000000, useDarkIcons = false)

        // The three dashboard pages use one uninterrupted tan surface, including the status-bar area.
        RemindoDestination.Home.route,
        RemindoDestination.Reminders.route,
        RemindoDestination.ReminderEditor.route,
        RemindoDestination.Automation.route,
        RemindoDestination.Todo.route -> Style(TAN, useDarkIcons = true)

        RemindoDestination.OnboardingAccountSetup.route -> Style(ACCOUNT_NAVY, useDarkIcons = false)
        RemindoDestination.SettingsPermissions.route -> Style(0x00000000, useDarkIcons = false)
        RemindoDestination.OnboardingPermissions.route -> Style(TAN, useDarkIcons = false)
        RemindoDestination.AutomationEditor.route -> Style(TAN, useDarkIcons = true)
        RemindoDestination.Weather.route,
        RemindoDestination.Tablets.route,
        RemindoDestination.AutoReminder.route,
        RemindoDestination.Hydration.route -> Style(WEATHER_MINT, useDarkIcons = true)
        else -> Style(TAN, useDarkIcons = true)
    }
}
