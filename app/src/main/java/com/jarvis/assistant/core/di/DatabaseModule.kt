package com.jarvis.assistant.core.di

import android.content.Context
import androidx.room.Room
import com.jarvis.assistant.core.constants.AppConstants
import com.jarvis.assistant.data.database.JarvisDatabase
import com.jarvis.assistant.data.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JarvisDatabase =
        Room.databaseBuilder(context, JarvisDatabase::class.java, AppConstants.DB_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides @Singleton fun provideMessageDao(db: JarvisDatabase): MessageDao = db.messageDao()
    @Provides @Singleton fun provideTaskDao(db: JarvisDatabase): TaskDao = db.taskDao()
    @Provides @Singleton fun provideDeviceDao(db: JarvisDatabase): DeviceDao = db.deviceDao()
    @Provides @Singleton fun provideLogDao(db: JarvisDatabase): LogDao = db.logDao()
    @Provides @Singleton fun provideMemoryDao(db: JarvisDatabase): MemoryDao = db.memoryDao()
    @Provides @Singleton fun provideSettingsDao(db: JarvisDatabase): SettingsDao = db.settingsDao()
}
