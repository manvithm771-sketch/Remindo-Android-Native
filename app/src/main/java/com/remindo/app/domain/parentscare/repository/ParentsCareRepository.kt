package com.remindo.app.domain.parentscare.repository

import com.remindo.app.domain.parentscare.model.DeviceIdentity
import com.remindo.app.domain.parentscare.model.FamilyMember
import com.remindo.app.domain.parentscare.model.FamilyReminderTransfer

/** Domain-facing contract for Parents Care data stored on this device. */
interface ParentsCareRepository {
    suspend fun getDeviceIdentity(): DeviceIdentity?
    suspend fun saveDeviceIdentity(identity: DeviceIdentity)

    suspend fun getFamilyMembers(): List<FamilyMember>
    suspend fun saveFamilyMember(member: FamilyMember)
    suspend fun removeFamilyMember(deviceId: String)

    suspend fun getTransfers(): List<FamilyReminderTransfer>
    suspend fun saveTransfer(transfer: FamilyReminderTransfer)
}
