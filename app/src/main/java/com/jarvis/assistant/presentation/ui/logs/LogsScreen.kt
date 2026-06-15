package com.jarvis.assistant.presentation.ui.logs

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.assistant.data.database.dao.LogDao
import com.jarvis.assistant.data.database.entities.LogEntity
import com.jarvis.assistant.presentation.components.JarvisTopBar
import com.jarvis.assistant.presentation.theme.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogsScreen(logDao: LogDao? = null) {
    var selectedLevel by remember { mutableStateOf("ALL") }
    val levels = listOf("ALL", "DEBUG", "INFO", "WARN", "ERROR")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        JarvisTopBar(title = "📊 Sistem Günlükleri") {
            IconButton(onClick = { /* Clear logs */ }) {
                Icon(Icons.Default.DeleteSweep, null, tint = JarvisTextSecondary)
            }
        }

        // Level Filter
        ScrollableTabRow(
            selectedTabIndex = levels.indexOf(selectedLevel),
            containerColor = JarvisDarkSecondary,
            contentColor = JarvisBlue,
            edgePadding = 0.dp
        ) {
            levels.forEachIndexed { _, level ->
                Tab(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    text = {
                        Text(
                            level,
                            color = if (selectedLevel == level) levelColor(level)
                            else JarvisTextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }

        // Mock log entries for display
        val mockLogs = remember {
            listOf(
                LogEntry("INFO", "SYSTEM", "Jarvis başlatıldı", System.currentTimeMillis()),
                LogEntry("INFO", "AI", "OpenAI bağlantısı hazır", System.currentTimeMillis() - 1000),
                LogEntry("INFO", "NETWORK", "WebSocket sunucusu başlatıldı (port 8765)", System.currentTimeMillis() - 2000),
                LogEntry("DEBUG", "VOICE", "Wake word dinleme aktif", System.currentTimeMillis() - 3000),
                LogEntry("INFO", "ACCESSIBILITY", "Erişilebilirlik servisi bağlandı", System.currentTimeMillis() - 4000),
                LogEntry("WARN", "NETWORK", "Tablet bağlantısı bekleniyor...", System.currentTimeMillis() - 5000),
                LogEntry("DEBUG", "SYSTEM", "Görev kuyruğu temizlendi", System.currentTimeMillis() - 6000),
            )
        }

        val filtered = if (selectedLevel == "ALL") mockLogs
        else mockLogs.filter { it.level == selectedLevel }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(filtered) { entry ->
                LogEntryRow(entry)
            }
        }
    }
}

data class LogEntry(val level: String, val category: String, val message: String, val timestamp: Long)

@Composable
fun LogEntryRow(entry: LogEntry) {
    val color = levelColor(entry.level)
    val timeStr = remember(entry.timestamp) {
        SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date(entry.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(JarvisCard.copy(alpha = 0.5f))
            .border(start = 3.dp, color = color, shape = RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            timeStr, color = JarvisTextSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            modifier = Modifier.width(80.dp)
        )
        Text(
            "[${entry.level}]",
            color = color,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            modifier = Modifier.width(48.dp)
        )
        Text(
            "[${entry.category}]",
            color = JarvisTextSecondary.copy(alpha = 0.7f),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            modifier = Modifier.width(72.dp)
        )
        Text(
            entry.message,
            color = JarvisText,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

fun levelColor(level: String) = when (level) {
    "ERROR", "CRITICAL" -> JarvisRed
    "WARN" -> JarvisOrange
    "INFO" -> JarvisBlue
    "DEBUG" -> JarvisTextSecondary
    else -> JarvisText
}

fun Modifier.border(start: androidx.compose.ui.unit.Dp, color: androidx.compose.ui.graphics.Color, shape: androidx.compose.ui.graphics.Shape): Modifier =
    this.drawBehind {
        drawLine(color = color, start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(0f, size.height),
            strokeWidth = start.toPx())
    }
