package com.jarvis.assistant.core.di

import com.google.gson.Gson
import com.jarvis.assistant.data.repository.ChatRepository
import com.jarvis.assistant.data.repository.DeviceRepository
import com.jarvis.assistant.data.repository.TaskRepository
import com.jarvis.assistant.domain.repository.IChatRepository
import com.jarvis.assistant.domain.repository.IDeviceRepository
import com.jarvis.assistant.domain.repository.ITaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun provideGson(): Gson = Gson()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindChatRepository(impl: ChatRepository): IChatRepository

    @Binds @Singleton
    abstract fun bindTaskRepository(impl: TaskRepository): ITaskRepository

    @Binds @Singleton
    abstract fun bindDeviceRepository(impl: DeviceRepository): IDeviceRepository
}
