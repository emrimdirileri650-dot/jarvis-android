package com.jarvis.assistant.domain.usecase

import com.jarvis.assistant.domain.model.Message
import com.jarvis.assistant.domain.repository.IChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMessagesUseCase @Inject constructor(
    private val chatRepository: IChatRepository
) {
    operator fun invoke(): Flow<List<Message>> = chatRepository.getMessages()
}
