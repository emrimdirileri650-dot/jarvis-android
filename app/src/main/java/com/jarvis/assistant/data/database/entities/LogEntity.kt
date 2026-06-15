package com.jarvis.assistant.data.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "logs", indices = [Index(value = ["timestamp"]), Index(value = ["level"])])
data class LogEntity(
    @PrimaryKey val id: String,
    val level: String,
    val category: String,
    val message: String,
    val details: String? = null,
    val timestamp: Long,
    val deviceId: String? = null
)
