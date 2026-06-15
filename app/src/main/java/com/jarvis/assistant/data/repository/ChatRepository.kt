package com.jarvis.assistant.data.repository

import com.jarvis.assistant.core.constants.AppConstants
import com.jarvis.assistant.data.database.dao.MessageDao
import com.jarvis.assistant.data.database.dao.MemoryDao
import com.jarvis.assistant.data.database.entities.MessageEntity
import com.jarvis.assistant.data.database.entities.MemoryEntity
import com.jarvis.assistant.data.remote.api.*
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.IChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val messageDao: MessageDao,
    private val memoryDao: MemoryDao,
    private val openAIApi: OpenAIApi
) : IChatRepository {

    companion object {
        private val SYSTEM_PROMPT = """
Sen Jarvis'sin — ileri seviye bir kişisel yapay zeka asistanısın. 
Türkçe ve İngilizce anlarsın, Türkçe yanıt verirsin (kullanıcı İngilizce yazarsa İngilizce yanıt ver).
Kullanıcının Android cihazlarını yönetmesine yardımcı olursun.
Görevleri JSON formatında planla, net ve kısa yanıtlar ver.
Cihaz kontrolü gerektiğinde şu formatı kullan:
ACTION: {type: "app_open|app_close|send_message|...", params: {...}, targetDevice: "phone|tablet"}
Her zaman güvenli, kullanıcı dostu ve verimli bir şekilde hareket et.
        """.trimIndent()
    }

    override fun getMessages(): Flow<List<Message>> =
        messageDao.getAllMessages().map { list -> list.map { it.toDomain() } }

    override suspend fun sendMessage(content: String, isVoice: Boolean): Message {
        val userMsg = Message(role = MessageRole.USER, content = content, isVoice = isVoice)
        saveMessage(userMsg)

        return try {
            val history = messageDao.getRecentMessages(AppConstants.MAX_CONVERSATION_HISTORY)
            val memories = memoryDao.getTopMemories(10)
            val response = callOpenAI(content, history, memories)
            val assistantMsg = Message(role = MessageRole.ASSISTANT, content = response)
            saveMessage(assistantMsg)
            extractAndSaveMemory(content, response)
            assistantMsg
        } catch (e: Exception) {
            Timber.e(e, "OpenAI çağrı hatası")
            val errMsg = Message(
                role = MessageRole.ASSISTANT,
                content = "Üzgünüm, bir hata oluştu: ${e.localizedMessage}",
                status = MessageStatus.ERROR
            )
            saveMessage(errMsg)
            errMsg
        }
    }

    private suspend fun callOpenAI(
        userInput: String,
        history: List<MessageEntity>,
        memories: List<MemoryEntity>
    ): String {
        val memoryContext = if (memories.isNotEmpty()) {
            "\n[Hafıza]: ${memories.take(5).joinToString("; ") { it.content }}"
        } else ""

        val systemMsg = ChatMessage("system", SYSTEM_PROMPT + memoryContext)

        val historyMsgs = history.takeLast(20).map {
            ChatMessage(role = it.role.lowercase(), content = it.content)
        }

        val messages = listOf(systemMsg) + historyMsgs +
                listOf(ChatMessage("user", userInput))

        val request = ChatRequest(messages = messages)
        val response = openAIApi.chat(request)
        return response.choices.firstOrNull()?.message?.content
            ?: "Yanıt alınamadı."
    }

    private suspend fun saveMessage(message: Message) {
        messageDao.insertMessage(message.toEntity())
    }

    private suspend fun extractAndSaveMemory(userInput: String, response: String) {
        val combined = "$userInput $response"
        val keywords = listOf("her zaman", "seviyorum", "istemiyorum", "tercih", "alışkanlık",
            "genellikle", "always", "prefer", "hate", "love", "usually")
        if (keywords.any { combined.lowercase().contains(it) }) {
            val memory = MemoryEntity(
                id = java.util.UUID.randomUUID().toString(),
                content = userInput.take(200),
                category = "preference",
                importance = 0.7f,
                createdAt = System.currentTimeMillis(),
                lastAccessedAt = System.currentTimeMillis()
            )
            memoryDao.insertMemory(memory)
        }
    }

    override suspend fun clearHistory() {
        messageDao.deleteOldMessages(System.currentTimeMillis())
    }

    private fun MessageEntity.toDomain() = Message(
        id = id, role = MessageRole.valueOf(role),
        content = content, timestamp = timestamp,
        status = MessageStatus.valueOf(status),
        taskId = taskId, isVoice = isVoice
    )

    private fun Message.toEntity() = MessageEntity(
        id = id, role = role.name, content = content,
        timestamp = timestamp, status = status.name,
        taskId = taskId, isVoice = isVoice
    )
}
