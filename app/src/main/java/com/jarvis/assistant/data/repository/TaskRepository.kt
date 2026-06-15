package com.jarvis.assistant.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jarvis.assistant.data.database.dao.TaskDao
import com.jarvis.assistant.data.database.entities.TaskEntity
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.ITaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val gson: Gson
) : ITaskRepository {

    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks().map { list -> list.map { it.toDomain() } }

    override fun getActiveTasks(): Flow<List<Task>> =
        taskDao.getActiveTasks().map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(id: String): Task? =
        taskDao.getTaskById(id)?.toDomain()

    override suspend fun createTask(task: Task): Task {
        taskDao.insertTask(task.toEntity())
        Timber.i("Görev oluşturuldu: ${task.title}")
        return task
    }

    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun updateTaskStatus(id: String, status: TaskStatus, error: String?) {
        taskDao.updateTaskStatus(
            id = id,
            status = status.name,
            completedAt = if (status == TaskStatus.COMPLETED || status == TaskStatus.FAILED)
                System.currentTimeMillis() else null,
            error = error
        )
    }

    override suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task.toEntity())
    }

    override suspend fun getScheduledTasks(): List<Task> =
        taskDao.getScheduledTasks().map { it.toDomain() }

    private fun TaskEntity.toDomain(): Task {
        val subTasks: List<SubTask> = try {
            gson.fromJson(subTasksJson, object : TypeToken<List<SubTask>>() {}.type)
        } catch (e: Exception) { emptyList() }
        val params: Map<String, String> = try {
            gson.fromJson(paramsJson, object : TypeToken<Map<String, String>>() {}.type)
        } catch (e: Exception) { emptyMap() }

        return Task(
            id = id, title = title, description = description,
            type = TaskType.valueOf(type), status = TaskStatus.valueOf(status),
            priority = TaskPriority.valueOf(priority),
            subTasks = subTasks, targetDeviceId = targetDeviceId,
            scheduledAt = scheduledAt, repeatInterval = repeatInterval,
            condition = condition, createdAt = createdAt,
            completedAt = completedAt, error = error,
            retryCount = retryCount, params = params
        )
    }

    private fun Task.toEntity() = TaskEntity(
        id = id, title = title, description = description,
        type = type.name, status = status.name, priority = priority.name,
        subTasksJson = gson.toJson(subTasks),
        targetDeviceId = targetDeviceId,
        scheduledAt = scheduledAt, repeatInterval = repeatInterval,
        condition = condition, createdAt = createdAt,
        completedAt = completedAt, error = error,
        retryCount = retryCount, paramsJson = gson.toJson(params)
    )
}
