package com.jarvis.assistant.domain.model

enum class DeviceType { PHONE, TABLET, TV, WATCH, UNKNOWN }
enum class ConnectionStatus { CONNECTED, DISCONNECTED, CONNECTING, PAIRING }

data class Device(
    val id: String,
    val name: String,
    val type: DeviceType = DeviceType.UNKNOWN,
    val ipAddress: String,
    val port: Int,
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isCurrentDevice: Boolean = false,
    val batteryLevel: Int = -1,
    val androidVersion: String = "",
    val lastSeen: Long = System.currentTimeMillis(),
    val publicKey: String = "",
    val isVerified: Boolean = false
)
