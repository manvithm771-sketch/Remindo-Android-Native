package com.remindo.app.domain.parentscare.communication

/** Authenticated connection metadata for a paired Remindo installation. */
interface DeviceConnection {
    val remoteDeviceId: String
    val isAuthenticated: Boolean
    suspend fun close()
}
