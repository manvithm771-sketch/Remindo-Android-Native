package com.remindo.app.features.automation.domain.scheduling

import com.remindo.app.features.automation.domain.model.AutomationItem

/** Feature-facing contract for scheduling a daily automation with the host platform. */
interface AutomationAlarmController {
    fun schedule(item: AutomationItem)
    fun cancel(id: String)
}
