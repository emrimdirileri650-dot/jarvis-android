package com.jarvis.assistant.presentation.ui.voice

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.jarvis.assistant.presentation.components.JarvisOrb
import com.jarvis.assistant.presentation.components.JarvisTopBar
import com.jarvis.assistant.presentation.theme.*
import com.jarvis.assistant.services.foreground.WakeWordService
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceScreen(
    onCommandRecognized: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val wakeWordDetected by WakeWordService.wakeWordDetected.collectAsState()
    val isListening by WakeWordService.isListening.collectAsState()

    var isRecording by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Uyandırma kelimesini söyleyin...") }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    // TTS init
    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("tr", "TR")
            }
        }
    }

    // Wake word → start recording
    LaunchedEffect(wakeWordDetected) {
        wakeWordDetected?.let { word ->
            statusText = "\"$word\" algılandı! Dinliyorum..."
            startRecognition(context, speechRecognizer) { result ->
                transcript = result
                statusText = "İşleniyor..."
                onCommandRecognized(result)
                WakeWordService.wakeWordDetected.value = null
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
            tts?.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JarvisTopBar(title = "🎤 Sesli Asistan")

        Spacer(Modifier.weight(0.2f))

        // Main Orb
        JarvisOrb(
            isListening = isRecording,
            isProcessing = statusText.contains("İşleniyor"),
            modifier = Modifier.size(180.dp)
        )

        Spacer(Modifier.height(24.dp))

        // Status Text
        Text(
            text = statusText,
            color = JarvisBlue,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        // Wake Words hint
        Text(
            "\"Jarvis\" · \"Asistan\" · \"Hey Jarvis\"",
            color = JarvisTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        // Transcript display
        AnimatedVisibility(visible = transcript.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                color = JarvisCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, JarvisBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Son Komut", color = JarvisTextSecondary,
                        style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(transcript, color = JarvisText,
                        style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Manual Record Button
        if (!micPermission.status.isGranted) {
            Button(
                onClick = { micPermission.launchPermissionRequest() },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisOrange)
            ) {
                Text("Mikrofon İzni Ver")
            }
        } else {
            FloatingActionButton(
                onClick = {
                    if (isRecording) {
                        speechRecognizer?.stopListening()
                        isRecording = false
                        statusText = "Uyandırma kelimesini söyleyin..."
                    } else {
                        isRecording = true
                        statusText = "Dinliyorum..."
                        startRecognition(context, speechRecognizer) { result ->
                            transcript = result
                            isRecording = false
                            statusText = "İşlendi ✓"
                            onCommandRecognized(result)
                        }
                    }
                },
                containerColor = if (isRecording) JarvisGreen else JarvisBlue,
                modifier = Modifier.size(72.dp)
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = "Kayıt",
                    tint = JarvisDark,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Wake word status
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isListening) JarvisGreen else JarvisTextSecondary)
            )
            Text(
                if (isListening) "Uyandırma kelimesi aktif" else "Uyandırma kelimesi pasif",
                color = JarvisTextSecondary,
                style = MaterialTheme.typography.labelMedium
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

private fun startRecognition(
    context: android.content.Context,
    existingRecognizer: SpeechRecognizer?,
    onResult: (String) -> Unit
) {
    val recognizer = existingRecognizer ?: SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "tr-TR")
        putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE_RESULTS, false)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val texts = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            onResult(texts?.firstOrNull() ?: "")
        }
        override fun onError(error: Int) { onResult("") }
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    recognizer.startListening(intent)
}
