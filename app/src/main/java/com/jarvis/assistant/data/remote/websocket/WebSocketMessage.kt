package com.jarvis.assistant.data.remote.websocket

import kotlinx.serialization.Serializable

@Serializable
data class WsMessage(
    val type: String,
    val payload: String = "",
    val senderId: String = "",
    val recipientId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val messageId: String = java.util.UUID.randomUUID().toString()
)

object WsMessageTypes {
    const val HANDSHAKE      = "handshake"
    const val HANDSHAKE_ACK  = "handshake_ack"
    const val HEARTBEAT      = "heartbeat"
    const val HEARTBEAT_ACK  = "heartbeat_ack"
    const val COMMAND        = "command"
    const val COMMAND_RESULT = "command_result"
    const val DEVICE_INFO    = "device_info"
    const val SCREENSHOT     = "screenshot"
    const val ACCESSIBILITY  = "accessibility"
    const val NOTIFICATION   = "notification"
    const val DISCONNECT     = "disconnect"
    const val ERROR          = "error"
    const val AUTH           = "auth"
    const val AUTH_ACK       = "auth_ack"
}
