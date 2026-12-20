package com.remindo.app.domain.parentscare.communication

/** Platform-independent transport contract. Implementations must authenticate peers. */
interface MessageTransport {
    suspend fun send(recipientDeviceId: String, payload: ByteArray): Result<Unit>
    suspend fun receive(): Result<ReceivedMessage>
}

data class ReceivedMessage(
    val senderDeviceId: String,
    val payload: ByteArray
)
