package com.jarvis.assistant.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Command(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: String,
    val params: Map<String, String> = emptyMap(),
    val targetDeviceId: String? = null,
    val priority: Int = 5,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class CommandResult(
    val commandId: String,
    val success: Boolean,
    val data: String? = null,
    val error: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
