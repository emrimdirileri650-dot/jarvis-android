package com.jarvis.assistant.presentation.ui.tasks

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.presentation.components.*
import com.jarvis.assistant.presentation.theme.*

@Composable
fun TasksScreen(viewModel: TasksViewModel = hiltViewModel()) {
    val tasks by viewModel.tasks.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        JarvisTopBar(title = "📋 Görevler") {
            Text(
                "${tasks.count { it.status == TaskStatus.RUNNING }} aktif",
                color = JarvisGreen,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(end = 16.dp)
            )
        }

        // Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskStatCard(
                label = "Bekleyen",
                count = tasks.count { it.status == TaskStatus.PENDING },
                color = JarvisOrange,
                modifier = Modifier.weight(1f)
            )
            TaskStatCard(
                label = "Çalışan",
                count = tasks.count { it.status == TaskStatus.RUNNING },
                color = JarvisGreen,
                modifier = Modifier.weight(1f)
            )
            TaskStatCard(
                label = "Tamamlanan",
                count = tasks.count { it.status == TaskStatus.COMPLETED },
                color = JarvisBlue,
                modifier = Modifier.weight(1f)
            )
            TaskStatCard(
                label = "Hatalı",
                count = tasks.count { it.status == TaskStatus.FAILED },
                color = JarvisRed,
                modifier = Modifier.weight(1f)
            )
        }

        // Task List
        if (tasks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = JarvisTextSecondary,
                        modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Görev yok", color = JarvisTextSecondary,
                        style = MaterialTheme.typography.bodyLarge)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onCancel = { viewModel.cancelTask(task) },
                        onRetry = { viewModel.retryTask(task) },
                        onDelete = { viewModel.deleteTask(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskStatCard(label: String, count: Int, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    GlowingCard(modifier = modifier, glowColor = color) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), color = color, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge)
            Text(label, color = JarvisTextSecondary,
                style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (task.status) {
        TaskStatus.COMPLETED -> JarvisGreen
        TaskStatus.RUNNING -> JarvisBlue
        TaskStatus.FAILED -> JarvisRed
        TaskStatus.CANCELLED -> JarvisTextSecondary
        TaskStatus.SCHEDULED -> JarvisOrange
        else -> JarvisTextSecondary
    }

    GlowingCard(modifier = Modifier.fillMaxWidth(), glowColor = statusColor) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status indicator
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(statusColor)
            )
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, color = JarvisText, fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyLarge)
                if (task.description.isNotEmpty()) {
                    Text(task.description, color = JarvisTextSecondary,
                        style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriorityChip(task.priority)
                    Text(task.status.name, color = statusColor,
                        style = MaterialTheme.typography.labelMedium)
                }
                task.error?.let { err ->
                    Text("⚠ $err", color = JarvisRed,
                        style = MaterialTheme.typography.labelMedium)
                }
            }

            // Actions
            Row {
                when (task.status) {
                    TaskStatus.FAILED -> IconButton(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, "Yeniden dene", tint = JarvisOrange)
                    }
                    TaskStatus.RUNNING, TaskStatus.PENDING -> IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Stop, "İptal et", tint = JarvisRed)
                    }
                    else -> {}
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Sil", tint = JarvisTextSecondary)
                }
            }
        }
    }
}

@Composable
fun PriorityChip(priority: TaskPriority) {
    val color = when (priority) {
        TaskPriority.CRITICAL -> JarvisRed
        TaskPriority.HIGH -> JarvisOrange
        TaskPriority.NORMAL -> JarvisBlue
        TaskPriority.LOW -> JarvisTextSecondary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.2f))
            .border(0.5.dp, color.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(priority.name, color = color, style = MaterialTheme.typography.labelMedium)
    }
}
