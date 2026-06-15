package com.jarvis.assistant.domain.usecase

import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.ITaskRepository
import com.jarvis.assistant.services.accessibility.JarvisAccessibilityService
import timber.log.Timber
import javax.inject.Inject

class ExecuteTaskUseCase @Inject constructor(
    private val taskRepository: ITaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Task> {
        return try {
            taskRepository.updateTaskStatus(task.id, TaskStatus.RUNNING)
            Timber.i("Görev yürütülüyor: ${task.title} [${task.type}]")

            val result = when (task.type) {
                TaskType.APP_OPEN -> executeAppOpen(task)
                TaskType.APP_CLOSE -> executeAppClose(task)
                TaskType.SEND_MESSAGE -> executeSendMessage(task)
                TaskType.SYSTEM_SETTING -> executeSystemSetting(task)
                TaskType.MEDIA_CONTROL -> executeMediaControl(task)
                else -> executeGeneric(task)
            }

            if (result) {
                taskRepository.updateTaskStatus(task.id, TaskStatus.COMPLETED)
                Result.success(task.copy(status = TaskStatus.COMPLETED))
            } else {
                taskRepository.updateTaskStatus(task.id, TaskStatus.FAILED, "Görev başarısız oldu")
                Result.failure(Exception("Görev başarısız oldu: ${task.title}"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Görev yürütme hatası: ${task.id}")
            taskRepository.updateTaskStatus(task.id, TaskStatus.FAILED, e.message)
            Result.failure(e)
        }
    }

    private fun executeAppOpen(task: Task): Boolean {
        val packageName = task.params["packageName"] ?: return false
        return JarvisAccessibilityService.instance?.launchApp(packageName) ?: false
    }

    private fun executeAppClose(task: Task): Boolean {
        val packageName = task.params["packageName"] ?: return false
        return JarvisAccessibilityService.instance?.closeApp(packageName) ?: false
    }

    private fun executeSendMessage(task: Task): Boolean {
        val text = task.params["text"] ?: return false
        return JarvisAccessibilityService.instance?.typeText(text) ?: false
    }

    private fun executeSystemSetting(task: Task): Boolean {
        val setting = task.params["setting"] ?: return false
        val value = task.params["value"] ?: return false
        return JarvisAccessibilityService.instance?.changeSystemSetting(setting, value) ?: false
    }

    private fun executeMediaControl(task: Task): Boolean {
        val action = task.params["action"] ?: return false
        return JarvisAccessibilityService.instance?.controlMedia(action) ?: false
    }

    private fun executeGeneric(task: Task): Boolean {
        Timber.i("Genel görev yürütüldü: ${task.title}")
        return true
    }
}
