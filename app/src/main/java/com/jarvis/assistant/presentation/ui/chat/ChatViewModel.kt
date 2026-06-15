package com.jarvis.assistant.presentation.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val inputText: String = "",
    val isVoiceActive: Boolean = false,
    val pendingTasks: List<Task> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val parseCommandUseCase: ParseCommandUseCase,
    private val executeTaskUseCase: ExecuteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        observeMessages()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            getMessagesUseCase().collect { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
        }
    }

    fun onInputChange(text: String) {
        _uiState.update { it.copy(inputText = text, error = null) }
    }

    fun sendMessage() {
        val content = _uiState.value.inputText.trim()
        if (content.isEmpty()) return

        _uiState.update { it.copy(inputText = "", isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                // 1. Check for actionable command
                val parseResult = parseCommandUseCase(content)
                if (parseResult.isActionable && parseResult.tasks.isNotEmpty()) {
                    _uiState.update { it.copy(pendingTasks = parseResult.tasks) }
                    executeTasksInBackground(parseResult.tasks)
                }

                // 2. Send to AI
                val response = sendMessageUseCase(content)
                Timber.d("Asistan yanıtı: ${response.content.take(100)}")
            } catch (e: Exception) {
                Timber.e(e, "Mesaj gönderme hatası")
                _uiState.update { it.copy(error = e.localizedMessage) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun sendVoiceMessage(transcript: String) {
        if (transcript.isBlank()) return
        _uiState.update { it.copy(inputText = transcript) }
        sendVoiceCommand(transcript)
    }

    private fun sendVoiceCommand(content: String) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val parseResult = parseCommandUseCase(content)
                if (parseResult.isActionable) {
                    executeTasksInBackground(parseResult.tasks)
                }
                sendMessageUseCase(content, isVoice = true)
            } catch (e: Exception) {
                Timber.e(e, "Sesli komut hatası")
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun executeTasksInBackground(tasks: List<Task>) {
        viewModelScope.launch {
            tasks.forEach { task ->
                try {
                    executeTaskUseCase(task)
                } catch (e: Exception) {
                    Timber.e(e, "Görev yürütme hatası: ${task.title}")
                }
            }
            _uiState.update { it.copy(pendingTasks = emptyList()) }
        }
    }

    fun toggleVoice() {
        _uiState.update { it.copy(isVoiceActive = !it.isVoiceActive) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
