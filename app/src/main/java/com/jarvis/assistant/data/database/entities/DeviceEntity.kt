package com.jarvis.assistant.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val ipAddress: String,
    val port: Int,
    val connectionStatus: String,
    val isCurrentDevice: Boolean = false,
    val batteryLevel: Int = -1,
    val androidVersion: String = "",
    val lastSeen: Long,
    val publicKey: String = "",
    val isVerified: Boolean = false
)
