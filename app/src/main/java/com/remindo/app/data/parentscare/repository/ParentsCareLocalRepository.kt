package com.remindo.app.features.parentscare.data.repository

import android.content.Context
import com.remindo.app.core.data.local.DurableJsonStore
import com.remindo.app.domain.parentscare.model.DeviceIdentity
import com.remindo.app.domain.parentscare.model.FamilyDeviceRole
import com.remindo.app.domain.parentscare.model.FamilyMember
import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer
import com.remindo.app.domain.parentscare.model.ReminderTransferStatus
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

/**
 * Crash-safe, on-device Parents Care storage.
 *
 * This stores identity, approved relationships and transfer records only. It does not
 * create or schedule a Remindo reminder; the receiver integration will do that later
 * through the existing ReminderRepository.
 */
class ParentsCareLocalRepository(
    context: Context
) : ParentsCareRepository {
    private val appContext = context.applicationContext
    private val mutex = Mutex()

    override suspend fun getDeviceIdentity(): DeviceIdentity? = mutex.withLock {
        readState().optJSONObject(KEY_IDENTITY)?.toDeviceIdentity()
    }

    override suspend fun saveDeviceIdentity(identity: DeviceIdentity) = mutex.withLock {
        val state = readState()
        state.put(KEY_IDENTITY, identity.toJson())
        writeState(state)
    }

    override suspend fun getFamilyMembers(): List<FamilyMember> = mutex.withLock {
        val array = readState().optJSONArray(KEY_MEMBERS) ?: JSONArray()
        buildList {
            for (index in 0 until array.length()) {
                array.optJSONObject(index)?.let { add(it.toFamilyMember()) }
            }
        }
    }

    override suspend fun saveFamilyMember(member: FamilyMember) = mutex.withLock {
        val state = readState()
        val existing = state.optJSONArray(KEY_MEMBERS) ?: JSONArray()
        val updated = JSONArray()
        for (index in 0 until existing.length()) {
            val item = existing.optJSONObject(index) ?: continue
            if (item.optString("deviceId") != member.deviceId) updated.put(item)
        }
        updated.put(member.toJson())
        state.put(KEY_MEMBERS, updated)
        writeState(state)
    }

    override suspend fun removeFamilyMember(deviceId: String) = mutex.withLock {
        val state = readState()
        val existing = state.optJSONArray(KEY_MEMBERS) ?: JSONArray()
        val updated = JSONArray()
        for (index in 0 until existing.length()) {
            val item = existing.optJSONObject(index) ?: continue
            if (item.optString("deviceId") != deviceId) updated.put(item)
        }
        state.put(KEY_MEMBERS, updated)
        writeState(state)
    }

    override suspend fun getTransfers(): List<FamilyReminderTransfer> = mutex.withLock {
        val array = readState().optJSONArray(KEY_TRANSFERS) ?: JSONArray()
        buildList {
            for (index in 0 until array.length()) {
                array.optJSONObject(index)?.let { add(it.toTransfer()) }
            }
        }
    }

    override suspend fun saveTransfer(transfer: FamilyReminderTransfer) = mutex.withLock {
        val state = readState()
        val existing = state.optJSONArray(KEY_TRANSFERS) ?: JSONArray()
        val updated = JSONArray()
        for (index in 0 until existing.length()) {
            val item = existing.optJSONObject(index) ?: continue
            if (item.optString("messageId") != transfer.messageId) updated.put(item)
        }
        updated.put(transfer.toJson())
        state.put(KEY_TRANSFERS, updated)
        writeState(state)
    }

    private fun readState(): JSONObject {
        val raw = DurableJsonStore.read(appContext, STORE_NAME, "{}")
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun writeState(state: JSONObject) {
        DurableJsonStore.write(appContext, STORE_NAME, state.toString())
    }

    private fun DeviceIdentity.toJson() = JSONObject()
        .put("deviceId", deviceId)
        .put("pairingCode", pairingCode)
        .put("createdAtMillis", createdAtMillis)

    private fun JSONObject.toDeviceIdentity() = DeviceIdentity(
        deviceId = getString("deviceId"),
        pairingCode = getString("pairingCode"),
        createdAtMillis = getLong("createdAtMillis")
    )

    private fun FamilyMember.toJson() = JSONObject()
        .put("deviceId", deviceId)
        .put("displayName", displayName)
        .put("role", role.name)
        .put("pairedAtMillis", pairedAtMillis)

    private fun JSONObject.toFamilyMember() = FamilyMember(
        deviceId = getString("deviceId"),
        displayName = optString("displayName"),
        role = runCatching { FamilyDeviceRole.valueOf(getString("role")) }
            .getOrDefault(FamilyDeviceRole.CHILD),
        pairedAtMillis = optLong("pairedAtMillis")
    )

    private fun FamilyReminderTransfer.toJson() = JSONObject()
        .put("messageId", messageId)
        .put("senderDeviceId", senderDeviceId)
        .put("recipientDeviceId", recipientDeviceId)
        .put("title", title)
        .put("scheduledAtMillis", scheduledAtMillis)
        .put("repeatRule", repeatRule)
        .put("description", description)
        .put("createdAtMillis", createdAtMillis)
        .put("status", status.name)

    private fun JSONObject.toTransfer() = FamilyReminderTransfer(
        messageId = getString("messageId"),
        senderDeviceId = getString("senderDeviceId"),
        recipientDeviceId = getString("recipientDeviceId"),
        title = getString("title"),
        scheduledAtMillis = getLong("scheduledAtMillis"),
        repeatRule = optString("repeatRule", "NEVER"),
        description = optString("description"),
        createdAtMillis = getLong("createdAtMillis"),
        status = runCatching { ReminderTransferStatus.valueOf(getString("status")) }
            .getOrDefault(ReminderTransferStatus.FAILED)
    )

    private companion object {
        const val STORE_NAME = "parents-care"
        const val KEY_IDENTITY = "identity"
        const val KEY_MEMBERS = "familyMembers"
        const val KEY_TRANSFERS = "transfers"
    }
}
