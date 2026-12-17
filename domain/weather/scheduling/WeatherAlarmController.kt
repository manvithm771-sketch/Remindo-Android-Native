package com.remindo.app.domain.weather.scheduling

/** Feature-facing contract for the platform's daily weather alarm. */
interface WeatherAlarmController {
    fun scheduleNext(enabled: Boolean, city: String)
    fun cancelScheduled()
}
