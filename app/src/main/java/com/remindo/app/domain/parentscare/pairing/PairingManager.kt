package com.remindo.app.domain.parentscare.pairing

import com.remindo.app.domain.parentscare.model.FamilyDeviceRole
import com.remindo.app.domain.parentscare.model.FamilyMember
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository

/**
 * Applies the parent-side approval decision. A pairing code alone is never treated
 * as proof of identity; callers must obtain an authenticated request first.
 */
class PairingManager(
    private val repository: ParentsCareRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun approve(request: PairingRequest, localRole: FamilyDeviceRole) {
        require(request.requesterDeviceId.isNotBlank())
        require(request.requesterDeviceId != repository.getDeviceIdentity()?.deviceId) {
            "A device cannot pair with itself."
        }
        val remoteRole = when (localRole) {
            FamilyDeviceRole.PARENT -> FamilyDeviceRole.CHILD
            FamilyDeviceRole.CHILD -> FamilyDeviceRole.PARENT
        }
        repository.saveFamilyMember(
            FamilyMember(
                deviceId = request.requesterDeviceId,
                displayName = request.requesterDisplayName.ifBlank { "Family device" },
                role = remoteRole,
                pairedAtMillis = clock()
            )
        )
    }

    suspend fun remove(deviceId: String) {
        require(deviceId.isNotBlank())
        repository.removeFamilyMember(deviceId)
    }
}
