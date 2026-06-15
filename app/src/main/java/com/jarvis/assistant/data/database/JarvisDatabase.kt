package com.jarvis.assistant.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jarvis.assistant.data.database.dao.*
import com.jarvis.assistant.data.database.entities.*
import com.jarvis.assistant.core.constants.AppConstants

@Database(
    entities = [
        MessageEntity::class,
        TaskEntity::class,
        DeviceEntity::class,
        LogEntity::class,
        MemoryEntity::class,
        SettingsEntity::class
    ],
    version = AppConstants.DB_VERSION,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class JarvisDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun taskDao(): TaskDao
    abstract fun deviceDao(): DeviceDao
    abstract fun logDao(): LogDao
    abstract fun memoryDao(): MemoryDao
    abstract fun settingsDao(): SettingsDao
}
