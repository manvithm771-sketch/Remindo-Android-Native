package com.remindo.app.domain.parentscare.usecase

import com.remindo.app.domain.parentscare.identity.PairingCodeGenerator
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository

/**
 * Rotates the public pairing identifier while preserving the installation's stable device ID.
 * A locally generated replacement is not globally unique until a shared allocator exists.
 */
class RefreshPairingCode(
    private val repository: ParentsCareRepository,
    private val pairingCodeGenerator: PairingCodeGenerator
) {
    suspend operator fun invoke(): String {
        val current = repository.getDeviceIdentity()
            ?: error("Device identity has not been created")
        val updated = current.copy(pairingCode = pairingCodeGenerator.generate())
        repository.saveDeviceIdentity(updated)
        return updated.pairingCode
    }
}