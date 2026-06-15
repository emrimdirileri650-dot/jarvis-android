package com.jarvis.assistant.domain.repository

import com.jarvis.assistant.domain.model.Task
import com.jarvis.assistant.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow

interface ITaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    fun getActiveTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: String): Task?
    suspend fun createTask(task: Task): Task
    suspend fun updateTask(task: Task)
    suspend fun updateTaskStatus(id: String, status: TaskStatus, error: String? = null)
    suspend fun deleteTask(task: Task)
    suspend fun getScheduledTasks(): List<Task>
}
