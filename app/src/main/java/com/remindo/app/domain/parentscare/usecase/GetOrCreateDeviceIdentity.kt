package com.remindo.app.domain.parentscare.usecase

import com.remindo.app.domain.parentscare.identity.PairingCodeGenerator
import com.remindo.app.domain.parentscare.model.DeviceIdentity
import com.remindo.app.domain.parentscare.repository.ParentsCareRepository
import java.util.UUID

/** Returns the persisted installation identity or creates it once. */
class GetOrCreateDeviceIdentity(
    private val repository: ParentsCareRepository,
    private val pairingCodeGenerator: PairingCodeGenerator,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(): DeviceIdentity {
        repository.getDeviceIdentity()?.let { return it }

        val identity = DeviceIdentity(
            deviceId = UUID.randomUUID().toString(),
            pairingCode = pairingCodeGenerator.generate(),
            createdAtMillis = clock()
        )
        repository.saveDeviceIdentity(identity)
        return repository.getDeviceIdentity() ?: identity
    }
}
