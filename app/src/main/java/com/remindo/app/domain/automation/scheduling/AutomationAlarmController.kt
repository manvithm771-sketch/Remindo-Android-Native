package com.remindo.app.domain.automation.scheduling

import com.remindo.app.domain.automation.model.AutomationItem

/** Feature-facing contract for scheduling a daily automation with the host platform. */
interface AutomationAlarmController {
    fun schedule(item: AutomationItem)
    fun cancel(id: String)
}
