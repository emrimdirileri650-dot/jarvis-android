package com.jarvis.assistant.data.database.dao

import androidx.room.*
import com.jarvis.assistant.data.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY createdAt DESC")
    fun getTasksByStatus(status: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE scheduledAt IS NOT NULL AND status = 'SCHEDULED' ORDER BY scheduledAt ASC")
    suspend fun getScheduledTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','RUNNING') ORDER BY priority DESC, createdAt ASC")
    fun getActiveTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt, error = :error WHERE id = :id")
    suspend fun updateTaskStatus(id: String, status: String, completedAt: Long? = null, error: String? = null)

    @Query("DELETE FROM tasks WHERE status = 'COMPLETED' AND completedAt < :before")
    suspend fun deleteOldCompletedTasks(before: Long)
}
