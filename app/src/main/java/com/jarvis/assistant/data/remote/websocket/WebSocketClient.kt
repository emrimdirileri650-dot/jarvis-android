package com.jarvis.assistant.data.remote.websocket

import com.jarvis.assistant.core.constants.AppConstants
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.*
import okio.ByteString
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

enum class WsConnectionState { DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING }

@Singleton
class WebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private var webSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var heartbeatJob: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow(WsConnectionState.DISCONNECTED)
    val state: StateFlow<WsConnectionState> = _state.asStateFlow()

    private val _messages = Channel<WsMessage>(Channel.UNLIMITED)
    val messages: Flow<WsMessage> = _messages.receiveAsFlow()

    private var currentUrl: String? = null
    private var reconnectAttempts = 0
    private var authToken: String = ""

    fun connect(ip: String, port: Int, token: String) {
        authToken = token
        currentUrl = "ws://$ip:$port/jarvis"
        attemptConnect()
    }

    private fun attemptConnect() {
        val url = currentUrl ?: return
        _state.value = WsConnectionState.CONNECTING
        Timber.i("WebSocket bağlanıyor: $url")
        val request = Request.Builder().url(url).build()
        webSocket = okHttpClient.newWebSocket(request, createListener())
    }

    private fun createListener() = object : WebSocketListener() {
        override fun onOpen(ws: WebSocket, response: Response) {
            Timber.i("WebSocket bağlantısı açıldı")
            _state.value = WsConnectionState.CONNECTED
            reconnectAttempts = 0
            sendAuth()
            startHeartbeat()
        }

        override fun onMessage(ws: WebSocket, text: String) {
            try {
                val msg = json.decodeFromString<WsMessage>(text)
                Timber.d("WS mesajı alındı: ${msg.type}")
                scope.launch { _messages.send(msg) }
            } catch (e: Exception) {
                Timber.e(e, "WS mesaj parse hatası")
            }
        }

        override fun onMessage(ws: WebSocket, bytes: ByteString) {
            onMessage(ws, bytes.utf8())
        }

        override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
            Timber.e(t, "WebSocket hatası")
            _state.value = WsConnectionState.DISCONNECTED
            heartbeatJob?.cancel()
            scheduleReconnect()
        }

        override fun onClosed(ws: WebSocket, code: Int, reason: String) {
            Timber.i("WebSocket kapatıldı: $reason")
            _state.value = WsConnectionState.DISCONNECTED
            heartbeatJob?.cancel()
            if (code != 1000) scheduleReconnect()
        }
    }

    fun send(message: WsMessage): Boolean {
        return try {
            val text = json.encodeToString(message)
            webSocket?.send(text) ?: false
        } catch (e: Exception) {
            Timber.e(e, "WS gönderme hatası")
            false
        }
    }

    fun sendCommand(command: com.jarvis.assistant.domain.model.Command): Boolean {
        val payload = json.encodeToString(command)
        return send(WsMessage(type = WsMessageTypes.COMMAND, payload = payload))
    }

    private fun sendAuth() {
        send(WsMessage(type = WsMessageTypes.AUTH, payload = authToken))
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && _state.value == WsConnectionState.CONNECTED) {
                delay(AppConstants.WS_HEARTBEAT_INTERVAL_MS)
                send(WsMessage(type = WsMessageTypes.HEARTBEAT))
            }
        }
    }

    private fun scheduleReconnect() {
        if (reconnectAttempts >= AppConstants.WS_MAX_RECONNECT_ATTEMPTS) {
            Timber.w("Maksimum yeniden bağlanma denemesi aşıldı")
            return
        }
        _state.value = WsConnectionState.RECONNECTING
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            val delay = AppConstants.WS_RECONNECT_DELAY_MS * (reconnectAttempts + 1)
            Timber.i("${delay}ms sonra yeniden bağlanılacak (deneme ${reconnectAttempts + 1})")
            delay(delay)
            reconnectAttempts++
            attemptConnect()
        }
    }

    fun disconnect() {
        heartbeatJob?.cancel()
        reconnectJob?.cancel()
        webSocket?.close(1000, "Kullanıcı bağlantıyı kapattı")
        webSocket = null
        _state.value = WsConnectionState.DISCONNECTED
        currentUrl = null
    }
}
