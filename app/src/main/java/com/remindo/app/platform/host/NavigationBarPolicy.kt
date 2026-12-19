package com.remindo.app.platform.host

import com.remindo.app.core.navigation.RemindoDestination

/** Route-specific navigation-bar appearance; calendar surfaces use a black system bar. */
internal object NavigationBarPolicy {
    data class Style(
        val color: Int,
        val useDarkIcons: Boolean
    )

    private const val TAN = 0xFFFADFB6.toInt()
    private const val ACCOUNT_NAVY = 0xFF171D69.toInt()
    private const val BLACK = 0xFF050506.toInt()
    private const val WEATHER_MINT = 0xFFCFF1D8.toInt()

    fun forDestination(route: String?): Style = when (route) {
        RemindoDestination.SettingsFaq.route,
        RemindoDestination.SettingsPermissions.route -> Style(0x00000000, useDarkIcons = false)
        RemindoDestination.ReminderCalendar.route,
        RemindoDestination.TodoCalendar.route,
        RemindoDestination.Profile.route -> Style(BLACK, useDarkIcons = false)
        RemindoDestination.OnboardingAccountSetup.route -> Style(ACCOUNT_NAVY, useDarkIcons = false)
        RemindoDestination.Weather.route,
        RemindoDestination.Tablets.route,
        RemindoDestination.AutoReminder.route,
        RemindoDestination.Hydration.route -> Style(WEATHER_MINT, useDarkIcons = true)
        else -> Style(TAN, useDarkIcons = true)
    }
}
