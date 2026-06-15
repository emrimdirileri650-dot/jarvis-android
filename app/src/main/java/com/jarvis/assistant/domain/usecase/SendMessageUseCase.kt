package com.jarvis.assistant.domain.usecase

import com.jarvis.assistant.domain.model.Message
import com.jarvis.assistant.domain.repository.IChatRepository
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val chatRepository: IChatRepository
) {
    suspend operator fun invoke(content: String, isVoice: Boolean = false): Message =
        chatRepository.sendMessage(content, isVoice)
}
