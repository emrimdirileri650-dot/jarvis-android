package com.jarvis.assistant.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.jarvis.assistant.data.database.Converters

@Entity(tableName = "tasks")
@TypeConverters(Converters::class)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val type: String,
    val status: String,
    val priority: String,
    val subTasksJson: String = "[]",
    val targetDeviceId: String? = null,
    val scheduledAt: Long? = null,
    val repeatInterval: Long? = null,
    val condition: String? = null,
    val createdAt: Long,
    val completedAt: Long? = null,
    val error: String? = null,
    val retryCount: Int = 0,
    val paramsJson: String = "{}"
)
