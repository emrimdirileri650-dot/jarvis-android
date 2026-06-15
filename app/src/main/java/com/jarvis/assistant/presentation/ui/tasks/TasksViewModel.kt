package com.jarvis.assistant.presentation.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.ITaskRepository
import com.jarvis.assistant.domain.usecase.ExecuteTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val taskRepository: ITaskRepository,
    private val executeTaskUseCase: ExecuteTaskUseCase
) : ViewModel() {

    val tasks: StateFlow<List<Task>> = taskRepository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTasks: StateFlow<List<Task>> = taskRepository.getActiveTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cancelTask(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTaskStatus(task.id, TaskStatus.CANCELLED)
            Timber.i("Görev iptal edildi: ${task.title}")
        }
    }

    fun retryTask(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTaskStatus(task.id, TaskStatus.PENDING)
            executeTaskUseCase(task.copy(status = TaskStatus.PENDING, retryCount = task.retryCount + 1))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { taskRepository.deleteTask(task) }
    }
}
