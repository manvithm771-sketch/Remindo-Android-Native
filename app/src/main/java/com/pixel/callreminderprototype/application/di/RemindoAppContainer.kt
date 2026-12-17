package com.pixel.callreminderprototype.application.di

import android.content.Context
import com.pixel.callreminderprototype.application.session.AppSessionCoordinator
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import com.pixel.callreminderprototype.features.automation.data.repository.AutomationRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidAutomationAlarmController
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModelFactory
import com.pixel.callreminderprototype.features.profile.data.repository.ProfileRepositoryImpl
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModelFactory
import com.pixel.callreminderprototype.features.reminders.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidReminderAlarmController
import com.pixel.callreminderprototype.platform.alarm.AndroidWeatherAlarmController
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModelFactory
import com.pixel.callreminderprototype.features.todo.data.repository.TodoRepositoryImpl
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModelFactory
import com.pixel.callreminderprototype.features.weather.data.repository.WeatherRepositoryImpl
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModelFactory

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

    val reminderViewModelFactory = ReminderViewModelFactory(reminderRepository)
    val todoViewModelFactory = TodoViewModelFactory(todoRepository)
    val automationViewModelFactory = AutomationViewModelFactory(automationRepository)
    val weatherViewModelFactory = WeatherViewModelFactory(weatherRepository)
    val profileViewModelFactory = ProfileViewModelFactory(profileRepository)

    val appSessionCoordinator = AppSessionCoordinator(
        profileRepository = profileRepository,
        weatherRepository = weatherRepository
    )
}
