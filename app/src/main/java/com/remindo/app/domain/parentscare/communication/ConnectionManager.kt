package com.remindo.app.domain.parentscare.communication

/** Manages authenticated connections; discovery/transport is supplied by a platform adapter. */
interface ConnectionManager {
    suspend fun connect(deviceId: String): Result<DeviceConnection>
    suspend fun disconnect(deviceId: String)
}
