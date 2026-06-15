package com.jarvis.assistant.presentation.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Jarvis Dark Color Palette
val JarvisBlue = Color(0xFF00B4FF)
val JarvisCyan = Color(0xFF00E5FF)
val JarvisGreen = Color(0xFF00FF88)
val JarvisRed = Color(0xFFFF4444)
val JarvisOrange = Color(0xFFFF8C00)
val JarvisDark = Color(0xFF050A14)
val JarvisDarkSecondary = Color(0xFF0A1628)
val JarvisCard = Color(0xFF0D1F3C)
val JarvisBorder = Color(0xFF1A3358)
val JarvisText = Color(0xFFE8F4FD)
val JarvisTextSecondary = Color(0xFF7BA8CC)

private val DarkColorScheme = darkColorScheme(
    primary = JarvisBlue,
    onPrimary = Color.Black,
    primaryContainer = JarvisCard,
    onPrimaryContainer = JarvisText,
    secondary = JarvisCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0A2040),
    onSecondaryContainer = JarvisCyan,
    tertiary = JarvisGreen,
    onTertiary = Color.Black,
    background = JarvisDark,
    onBackground = JarvisText,
    surface = JarvisDarkSecondary,
    onSurface = JarvisText,
    surfaceVariant = JarvisCard,
    onSurfaceVariant = JarvisTextSecondary,
    outline = JarvisBorder,
    error = JarvisRed,
    onError = Color.White
)

@Composable
fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = JarvisTypography,
        content = content
    )
}
