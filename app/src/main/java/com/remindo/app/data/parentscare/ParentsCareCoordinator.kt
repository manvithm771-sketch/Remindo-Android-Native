package com.remindo.app.features.parentscare.data

import android.content.Context
import com.remindo.app.domain.parentscare.model.DeviceIdentity
import com.remindo.app.domain.parentscare.model.FamilyDeviceRole
import com.remindo.app.domain.parentscare.model.FamilyMember
import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer
import com.remindo.app.domain.parentscare.model.ReminderTransferStatus
import com.remindo.app.domain.parentscare.pairing.PairingManager
import com.remindo.app.domain.parentscare.pairing.PairingRequest
import com.remindo.app.domain.parentscare.receiver.IncomingReminderHandler
import com.remindo.app.domain.parentscare.receiver.IncomingReminderResult
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository
import com.remindo.app.domain.reminder.repository.ReminderRepository
import com.remindo.app.features.parentscare.data.communication.NearbyParentsCarePeer
import com.remindo.app.features.parentscare.data.communication.NearbyConnectionPrompt
import com.remindo.app.features.parentscare.data.communication.NearbyParentsCareTransport
import com.remindo.app.features.parentscare.data.receiver.ExistingReminderIntegration
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.json.JSONObject

data class PendingFamilyPairing(
    val endpointId: String,
    val request: PairingRequest
)

/**
 * Coordinates nearby discovery, explicit parent approval, durable family links,
 * and reminder delivery through Remindo's existing reminder repository.
 */
class ParentsCareCoordinator(
    context: Context,
    private val identity: DeviceIdentity,
    private val profileName: String,
    private val parentsRepository: ParentsCareRepository,
    reminderRepository: ReminderRepository,
    private val defaultLanguage: () -> String = { "en" }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val transport = NearbyParentsCareTransport(context, identity, profileName)
    private val pairingManager = PairingManager(parentsRepository)
    private val reminderHandler: IncomingReminderHandler = ExistingReminderIntegration(
        parentsCareRepository = parentsRepository,
        reminderRepository = reminderRepository,
        localDeviceId = { identity.deviceId },
        defaultLanguage = defaultLanguage
    )

    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(emptyList())
    val familyMembers = _familyMembers.asStateFlow()
    private val _pendingPairing = MutableStateFlow<PendingFamilyPairing?>(null)
    val pendingPairing = _pendingPairing.asStateFlow()
    private val _foundProfile = MutableStateFlow<NearbyParentsCarePeer?>(null)
    val foundProfile = _foundProfile.asStateFlow()
    private var requestedCode: String = ""
    private val _peers = transport.peers
    val peers = _peers
    private val _connectionPrompt = transport.connectionPrompt
    val connectionPrompt = _connectionPrompt
    private val _status = MutableStateFlow("Ready")
    val status = _status.asStateFlow()

    init {
        scope.launch { transport.status.collect { value -> _status.value = value } }
        scope.launch {
            _familyMembers.value = parentsRepository.getFamilyMembers()
        }
        scope.launch {
            transport.incomingMessages.collect { (endpointId, message) ->
                handleMessage(endpointId, message)
            }
        }
    }

    fun startNearby() = transport.start()

    fun stopNearby() = transport.stop()

    fun requestPairing(code: String) {
        requestedCode = code.trim().uppercase()
        _foundProfile.value = null
        transport.requestConnection(requestedCode)
    }

    /** Sends the pairing proposal only after the user confirms the securely returned profile name. */
    fun confirmPairing() {
        val peer = _foundProfile.value ?: return
        transport.sendMessage(
            peer.endpointId,
            JSONObject()
                .put("type", "PAIR_REQUEST")
                .put("requestId", UUID.randomUUID().toString())
                .put("requesterDeviceId", identity.deviceId)
                .put("requesterPairingCode", identity.pairingCode)
                .put("requesterDisplayName", profileName.trim().ifBlank { "Remindo user" })
                .put("requestedRole", "CHILD")
                .put("createdAtMillis", System.currentTimeMillis())
                .put("targetDeviceId", peer.deviceId)
        )
        _status.value = "Pairing request sent to ${peer.displayName}"
        _foundProfile.value = null
    }

    fun acceptConnection(endpointId: String) = transport.acceptConnection(endpointId)

    fun rejectConnection(endpointId: String) = transport.rejectConnection(endpointId)

    fun approvePairing() {
        val pending = _pendingPairing.value ?: return
        scope.launch {
            runCatching {
                pairingManager.approve(pending.request, FamilyDeviceRole.PARENT)
                transport.sendMessage(
                    pending.endpointId,
                    JSONObject()
                        .put("type", "PAIR_APPROVED")
                        .put("parentDeviceId", identity.deviceId)
                        .put("parentDisplayName", currentProfileName())
                        .put("approvedAtMillis", System.currentTimeMillis())
                )
                _familyMembers.value = parentsRepository.getFamilyMembers()
                _pendingPairing.value = null
            }.onFailure {
                _status.value = "Could not approve pairing: ${it.localizedMessage ?: "unknown error"}"
            }
        }
    }

    fun rejectPairing() {
        val pending = _pendingPairing.value ?: return
        transport.sendMessage(
            pending.endpointId,
            JSONObject().put("type", "PAIR_REJECTED")
        )
        _pendingPairing.value = null
    }

    fun sendReminder(recipientDeviceId: String, title: String, scheduledAtMillis: Long, description: String = "") {
        val member = _familyMembers.value.firstOrNull { it.deviceId == recipientDeviceId } ?: run {
            _status.value = "Choose an approved family device"
            return
        }
        val endpointId = transport.endpointIdForDevice(recipientDeviceId) ?: run {
            _status.value = "Reconnect to ${member.displayName} before sending a reminder"
            return
        }
        if (title.isBlank() || scheduledAtMillis <= System.currentTimeMillis()) {
            _status.value = "Enter a title and a future reminder time"
            return
        }
        val transfer = FamilyReminderTransfer(
            messageId = UUID.randomUUID().toString(),
            senderDeviceId = identity.deviceId,
            recipientDeviceId = recipientDeviceId,
            title = title.trim(),
            scheduledAtMillis = scheduledAtMillis,
            description = description.trim(),
            createdAtMillis = System.currentTimeMillis(),
            status = ReminderTransferStatus.SENT
        )
        scope.launch {
            parentsRepository.saveTransfer(transfer)
            transport.sendMessage(endpointId, transfer.toJson())
        }
    }

    fun close() {
        transport.stop()
        scope.cancel()
    }

    private suspend fun handleMessage(endpointId: String, message: JSONObject) {
        when (message.optString("type")) {
            "PROFILE_LOOKUP" -> {
                val requesterId = message.optString("requesterDeviceId")
                val targetCode = message.optString("targetCode")
                if (requesterId.isBlank() || transport.remoteDeviceId(endpointId) != requesterId ||
                    targetCode != identity.pairingCode) return
                transport.sendMessage(
                    endpointId,
                    JSONObject()
                        .put("type", "PROFILE_LOOKUP_RESULT")
                        .put("deviceId", identity.deviceId)
                        .put("pairingCode", identity.pairingCode)
                        .put("profileName", currentProfileName())
                )
            }
            "PROFILE_LOOKUP_RESULT" -> {
                val deviceId = message.optString("deviceId")
                val code = message.optString("pairingCode")
                val name = message.optString("profileName").trim()
                if (deviceId.isBlank() || name.isBlank() || code != requestedCode ||
                    transport.remoteDeviceId(endpointId) != deviceId) return
                _foundProfile.value = NearbyParentsCarePeer(
                    endpointId = endpointId,
                    deviceId = deviceId,
                    pairingCode = code,
                    displayName = name
                )
                _status.value = "Profile name verified over encrypted nearby connection"
            }
            "PAIR_REQUEST" -> {
                val request = PairingRequest(
                    requestId = message.optString("requestId"),
                    requesterDeviceId = message.optString("requesterDeviceId"),
                    requesterPairingCode = message.optString("requesterPairingCode"),
                    requesterDisplayName = message.optString("requesterDisplayName"),
                    requestedRole = message.optString("requestedRole", "CHILD"),
                    createdAtMillis = message.optLong("createdAtMillis")
                )
                if (message.optString("targetDeviceId") != identity.deviceId ||
                    transport.remoteDeviceId(endpointId) != request.requesterDeviceId ||
                    request.requesterDeviceId.isBlank() ||
                    request.requesterDeviceId == identity.deviceId ||
                    request.requesterPairingCode.length != 7 ||
                    request.requesterDisplayName.isBlank()
                ) return
                val alreadyApproved = parentsRepository.getFamilyMembers()
                    .any { it.deviceId == request.requesterDeviceId }
                if (alreadyApproved) {
                    transport.sendMessage(
                        endpointId,
                        JSONObject()
                            .put("type", "PAIR_APPROVED")
                            .put("parentDeviceId", identity.deviceId)
                            .put("parentDisplayName", currentProfileName())
                            .put("approvedAtMillis", System.currentTimeMillis())
                    )
                } else {
                    _pendingPairing.value = PendingFamilyPairing(endpointId, request)
                }
            }
            "PAIR_APPROVED" -> {
                val parentId = message.optString("parentDeviceId")
                val parentName = message.optString("parentDisplayName")
                if (parentId.isBlank() || parentName.isBlank() || parentId == identity.deviceId ||
                    transport.remoteDeviceId(endpointId) != parentId) return
                parentsRepository.saveFamilyMember(
                    FamilyMember(
                        deviceId = parentId,
                        displayName = parentName,
                        role = FamilyDeviceRole.PARENT,
                        pairedAtMillis = message.optLong("approvedAtMillis", System.currentTimeMillis())
                    )
                )
                _familyMembers.value = parentsRepository.getFamilyMembers()
            }
            "PAIR_REJECTED" -> {
                _status.value = "The other device declined the pairing request"
            }
            "REMINDER_TRANSFER" -> {
                val transfer = message.toTransfer() ?: return
                if (transport.remoteDeviceId(endpointId) != transfer.senderDeviceId) return
                when (val result = reminderHandler.handle(transfer)) {
                    IncomingReminderResult.Accepted -> transport.sendMessage(
                        endpointId,
                        JSONObject().put("type", "REMINDER_ACK").put("messageId", transfer.messageId).put("status", "ACCEPTED")
                    )
                    IncomingReminderResult.Duplicate -> transport.sendMessage(
                        endpointId,
                        JSONObject().put("type", "REMINDER_ACK").put("messageId", transfer.messageId).put("status", "DUPLICATE")
                    )
                    is IncomingReminderResult.Rejected -> transport.sendMessage(
                        endpointId,
                        JSONObject().put("type", "REMINDER_ACK").put("messageId", transfer.messageId).put("status", "REJECTED").put("reason", result.reason)
                    )
                }
            }
            "REMINDER_ACK" -> {
                val messageId = message.optString("messageId")
                val status = message.optString("status", "UNKNOWN")
                val previous = parentsRepository.getTransfers().firstOrNull { it.messageId == messageId }
                if (previous != null) {
                    val updatedStatus = when (status) {
                        "ACCEPTED" -> ReminderTransferStatus.DELIVERED
                        "DUPLICATE" -> ReminderTransferStatus.ACCEPTED
                        else -> ReminderTransferStatus.FAILED
                    }
                    parentsRepository.saveTransfer(previous.copy(status = updatedStatus))
                }
                _status.value = "Reminder delivery: $status"
            }
        }
    }

    private fun currentProfileName(): String = profileName.trim().ifBlank { "Remindo user" }

    private fun FamilyReminderTransfer.toJson() = JSONObject()
        .put("type", "REMINDER_TRANSFER")
        .put("messageId", messageId)
        .put("senderDeviceId", senderDeviceId)
        .put("recipientDeviceId", recipientDeviceId)
        .put("title", title)
        .put("scheduledAtMillis", scheduledAtMillis)
        .put("repeatRule", repeatRule)
        .put("description", description)
        .put("createdAtMillis", createdAtMillis)

    private fun JSONObject.toTransfer(): FamilyReminderTransfer? = runCatching {
        FamilyReminderTransfer(
            messageId = getString("messageId"),
            senderDeviceId = getString("senderDeviceId"),
            recipientDeviceId = getString("recipientDeviceId"),
            title = getString("title"),
            scheduledAtMillis = getLong("scheduledAtMillis"),
            repeatRule = optString("repeatRule", "NEVER"),
            description = optString("description"),
            createdAtMillis = getLong("createdAtMillis"),
            status = ReminderTransferStatus.SENT
        )
    }.getOrNull()
}
