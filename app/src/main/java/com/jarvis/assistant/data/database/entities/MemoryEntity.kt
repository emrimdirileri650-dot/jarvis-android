package com.jarvis.assistant.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val content: String,
    val category: String = "general",
    val importance: Float = 0.5f,
    val createdAt: Long,
    val accessCount: Int = 0,
    val lastAccessedAt: Long
)
