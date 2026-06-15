package com.jarvis.assistant.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.jarvis.assistant.core.constants.AppConstants
import com.jarvis.assistant.core.constants.Routes
import com.jarvis.assistant.presentation.theme.*
import com.jarvis.assistant.presentation.ui.chat.ChatScreen
import com.jarvis.assistant.presentation.ui.devices.DevicesScreen
import com.jarvis.assistant.presentation.ui.logs.LogsScreen
import com.jarvis.assistant.presentation.ui.settings.SettingsScreen
import com.jarvis.assistant.presentation.ui.tasks.TasksScreen
import com.jarvis.assistant.presentation.ui.voice.VoiceScreen
import com.jarvis.assistant.services.foreground.JarvisForegroundService
import com.jarvis.assistant.services.foreground.WakeWordService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        startJarvisServices()
        setContent {
            JarvisTheme {
                JarvisApp()
            }
        }
    }

    private fun startJarvisServices() {
        startForegroundService(Intent(this, JarvisForegroundService::class.java))
        startForegroundService(Intent(this, WakeWordService::class.java))
    }
}

data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun JarvisApp() {
    val navController = rememberNavController()
    val navItems = listOf(
        NavItem(Routes.CHAT, "Sohbet", Icons.Default.Chat),
        NavItem(Routes.VOICE, "Ses", Icons.Default.Mic),
        NavItem(Routes.TASKS, "Görevler", Icons.Default.Assignment),
        NavItem(Routes.DEVICES, "Cihazlar", Icons.Default.Devices),
        NavItem(Routes.LOGS, "Günlük", Icons.Default.List),
        NavItem(Routes.SETTINGS, "Ayarlar", Icons.Default.Settings)
    )

    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = JarvisDarkSecondary,
                contentColor = JarvisBlue,
                tonalElevation = 0.dp
            ) {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(Routes.CHAT) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(item.icon, item.label,
                                modifier = Modifier.size(22.dp))
                        },
                        label = {
                            Text(item.label, style = MaterialTheme.typography.labelMedium)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisBlue,
                            selectedTextColor = JarvisBlue,
                            unselectedIconColor = JarvisTextSecondary,
                            unselectedTextColor = JarvisTextSecondary,
                            indicatorColor = JarvisBlue.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        containerColor = JarvisDark
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.CHAT,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(JarvisDark)
        ) {
            composable(Routes.CHAT) { ChatScreen() }
            composable(Routes.VOICE) {
                VoiceScreen(onCommandRecognized = { /* forward to chat */ })
            }
            composable(Routes.TASKS) { TasksScreen() }
            composable(Routes.DEVICES) { DevicesScreen() }
            composable(Routes.LOGS) { LogsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
        }
    }
}
