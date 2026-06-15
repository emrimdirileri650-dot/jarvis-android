package com.jarvis.assistant.domain.usecase

import com.jarvis.assistant.domain.model.*
import timber.log.Timber
import javax.inject.Inject

/**
 * Doğal dil komutunu Task listesine çevirir.
 * Gerçek projede OpenAI function calling veya özel bir NLP pipeline kullanılır.
 */
class ParseCommandUseCase @Inject constructor() {

    data class ParseResult(
        val tasks: List<Task>,
        val response: String,
        val isActionable: Boolean
    )

    operator fun invoke(input: String): ParseResult {
        val lower = input.lowercase().trim()
        Timber.d("Komut analiz ediliyor: $input")

        return when {
            lower.contains("youtube") && lower.contains("aç") -> ParseResult(
                tasks = listOf(Task(
                    title = "YouTube Aç",
                    type = TaskType.APP_OPEN,
                    params = mapOf("packageName" to "com.google.android.youtube",
                        "appName" to "YouTube")
                )),
                response = "YouTube açılıyor...",
                isActionable = true
            )
            lower.contains("spotify") && (lower.contains("aç") || lower.contains("başlat")) -> ParseResult(
                tasks = listOf(Task(
                    title = "Spotify Başlat",
                    type = TaskType.APP_OPEN,
                    params = mapOf("packageName" to "com.spotify.music",
                        "appName" to "Spotify")
                )),
                response = "Spotify açılıyor...",
                isActionable = true
            )
            lower.contains("whatsapp") && lower.contains("aç") -> ParseResult(
                tasks = listOf(Task(
                    title = "WhatsApp Aç",
                    type = TaskType.APP_OPEN,
                    params = mapOf("packageName" to "com.whatsapp",
                        "appName" to "WhatsApp")
                )),
                response = "WhatsApp açılıyor...",
                isActionable = true
            )
            lower.contains("ses") && (lower.contains("aç") || lower.contains("artır")) -> ParseResult(
                tasks = listOf(Task(
                    title = "Ses Yükselt",
                    type = TaskType.SYSTEM_SETTING,
                    params = mapOf("setting" to "volume", "value" to "up")
                )),
                response = "Ses seviyesi artırılıyor...",
                isActionable = true
            )
            lower.contains("ses") && (lower.contains("kapat") || lower.contains("azalt")) -> ParseResult(
                tasks = listOf(Task(
                    title = "Ses Azalt",
                    type = TaskType.SYSTEM_SETTING,
                    params = mapOf("setting" to "volume", "value" to "down")
                )),
                response = "Ses seviyesi azaltılıyor...",
                isActionable = true
            )
            lower.contains("wifi") && lower.contains("aç") -> ParseResult(
                tasks = listOf(Task(
                    title = "WiFi Aç",
                    type = TaskType.SYSTEM_SETTING,
                    params = mapOf("setting" to "wifi", "value" to "on")
                )),
                response = "WiFi açılıyor...",
                isActionable = true
            )
            lower.contains("bluetooth") && lower.contains("aç") -> ParseResult(
                tasks = listOf(Task(
                    title = "Bluetooth Aç",
                    type = TaskType.SYSTEM_SETTING,
                    params = mapOf("setting" to "bluetooth", "value" to "on")
                )),
                response = "Bluetooth açılıyor...",
                isActionable = true
            )
            lower.contains("müzik") && lower.contains("oynat") -> ParseResult(
                tasks = listOf(Task(
                    title = "Müzik Oynat",
                    type = TaskType.MEDIA_CONTROL,
                    params = mapOf("action" to "play")
                )),
                response = "Müzik oynatılıyor...",
                isActionable = true
            )
            lower.contains("müzik") && lower.contains("durdur") -> ParseResult(
                tasks = listOf(Task(
                    title = "Müzik Durdur",
                    type = TaskType.MEDIA_CONTROL,
                    params = mapOf("action" to "pause")
                )),
                response = "Müzik duraklatılıyor...",
                isActionable = true
            )
            else -> ParseResult(
                tasks = emptyList(),
                response = "",
                isActionable = false
            )
        }
    }
}
