package com.remindo.app.features.parentscare.data.receiver

import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer
import com.remindo.app.domain.parentscare.model.ReminderTransferStatus
import com.remindo.app.domain.parentscare.receiver.IncomingReminderHandler
import com.remindo.app.domain.parentscare.receiver.IncomingReminderResult
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository
import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository

/**
 * Converts a validated family transfer into a normal Remindo reminder.
 * The transfer message ID is reused as the reminder ID to make retries idempotent.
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
        val existingTransfers = parentsCareRepository.getTransfers()
        if (existingTransfers.any { it.messageId == transfer.messageId }) {
            return IncomingReminderResult.Duplicate
        }

        // Recover safely if the reminder save succeeded but recording the transfer did not.
        val existingReminder = reminderRepository.getAll()
            .any { it.id == transfer.messageId }
        if (!existingReminder) {
            reminderRepository.save(
                ReminderItem(
                    id = transfer.messageId,
                    title = transfer.title.trim(),
                    timeMillis = transfer.scheduledAtMillis,
                    language = defaultLanguage(),
                    repeat = transfer.repeatRule,
                    enabled = true,
                    description = transfer.description
                )
            )
        }
        parentsCareRepository.saveTransfer(transfer.copy(status = ReminderTransferStatus.ACCEPTED))
        return if (existingReminder) IncomingReminderResult.Duplicate
        else IncomingReminderResult.Accepted
    }
}
