package com.remindo.app.domain.parentscare.model

/** Stable identity for one Remindo installation. */
data class DeviceIdentity(
    val deviceId: String,
    val pairingCode: String,
    val createdAtMillis: Long
)

enum class FamilyDeviceRole {
    PARENT,
    CHILD
}

/** A relationship that has been explicitly approved on the receiving device. */
data class FamilyMember(
    val deviceId: String,
    val displayName: String,
    val role: FamilyDeviceRole,
    val pairedAtMillis: Long
)

enum class ReminderTransferStatus {
    QUEUED,
    SENT,
    DELIVERED,
    ACCEPTED,
    REJECTED,
    FAILED
}

/**
 * A transfer envelope, not the active Remindo reminder itself.
 * The receiving device must validate it and save it through its own reminder repository.
 */
data class FamilyReminderTransfer(
    val messageId: String,
    val senderDeviceId: String,
    val recipientDeviceId: String,
    val title: String,
    val scheduledAtMillis: Long,
    val repeatRule: String = "NEVER",
    val description: String = "",
    val createdAtMillis: Long,
    val status: ReminderTransferStatus = ReminderTransferStatus.QUEUED
)
