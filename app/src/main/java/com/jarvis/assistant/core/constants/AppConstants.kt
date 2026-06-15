package com.jarvis.assistant.core.constants

object AppConstants {
    // WebSocket
    const val WS_DEFAULT_PORT = 8765
    const val WS_HEARTBEAT_INTERVAL_MS = 5_000L
    const val WS_RECONNECT_DELAY_MS = 3_000L
    const val WS_MAX_RECONNECT_ATTEMPTS = 10

    // Wake Word
    const val WAKE_WORD_THRESHOLD = 0.6f
    val WAKE_WORDS = listOf("jarvis", "asistan", "hey jarvis")

    // Notification Channels
    const val CHANNEL_JARVIS_MAIN = "jarvis_main"
    const val CHANNEL_WAKE_WORD = "wake_word"
    const val CHANNEL_TASKS = "tasks"

    // Notification IDs
    const val NOTIF_ID_FOREGROUND = 1001
    const val NOTIF_ID_WAKE_WORD  = 1002
    const val NOTIF_ID_TASK       = 1003

    // Security
    const val PIN_MAX_ATTEMPTS = 5
    const val SESSION_TIMEOUT_MS = 15 * 60 * 1000L // 15 minutes

    // Database
    const val DB_NAME = "jarvis_database"
    const val DB_VERSION = 1

    // API
    const val API_TIMEOUT_SECONDS = 30L
    const val OPENAI_BASE_URL = "https://api.openai.com/"

    // QR Code
    const val QR_CODE_SIZE = 512

    // Task
    const val MAX_TASK_RETRIES = 3
    const val TASK_QUEUE_SIZE = 50

    // Memory
    const val MAX_CONVERSATION_HISTORY = 50
    const val MAX_LONG_TERM_MEMORIES = 200
}
