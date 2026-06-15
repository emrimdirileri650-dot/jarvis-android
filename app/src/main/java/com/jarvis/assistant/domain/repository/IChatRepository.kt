package com.jarvis.assistant.domain.repository

import com.jarvis.assistant.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface IChatRepository {
    fun getMessages(): Flow<List<Message>>
    suspend fun sendMessage(content: String, isVoice: Boolean = false): Message
    suspend fun clearHistory()
}
