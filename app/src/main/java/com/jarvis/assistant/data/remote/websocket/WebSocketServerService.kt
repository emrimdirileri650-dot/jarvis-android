package com.jarvis.assistant.data.remote.websocket

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.jarvis.assistant.core.constants.AppConstants
import dagger.hilt.android.AndroidEntryPoint
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject

/**
 * WebSocket Server — tablet cihazında çalışır, telefon buraya bağlanır.
 * NanoHTTPD yerine gerçek projede Ktor veya Java ServerSocket kullanabilirsiniz.
 * Bu implementasyon saf Kotlin ServerSocket tabanlıdır.
 */
@AndroidEntryPoint
class WebSocketServerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverJob: Job? = null
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val connectedClients = MutableStateFlow<List<String>>(emptyList())
    val receivedMessages = MutableStateFlow<WsMessage?>(null)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startServer()
        return START_STICKY
    }

    private fun startServer() {
        serverJob = scope.launch {
            try {
                val serverSocket = java.net.ServerSocket(AppConstants.WS_DEFAULT_PORT)
                Timber.i("WebSocket sunucusu port ${AppConstants.WS_DEFAULT_PORT}'da başladı")
                while (isActive) {
                    val clientSocket = serverSocket.accept()
                    Timber.i("Yeni istemci bağlandı: ${clientSocket.inetAddress.hostAddress}")
                    launch { handleClient(clientSocket) }
                }
            } catch (e: Exception) {
                Timber.e(e, "WebSocket sunucu hatası")
            }
        }
    }

    private suspend fun handleClient(socket: java.net.Socket) {
        val reader = socket.getInputStream().bufferedReader()
        val writer = socket.getOutputStream().bufferedWriter()
        val clientId = socket.inetAddress.hostAddress ?: "unknown"

        connectedClients.value = connectedClients.value + clientId

        try {
            // Minimal HTTP upgrade handshake
            performWebSocketHandshake(reader, writer)

            // Read frames loop
            while (socket.isConnected) {
                val line = reader.readLine() ?: break
                if (line.isNotEmpty()) {
                    try {
                        val msg = json.decodeFromString<WsMessage>(line)
                        Timber.d("Sunucu mesaj aldı: ${msg.type}")
                        receivedMessages.value = msg
                        handleServerMessage(msg, writer)
                    } catch (e: Exception) {
                        Timber.e(e, "Mesaj parse hatası")
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "İstemci bağlantı hatası: $clientId")
        } finally {
            socket.close()
            connectedClients.value = connectedClients.value - clientId
            Timber.i("İstemci ayrıldı: $clientId")
        }
    }

    private fun performWebSocketHandshake(
        reader: java.io.BufferedReader,
        writer: java.io.BufferedWriter
    ) {
        // Read HTTP upgrade request headers
        val headers = mutableMapOf<String, String>()
        var line: String
        while (reader.readLine().also { line = it ?: "" } != "") {
            if (line.contains(":")) {
                val (k, v) = line.split(":", limit = 2)
                headers[k.trim().lowercase()] = v.trim()
            }
        }

        val key = headers["sec-websocket-key"] ?: ""
        val acceptKey = generateAcceptKey(key)

        writer.write("HTTP/1.1 101 Switching Protocols\r\n")
        writer.write("Upgrade: websocket\r\n")
        writer.write("Connection: Upgrade\r\n")
        writer.write("Sec-WebSocket-Accept: $acceptKey\r\n")
        writer.write("\r\n")
        writer.flush()
    }

    private fun generateAcceptKey(key: String): String {
        val magicString = "$key258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
        val sha1 = java.security.MessageDigest.getInstance("SHA-1")
        val hash = sha1.digest(magicString.toByteArray())
        return android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
    }

    private suspend fun handleServerMessage(msg: WsMessage, writer: java.io.BufferedWriter) {
        when (msg.type) {
            WsMessageTypes.HEARTBEAT -> {
                val ack = json.encodeToString(WsMessage(type = WsMessageTypes.HEARTBEAT_ACK))
                writer.write(ack)
                writer.newLine()
                writer.flush()
            }
            WsMessageTypes.AUTH -> {
                val ack = json.encodeToString(WsMessage(type = WsMessageTypes.AUTH_ACK, payload = "OK"))
                writer.write(ack)
                writer.newLine()
                writer.flush()
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
