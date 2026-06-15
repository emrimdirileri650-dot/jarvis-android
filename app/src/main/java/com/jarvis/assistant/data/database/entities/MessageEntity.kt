package com.jarvis.assistant.data.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "messages", indices = [Index(value = ["timestamp"])])
data class MessageEntity(
    @PrimaryKey val id: String,
    val role: String,         // USER | ASSISTANT | SYSTEM
    val content: String,
    val timestamp: Long,
    val status: String,
    val taskId: String? = null,
    val isVoice: Boolean = false,
    val sessionId: String = ""
)
