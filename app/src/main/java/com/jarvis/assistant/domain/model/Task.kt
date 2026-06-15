package com.jarvis.assistant.domain.model

import java.util.UUID

enum class TaskStatus {
    PENDING, RUNNING, COMPLETED, FAILED, CANCELLED, SCHEDULED
}

enum class TaskPriority { LOW, NORMAL, HIGH, CRITICAL }

enum class TaskType {
    APP_OPEN, APP_CLOSE, SEND_MESSAGE, MAKE_CALL,
    FILE_OPERATION, SYSTEM_SETTING, WEB_SEARCH,
    SCREEN_ANALYSIS, NOTIFICATION_ACTION, MEDIA_CONTROL,
    SCHEDULED, CUSTOM
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val type: TaskType = TaskType.CUSTOM,
    val status: TaskStatus = TaskStatus.PENDING,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val subTasks: List<SubTask> = emptyList(),
    val targetDeviceId: String? = null,
    val scheduledAt: Long? = null,
    val repeatInterval: Long? = null,
    val condition: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val error: String? = null,
    val retryCount: Int = 0,
    val params: Map<String, String> = emptyMap()
)

data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val status: TaskStatus = TaskStatus.PENDING,
    val order: Int = 0
)
