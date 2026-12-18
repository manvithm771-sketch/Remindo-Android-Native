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

    fun forDestination(route: String?): Style = when (route) {
        RemindoDestination.OnboardingAccountSetup.route,
        RemindoDestination.ReminderCalendar.route,
        RemindoDestination.TodoCalendar.route,
        RemindoDestination.Profile.route -> Style(BLACK, useDarkIcons = false)
        RemindoDestination.OnboardingAccountSetup.route -> Style(ACCOUNT_NAVY, useDarkIcons = false)
        else -> Style(TAN, useDarkIcons = true)
    }
}
