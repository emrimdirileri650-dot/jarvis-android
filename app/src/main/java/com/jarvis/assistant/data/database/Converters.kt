package com.jarvis.assistant.data.database

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun listToString(list: List<String>): String = list.joinToString(",")
    @TypeConverter fun stringToList(str: String): List<String> =
        if (str.isEmpty()) emptyList() else str.split(",")
}
