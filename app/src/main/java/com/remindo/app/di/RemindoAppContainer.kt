package com.remindo.app.di

import android.content.Context
import com.remindo.app.app.session.AppSessionCoordinator
import com.remindo.app.core.data.local.room.RemindoDatabaseProvider
import com.remindo.app.features.automation.data.repository.AutomationRepositoryImpl
import com.remindo.app.platform.alarm.automation.AndroidAutomationAlarmController
import com.remindo.app.features.automation.presentation.AutomationViewModelFactory
import com.remindo.app.features.profile.data.repository.ProfileRepositoryImpl
import com.remindo.app.features.profile.presentation.ProfileViewModelFactory
import com.remindo.app.features.reminders.data.repository.ReminderRepositoryImpl
import com.remindo.app.platform.alarm.reminder.AndroidReminderAlarmController
import com.remindo.app.platform.alarm.automation.AndroidWeatherAlarmController
import com.remindo.app.features.reminders.presentation.ReminderViewModelFactory
import com.remindo.app.features.todo.data.repository.TodoRepositoryImpl
import com.remindo.app.features.todo.presentation.TodoViewModelFactory
import com.remindo.app.features.weather.data.repository.WeatherRepositoryImpl
import com.remindo.app.features.parentscare.data.repository.ParentsCareLocalRepository
import com.remindo.app.features.parentscare.data.identity.SecurePairingCodeGenerator
import com.remindo.app.domain.parentscare.usecase.GetOrCreateDeviceIdentity
import com.remindo.app.domain.parentscare.usecase.RefreshPairingCode

/** Single application composition root for the Room-backed native app. */
class RemindoAppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database = RemindoDatabaseProvider.get(appContext)

    val reminderAlarmController = AndroidReminderAlarmController(appContext)
    val automationAlarmController = AndroidAutomationAlarmController(appContext)
    val weatherAlarmController = AndroidWeatherAlarmController(appContext)

    val reminderRepository = ReminderRepositoryImpl(database, reminderAlarmController)
    val todoRepository = TodoRepositoryImpl(database)
    val automationRepository = AutomationRepositoryImpl(database, automationAlarmController)
    val weatherRepository = WeatherRepositoryImpl(database, weatherAlarmController)
    val profileRepository = ProfileRepositoryImpl(database)
    val parentsCareRepository = ParentsCareLocalRepository(appContext)
    private val pairingCodeGenerator = SecurePairingCodeGenerator()
    val getOrCreateDeviceIdentity = GetOrCreateDeviceIdentity(
        repository = parentsCareRepository,
        pairingCodeGenerator = pairingCodeGenerator
    )
    val refreshPairingCode = RefreshPairingCode(
        repository = parentsCareRepository,
        pairingCodeGenerator = pairingCodeGenerator
    )

    val reminderViewModelFactory = ReminderViewModelFactory(reminderRepository)
    val todoViewModelFactory = TodoViewModelFactory(todoRepository)
    val automationViewModelFactory = AutomationViewModelFactory(automationRepository, weatherRepository)
    val profileViewModelFactory = ProfileViewModelFactory(profileRepository)

    val appSessionCoordinator = AppSessionCoordinator(
        profileRepository = profileRepository,
        weatherRepository = weatherRepository
    )
}
