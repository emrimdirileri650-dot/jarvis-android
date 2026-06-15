package com.jarvis.assistant.domain.model

enum class LogLevel { DEBUG, INFO, WARN, ERROR, CRITICAL }
enum class LogCategory { SYSTEM, TASK, AI, NETWORK, SECURITY, VOICE, ACCESSIBILITY }

data class LogEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val level: LogLevel = LogLevel.INFO,
    val category: LogCategory = LogCategory.SYSTEM,
    val message: String,
    val details: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val deviceId: String? = null
)
