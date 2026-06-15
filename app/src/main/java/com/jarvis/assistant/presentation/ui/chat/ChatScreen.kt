package com.jarvis.assistant.presentation.ui.chat

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.presentation.components.*
import com.jarvis.assistant.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        ScanlineEffect(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {

            // Top Bar
            JarvisTopBar(title = "⚡ JARVIS") {
                StatusIndicator(
                    isActive = !uiState.isLoading,
                    label = if (uiState.isLoading) "İşleniyor..." else "Hazır",
                    modifier = Modifier.padding(end = 16.dp)
                )
            }

            // Messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (uiState.messages.isEmpty()) {
                    item { WelcomeCard() }
                }
                items(uiState.messages, key = { it.id }) { message ->
                    MessageBubble(message = message)
                }
                if (uiState.isLoading) {
                    item { TypingIndicator() }
                }
            }

            // Error Banner
            AnimatedVisibility(visible = uiState.error != null) {
                uiState.error?.let { error ->
                    Surface(
                        color = JarvisRed.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(error, color = JarvisRed,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f))
                            IconButton(onClick = viewModel::clearError) {
                                Icon(Icons.Default.Close, null, tint = JarvisRed)
                            }
                        }
                    }
                }
            }

            // Input Area
            ChatInputBar(
                text = uiState.inputText,
                isVoiceActive = uiState.isVoiceActive,
                isLoading = uiState.isLoading,
                onTextChange = viewModel::onInputChange,
                onSend = viewModel::sendMessage,
                onVoiceToggle = viewModel::toggleVoice
            )
        }
    }
}

@Composable
fun MessageBubble(message: Message) {
    val isUser = message.role == MessageRole.USER
    val timeStr = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // Jarvis Avatar
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(JarvisBlue, JarvisCard)
                        )
                    )
                    .align(Alignment.Bottom),
                contentAlignment = Alignment.Center
            ) {
                Text("J", color = JarvisDark, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        )
                    )
                    .background(
                        if (isUser)
                            Brush.linearGradient(listOf(JarvisBlue.copy(alpha = 0.8f), JarvisCyan.copy(alpha = 0.6f)))
                        else
                            Brush.linearGradient(listOf(JarvisCard, JarvisDarkSecondary))
                    )
                    .border(
                        width = 0.5.dp,
                        color = if (isUser) JarvisBlue.copy(alpha = 0.5f) else JarvisBorder,
                        shape = RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        )
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = message.content,
                    color = JarvisText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = JarvisText,
                        fontSize = androidx.compose.ui.unit.TextUnit(14f,
                            androidx.compose.ui.unit.TextUnitType.Sp)
                    )
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (message.isVoice) {
                    Icon(Icons.Default.Mic, null, tint = JarvisTextSecondary,
                        modifier = Modifier.size(10.dp))
                }
                Text(timeStr, color = JarvisTextSecondary,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = androidx.compose.ui.unit.TextUnit(10f,
                            androidx.compose.ui.unit.TextUnitType.Sp)
                    ))
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    val dot1 by infiniteTransition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(600, delayMillis = 0), RepeatMode.Reverse), label = "d1")
    val dot2 by infiniteTransition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(600, delayMillis = 200), RepeatMode.Reverse), label = "d2")
    val dot3 by infiniteTransition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(600, delayMillis = 400), RepeatMode.Reverse), label = "d3")

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(JarvisCard)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(dot1, dot2, dot3).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(JarvisBlue.copy(alpha = alpha))
            )
        }
    }
}

@Composable
fun WelcomeCard() {
    GlowingCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        glowColor = JarvisBlue
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            JarvisOrb(isListening = false, isProcessing = false)
            Spacer(Modifier.height(16.dp))
            Text(
                "JARVIS",
                style = MaterialTheme.typography.headlineLarge,
                color = JarvisBlue,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Kişisel Yapay Zeka Asistanınız",
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextSecondary
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "\"Jarvis, YouTube aç\" veya \"Jarvis, müzik başlat\" gibi komutlar verebilirsiniz.",
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisText.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    isVoiceActive: Boolean,
    isLoading: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onVoiceToggle: () -> Unit
) {
    Surface(
        color = JarvisDarkSecondary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Voice Button
            IconButton(onClick = onVoiceToggle) {
                Icon(
                    imageVector = if (isVoiceActive) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = "Ses",
                    tint = if (isVoiceActive) JarvisGreen else JarvisTextSecondary
                )
            }

            // Text Field
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Jarvis'e bir şey söyleyin...",
                        color = JarvisTextSecondary.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium)
                },
                singleLine = false,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisBlue,
                    unfocusedBorderColor = JarvisBorder,
                    cursorColor = JarvisBlue,
                    focusedTextColor = JarvisText,
                    unfocusedTextColor = JarvisText
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            )

            Spacer(Modifier.width(8.dp))

            // Send Button
            IconButton(
                onClick = onSend,
                enabled = text.isNotBlank() && !isLoading,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (text.isNotBlank() && !isLoading) JarvisBlue
                        else JarvisBorder
                    )
                    .size(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = JarvisDark,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Send, "Gönder", tint = JarvisDark)
                }
            }
        }
    }
}
