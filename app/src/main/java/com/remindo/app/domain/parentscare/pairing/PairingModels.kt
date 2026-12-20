package com.remindo.app.domain.parentscare.pairing

/** A request is only a proposal; it does not establish a family relationship. */
data class PairingRequest(
    val requestId: String,
    val requesterDeviceId: String,
    val requesterPairingCode: String,
    val requesterDisplayName: String,
    val requestedRole: String,
    val createdAtMillis: Long
)

data class FamilyRelationship(
    val parentDeviceId: String,
    val childDeviceId: String,
    val approvedAtMillis: Long
)

enum class PairingDecision { APPROVED, REJECTED }
