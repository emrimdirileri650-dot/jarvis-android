package com.jarvis.assistant.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.jarvis.assistant.domain.model.TaskStatus
import com.jarvis.assistant.domain.repository.ITaskRepository
import com.jarvis.assistant.domain.usecase.ExecuteTaskUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import java.util.concurrent.TimeUnit

@HiltWorker
class TaskSchedulerWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val taskRepository: ITaskRepository,
    private val executeTaskUseCase: ExecuteTaskUseCase
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val scheduledTasks = taskRepository.getScheduledTasks()
            val now = System.currentTimeMillis()

            scheduledTasks.filter { task ->
                task.scheduledAt != null && task.scheduledAt <= now &&
                        task.status == TaskStatus.SCHEDULED
            }.forEach { task ->
                Timber.i("Zamanlanmış görev yürütülüyor: ${task.title}")
                executeTaskUseCase(task)
            }

            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "TaskSchedulerWorker hatası")
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "jarvis_task_scheduler"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<TaskSchedulerWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
