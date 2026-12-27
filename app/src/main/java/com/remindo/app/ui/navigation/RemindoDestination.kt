package com.remindo.app.core.navigation

/** Single source of truth for the five Remindo dashboards and their subpages. */
sealed class RemindoDestination(
    val route: String,
    val title: String,
    val navigationLabel: String,
    val navigationMark: String
) {
    data object Home : RemindoDestination("home", "Remindo", "Reminder", "R")
    data object Reminders : RemindoDestination("reminders", "Reminder", "Reminder", "R")
    data object ReminderDetail : RemindoDestination("reminders/detail", "Reminder Details", "", "")
    data object ReminderEditor : RemindoDestination("reminders/editor", "Add Reminder", "", "")
    data object ReminderCalendar : RemindoDestination("reminders/calendar", "Remindo Calendar", "", "")
    data object ReminderEdit : RemindoDestination("reminders/edit", "Edit Reminder", "", "")

    data object Automation : RemindoDestination("automation", "Automation", "Automation", "A")
    data object AutomationEditor : RemindoDestination("automation/editor", "Automation Editor", "", "")
    data object Weather : RemindoDestination("weather", "Weather", "", "")
    data object WeatherAdd : RemindoDestination("automation/weather/add", "Add Weather Report", "", "")
    data object WeatherDetails : RemindoDestination("weather/details", "Weather Report Details", "", "")
    data object Tablets : RemindoDestination("tablets", "Tablets", "", "")
    data object TabletsAdd : RemindoDestination("automation/tablets/add", "Add Tablet Reminder", "", "")
    data object TabletsDetails : RemindoDestination("tablets/details", "Tablets Reminder Details", "", "")
    data object AutoReminder : RemindoDestination("auto-reminder", "Auto", "", "")
    data object AutoReminderAdd : RemindoDestination("automation/auto/add", "Add Auto Reminder", "", "")
    data object CreditCardReminders : RemindoDestination("automation/bills/credit-card", "Credit Card", "", "")
    data object BillReminders : RemindoDestination("automation/bills/bill", "Bill", "", "")
    data object BillReminderAdd : RemindoDestination("automation/bills/bill/add", "Add Bill Reminder", "", "")
    data object EmiReminders : RemindoDestination("automation/bills/emi", "EMI", "", "")
    data object EmiReminderAdd : RemindoDestination("automation/bills/emi/add", "Add EMI Reminder", "", "")
    data object Hydration : RemindoDestination("hydration", "Hydration", "", "")
    data object DigitalDetox : RemindoDestination("digital-detox", "Digital Detox", "", "")
    data object DigitalDetoxAppOpening : RemindoDestination("digital-detox/app-opening", "App Opening", "", "")
    data object DigitalDetoxDoomScrolling : RemindoDestination("digital-detox/doom-scrolling", "Doom Scrolling", "", "")
    data object DigitalDetoxAppUsage : RemindoDestination("digital-detox/app-usage", "App Usage", "", "")
    data object FamilyCare : RemindoDestination("family-care", "Family Care", "", "")
    data object HydrationAdd : RemindoDestination("automation/hydration/add", "Add Hydration Reminder", "", "")

    data object Todo : RemindoDestination("todo", "To-do List", "To-do", "T")
    data object TodoEditor : RemindoDestination("todo/editor", "Add Task", "", "")
    data object TodoCalendar : RemindoDestination("todo/calendar", "To-do Calendar", "", "")
    data object TodoTaskDetails : RemindoDestination("todo/details", "Task Details", "", "")
    data object TodoProgress : RemindoDestination("todo/progress", "Progress", "", "")

    data object Profile : RemindoDestination("settings", "Settings", "Settings", "S")
    data object AccountSetup : RemindoDestination("settings/account", "Create Account", "Account", "C")
    data object SettingsFaq : RemindoDestination("settings/faq", "FAQ", "", "")
    data object SettingsVoice : RemindoDestination("settings/voice", "Voice", "", "")
    data object SettingsFeatureRequest : RemindoDestination("settings/feature-request", "Feature Request and Issue", "", "")
    data object SettingsPermissions : RemindoDestination("settings/permissions", "Permissions", "", "")

    data object OnboardingGate : RemindoDestination("onboarding/gate", "Getting Started", "", "")
    data object OnboardingAccountSetup : RemindoDestination("onboarding/account", "Create Account", "", "")
    data object OnboardingPermissions : RemindoDestination("onboarding/permissions", "Permissions", "", "")

    companion object {
        val all: List<RemindoDestination>
            get() = listOf(
                Home, Reminders, ReminderDetail, ReminderEditor, ReminderCalendar, ReminderEdit,
                Automation, AutomationEditor, Weather, WeatherAdd, WeatherDetails, Tablets, TabletsAdd, TabletsDetails,
                AutoReminder, AutoReminderAdd, CreditCardReminders, BillReminders, BillReminderAdd, EmiReminders, EmiReminderAdd, Hydration, HydrationAdd, DigitalDetox, DigitalDetoxAppOpening, DigitalDetoxDoomScrolling, DigitalDetoxAppUsage, FamilyCare,
                Todo, TodoEditor, TodoCalendar, TodoTaskDetails, TodoProgress,
                Profile, AccountSetup, SettingsFaq, SettingsVoice,
                SettingsFeatureRequest, SettingsPermissions,
                OnboardingGate, OnboardingAccountSetup, OnboardingPermissions
            )

        fun fromRoute(route: String?): RemindoDestination? =
            all.firstOrNull { it.route == route }
    }
}
