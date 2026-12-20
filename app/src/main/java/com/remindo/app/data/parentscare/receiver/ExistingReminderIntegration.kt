package com.remindo.app.features.parentscare.data.receiver

import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer
import com.remindo.app.domain.parentscare.model.ReminderTransferStatus
import com.remindo.app.domain.parentscare.receiver.IncomingReminderHandler
import com.remindo.app.domain.parentscare.receiver.IncomingReminderResult
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository
import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository
import java.util.UUID

/**
 * Converts an accepted family transfer into a normal Remindo reminder.
 * ReminderRepository remains the single persistence/alarm scheduling path.
 */
class ExistingReminderIntegration(
    private val parentsCareRepository: ParentsCareRepository,
    private val reminderRepository: ReminderRepository,
    private val localDeviceId: suspend () -> String,
    private val defaultLanguage: () -> String = { "en" },
    private val clock: () -> Long = System::currentTimeMillis
) : IncomingReminderHandler {

    override suspend fun handle(transfer: FamilyReminderTransfer): IncomingReminderResult {
        if (transfer.messageId.isBlank() || transfer.title.isBlank()) {
            return IncomingReminderResult.Rejected("Reminder message is incomplete.")
        }
        if (transfer.scheduledAtMillis <= clock()) {
            return IncomingReminderResult.Rejected("Reminder time must be in the future.")
        }
        if (transfer.recipientDeviceId != localDeviceId()) {
            return IncomingReminderResult.Rejected("Reminder is addressed to another device.")
        }
        val approvedSender = parentsCareRepository.getFamilyMembers()
            .any { it.deviceId == transfer.senderDeviceId }
        if (!approvedSender) {
            return IncomingReminderResult.Rejected("Sender is not an approved family device.")
        }
        if (parentsCareRepository.getTransfers().any { it.messageId == transfer.messageId }) {
            return IncomingReminderResult.Duplicate
        }

        val accepted = transfer.copy(status = ReminderTransferStatus.ACCEPTED)
        parentsCareRepository.saveTransfer(accepted)
        reminderRepository.save(
            ReminderItem(
                id = UUID.randomUUID().toString(),
                title = transfer.title.trim(),
                timeMillis = transfer.scheduledAtMillis,
                language = defaultLanguage(),
                repeat = transfer.repeatRule,
                enabled = true,
                description = transfer.description
            )
        )
        return IncomingReminderResult.Accepted
    }
}
