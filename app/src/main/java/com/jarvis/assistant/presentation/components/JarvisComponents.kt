package com.jarvis.assistant.presentation.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.jarvis.assistant.presentation.theme.*
import kotlin.math.*

@Composable
fun JarvisOrb(
    isListening: Boolean,
    isProcessing: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "rotation"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(1500, easing = EaseInOut),
            RepeatMode.Reverse),
        label = "glow"
    )

    val orbColor = when {
        isProcessing -> JarvisOrange
        isListening -> JarvisGreen
        else -> JarvisBlue
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(120.dp)
    ) {
        // Outer glow ring
        if (isListening || isProcessing) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .drawBehind {
                        drawCircle(
                            color = orbColor.copy(alpha = glowAlpha * 0.3f),
                            radius = size.minDimension / 2 * pulseScale
                        )
                    }
            )
        }

        // Rotating arc (processing indicator)
        if (isProcessing) {
            Canvas(modifier = Modifier.size(100.dp)) {
                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = orbColor,
                    startAngle = rotationAngle,
                    sweepAngle = 120f,
                    useCenter = false,
                    style = stroke
                )
            }
        }

        // Main orb
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbColor.copy(alpha = 0.9f),
                            orbColor.copy(alpha = 0.4f),
                            JarvisDark.copy(alpha = 0.8f)
                        )
                    )
                )
        ) {
            // Inner pulse
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp * pulseScale)
                    .clip(CircleShape)
                    .background(orbColor.copy(alpha = 0.6f))
            )
        }
    }
}

@Composable
fun GlowingCard(
    modifier: Modifier = Modifier,
    glowColor: Color = JarvisBlue,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.drawBehind {
            drawRoundRect(
                color = glowColor.copy(alpha = 0.15f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
        },
        colors = CardDefaults.cardColors(containerColor = JarvisCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, glowColor.copy(alpha = 0.3f))
    ) {
        Column(content = content)
    }
}

@Composable
fun StatusIndicator(
    isActive: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(
        targetValue = if (isActive) JarvisGreen else JarvisTextSecondary,
        animationSpec = tween(300),
        label = "status_color"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(animatedColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = animatedColor
        )
    }
}

@Composable
fun ScanlineEffect(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "scan_y"
    )
    Canvas(modifier = modifier) {
        drawLine(
            color = JarvisBlue.copy(alpha = 0.15f),
            start = Offset(0f, size.height * scanY),
            end = Offset(size.width, size.height * scanY),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun JarvisTopBar(
    title: String,
    onMenuClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(JarvisDarkSecondary)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onMenuClick != null) {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, null, tint = JarvisBlue)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = JarvisBlue,
                fontWeight = FontWeight.Bold
            )
        }
        Row(actions)
    }
}
