package com.jarvis.assistant.domain.model

data class Memory(
    val id: String = java.util.UUID.randomUUID().toString(),
    val content: String,
    val category: String = "general",
    val importance: Float = 0.5f,
    val createdAt: Long = System.currentTimeMillis(),
    val accessCount: Int = 0,
    val lastAccessedAt: Long = System.currentTimeMillis()
)
