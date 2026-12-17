package com.remindo.app.platform.alarm.automation

import android.content.Context
import com.remindo.app.domain.weather.scheduling.WeatherAlarmController

/** Android adapter for the weather feature's daily alarm contract. */
class AndroidWeatherAlarmController(context: Context) : WeatherAlarmController {
    private val appContext = context.applicationContext
    override fun scheduleNext(enabled: Boolean, city: String) {
        WeatherAlarmScheduler.scheduleNext(appContext, enabled, city)
    }
    override fun cancelScheduled() {
        WeatherAlarmScheduler.cancelScheduled(appContext)
    }
}
