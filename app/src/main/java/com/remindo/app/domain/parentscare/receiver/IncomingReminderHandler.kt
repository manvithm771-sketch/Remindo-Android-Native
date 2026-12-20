package com.remindo.app.domain.parentscare.receiver

import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer

/** Validates and accepts an incoming transfer on the receiving installation. */
interface IncomingReminderHandler {
    suspend fun handle(transfer: FamilyReminderTransfer): IncomingReminderResult
}

sealed interface IncomingReminderResult {
    data object Accepted : IncomingReminderResult
    data object Duplicate : IncomingReminderResult
    data class Rejected(val reason: String) : IncomingReminderResult
}
