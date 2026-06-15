package com.jarvis.assistant.services.foreground

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.jarvis.assistant.R
import com.jarvis.assistant.core.constants.AppConstants
import com.jarvis.assistant.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber

@AndroidEntryPoint
class WakeWordService : Service() {

    companion object {
        val isListening = MutableStateFlow(false)
        val wakeWordDetected = MutableStateFlow<String?>(null)
        val ACTION_WAKE_WORD = "com.jarvis.assistant.WAKE_WORD_DETECTED"

        // Gerçek wake word için Vosk, Porcupine veya ONNX modeli kullanılır
        private val WAKE_WORD_PATTERNS = listOf(
            "jarvis", "asistan", "hey jarvis"
        )
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var audioRecord: AudioRecord? = null
    private var listenJob: Job? = null

    private val SAMPLE_RATE = 16000
    private val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
    private val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    private val BUFFER_SIZE = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT) * 4

    override fun onCreate() {
        super.onCreate()
        startForeground(AppConstants.NOTIF_ID_WAKE_WORD, buildListeningNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startListening()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startListening() {
        if (isListening.value) return
        listenJob = scope.launch {
            try {
                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT, BUFFER_SIZE
                ).also { record ->
                    record.startRecording()
                    isListening.value = true
                    Timber.i("Wake word dinleme başladı")
                    val buffer = ShortArray(BUFFER_SIZE / 2)
                    while (isActive && record.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        val read = record.read(buffer, 0, buffer.size)
                        if (read > 0) processAudioBuffer(buffer, read)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Wake word dinleme hatası")
            } finally {
                isListening.value = false
            }
        }
    }

    /**
     * Gerçek implementasyonda burada Porcupine/Vosk/ONNX modeli çalışır.
     * Bu demo implementasyon ses enerji seviyesini kontrol eder.
     */
    private suspend fun processAudioBuffer(buffer: ShortArray, size: Int) {
        val rms = calculateRMS(buffer, size)
        // Real implementation: pass buffer to on-device speech recognition model
        // For demo: simulate wake word detection via intent
    }

    private fun calculateRMS(buffer: ShortArray, size: Int): Double {
        var sum = 0.0
        for (i in 0 until size) sum += (buffer[i] * buffer[i]).toDouble()
        return Math.sqrt(sum / size)
    }

    /**
     * Harici speech-to-text sonucu ile wake word tespiti.
     * SpeechRecognizer'dan gelen metin buraya iletilir.
     */
    fun checkForWakeWord(recognizedText: String): Boolean {
        val lower = recognizedText.lowercase().trim()
        val detected = WAKE_WORD_PATTERNS.any { lower.contains(it) }
        if (detected) {
            val word = WAKE_WORD_PATTERNS.first { lower.contains(it) }
            Timber.i("Wake word tespit edildi: $word")
            wakeWordDetected.value = word
            notifyWakeWordDetected(word)
        }
        return detected
    }

    private fun notifyWakeWordDetected(word: String) {
        val intent = Intent(ACTION_WAKE_WORD).apply {
            putExtra("word", word)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    fun stopListening() {
        listenJob?.cancel()
        audioRecord?.apply {
            stop()
            release()
        }
        audioRecord = null
        isListening.value = false
    }

    private fun buildListeningNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, AppConstants.CHANNEL_WAKE_WORD)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_wake_word_listening))
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        stopListening()
        scope.cancel()
        super.onDestroy()
    }
}
