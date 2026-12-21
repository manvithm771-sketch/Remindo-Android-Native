package com.remindo.app.features.parentscare.data.communication

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.remindo.app.domain.parentscare.model.DeviceIdentity
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/** A nearby Remindo installation currently advertising its profile and pairing code. */
data class NearbyParentsCarePeer(
    val endpointId: String,
    val deviceId: String,
    val pairingCode: String,
    val displayName: String
)

/** The short authentication token must be compared on both phones before accepting. */
data class NearbyConnectionPrompt(
    val endpointId: String,
    val remoteName: String,
    val authenticationDigits: String
)

/**
 * Offline peer transport built on Google Nearby Connections.
 *
 * Nearby Connections provides an encrypted peer-to-peer channel without requiring
 * a Remindo server. It is proximity-based: it does not route messages between
 * arbitrary devices over the public internet.
 */
class NearbyParentsCareTransport(
    context: Context,
    private val identity: DeviceIdentity,
    profileName: String
) {
    private val appContext = context.applicationContext
    private val client: ConnectionsClient = Nearby.getConnectionsClient(appContext)
    private val serviceId = "${appContext.packageName}.parentscare"
    private val localDisplayName = profileName.trim().ifBlank { "Remindo user" }.take(28)
    private val localEndpointName = encodeEndpointName(identity, localDisplayName)
    private val endpointDeviceIds = ConcurrentHashMap<String, String>()
    private val outgoingEndpoints = ConcurrentHashMap.newKeySet<String>()
    private val connectedEndpoints = ConcurrentHashMap.newKeySet<String>()

    private val _peers = MutableStateFlow<List<NearbyParentsCarePeer>>(emptyList())
    val peers = _peers.asStateFlow()

    private val _connectionPrompt = MutableStateFlow<NearbyConnectionPrompt?>(null)
    val connectionPrompt = _connectionPrompt.asStateFlow()

    private val _connectedEndpointIds = MutableStateFlow<Set<String>>(emptySet())
    val connectedEndpointIds = _connectedEndpointIds.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<Pair<String, JSONObject>>(
        extraBufferCapacity = 32
    )
    val incomingMessages = _incomingMessages.asSharedFlow()

    private val _status = MutableStateFlow("Not connected")
    val status = _status.asStateFlow()

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            val message = runCatching {
                JSONObject(String(bytes, StandardCharsets.UTF_8))
            }.getOrNull() ?: return
            _incomingMessages.tryEmit(endpointId to message)
        }

        override fun onPayloadTransferUpdate(
            endpointId: String,
            update: PayloadTransferUpdate
        ) = Unit
    }

    private val lifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            decodeEndpointName(endpointId, info.endpointName)?.let { endpointDeviceIds[endpointId] = it.deviceId }
            _connectionPrompt.value = NearbyConnectionPrompt(
                endpointId = endpointId,
                remoteName = decodeEndpointName(endpointId, info.endpointName)?.displayName ?: info.endpointName,
                authenticationDigits = info.authenticationDigits
            )
        }

        override fun onConnectionResult(endpointId: String, resolution: ConnectionResolution) {
            if (resolution.status.statusCode == com.google.android.gms.nearby.connection.ConnectionsStatusCodes.STATUS_OK) {
                connectedEndpoints += endpointId
                _connectedEndpointIds.value = connectedEndpoints.toSet()
                _status.value = "Nearby device connected"
                if (outgoingEndpoints.contains(endpointId)) {
                    val remoteDeviceId = endpointDeviceIds[endpointId].orEmpty()
                    sendMessage(endpointId, JSONObject()
                        .put("type", "PAIR_REQUEST")
                        .put("requestId", java.util.UUID.randomUUID().toString())
                        .put("requesterDeviceId", identity.deviceId)
                        .put("requesterPairingCode", identity.pairingCode)
                        .put("requesterDisplayName", localDisplayName)
                        .put("requestedRole", "CHILD")
                        .put("createdAtMillis", System.currentTimeMillis())
                        .put("targetDeviceId", remoteDeviceId))
                }
            } else {
                outgoingEndpoints.remove(endpointId)
                _status.value = "Connection was not established"
            }
            if (_connectionPrompt.value?.endpointId == endpointId) {
                _connectionPrompt.value = null
            }
        }

        override fun onDisconnected(endpointId: String) {
            connectedEndpoints -= endpointId
            outgoingEndpoints -= endpointId
            _connectedEndpointIds.value = connectedEndpoints.toSet()
            _status.value = "Nearby device disconnected"
        }
    }

    private val discoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val peer = decodeEndpointName(endpointId, info.endpointName) ?: return
            endpointDeviceIds[endpointId] = peer.deviceId
            _peers.value = (_peers.value.filterNot { it.endpointId == endpointId } + peer)
        }

        override fun onEndpointLost(endpointId: String) {
            _peers.value = _peers.value.filterNot { it.endpointId == endpointId }
        }
    }

    /** Advertise this profile and discover other Remindo devices while the screen is open. */
    fun start() {
        val advertising = AdvertisingOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()
        val discovery = DiscoveryOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        client.startAdvertising(
            localEndpointName,
            serviceId,
            lifecycleCallback,
            advertising
        ).addOnSuccessListener {
            _status.value = "Visible to nearby Remindo devices"
        }.addOnFailureListener {
            _status.value = "Could not make this device discoverable: ${it.localizedMessage ?: "check permissions and radios"}"
        }

        client.startDiscovery(serviceId, discoveryCallback, discovery)
            .addOnFailureListener {
                _status.value = "Nearby discovery failed: ${it.localizedMessage ?: "check permissions and radios"}"
            }
    }

    /** Connect to the nearby device whose currently advertised code matches the entry. */
    fun requestConnection(pairingCode: String) {
        val peer = _peers.value.firstOrNull {
            it.pairingCode.equals(pairingCode.trim(), ignoreCase = true)
        }
        if (peer == null) {
            _status.value = "No nearby Remindo device is advertising that code"
            return
        }
        outgoingEndpoints += peer.endpointId
        client.requestConnection(localEndpointName, peer.endpointId, lifecycleCallback)
            .addOnFailureListener {
                outgoingEndpoints.remove(peer.endpointId)
                _status.value = "Connection request failed: ${it.localizedMessage ?: "unknown error"}"
            }
    }

    /** Call only after the users compare the same authentication digits on both phones. */
    fun acceptConnection(endpointId: String) {
        client.acceptConnection(endpointId, payloadCallback)
            .addOnFailureListener {
                _status.value = "Could not accept nearby connection"
            }
        if (_connectionPrompt.value?.endpointId == endpointId) {
            _connectionPrompt.value = null
        }
    }

    fun rejectConnection(endpointId: String) {
        client.rejectConnection(endpointId)
        if (_connectionPrompt.value?.endpointId == endpointId) {
            _connectionPrompt.value = null
        }
    }

    fun remoteDeviceId(endpointId: String): String? = endpointDeviceIds[endpointId]

    fun endpointIdForDevice(deviceId: String): String? = endpointDeviceIds.entries
        .firstOrNull { it.value == deviceId && it.key in connectedEndpoints }?.key

    fun sendMessage(endpointId: String, message: JSONObject) {
        if (endpointId !in connectedEndpoints) {
            _status.value = "That family device is not currently connected"
            return
        }
        client.sendPayload(
            endpointId,
            Payload.fromBytes(message.toString().toByteArray(StandardCharsets.UTF_8))
        ).addOnFailureListener {
            _status.value = "Message could not be sent: ${it.localizedMessage ?: "unknown error"}"
        }
    }

    fun stop() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        connectedEndpoints.clear()
        outgoingEndpoints.clear()
        endpointDeviceIds.clear()
        _connectedEndpointIds.value = emptySet()
        _connectionPrompt.value = null
        _peers.value = emptyList()
        _status.value = "Not connected"
    }

    private fun encodeEndpointName(identity: DeviceIdentity, name: String): String {
        val safeName = name.trim().replace("|", " ").take(28).ifBlank { "Remindo user" }
        return "RMD|${identity.pairingCode}|${identity.deviceId}|$safeName"
    }

    private fun decodeEndpointName(endpointId: String, value: String): NearbyParentsCarePeer? {
        val parts = value.split("|", limit = 4)
        if (parts.size != 4 || parts[0] != "RMD") return null
        val code = parts[1]
        val deviceId = parts[2]
        val name = parts[3]
        if (code.length != 7 || deviceId.isBlank() || name.isBlank()) return null
        if (!code.all { it in "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789" }) return null
        return NearbyParentsCarePeer(endpointId, deviceId, code, name)
    }
}
