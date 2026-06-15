package com.jarvis.assistant.presentation.ui.devices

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.presentation.components.*
import com.jarvis.assistant.presentation.theme.*

@Composable
fun DevicesScreen(
    onQrScan: () -> Unit = {},
    viewModel: DevicesViewModel = hiltViewModel()
) {
    val devices by viewModel.devices.collectAsState()
    val wsState by viewModel.wsState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        JarvisTopBar(title = "📡 Cihazlar") {
            IconButton(onClick = onQrScan) {
                Icon(Icons.Default.QrCodeScanner, "QR Tara", tint = JarvisBlue)
            }
        }

        // Connection Status Banner
        Surface(
            color = when (wsState) {
                com.jarvis.assistant.data.remote.websocket.WsConnectionState.CONNECTED -> JarvisGreen.copy(alpha = 0.15f)
                com.jarvis.assistant.data.remote.websocket.WsConnectionState.CONNECTING,
                com.jarvis.assistant.data.remote.websocket.WsConnectionState.RECONNECTING -> JarvisOrange.copy(alpha = 0.15f)
                else -> JarvisRed.copy(alpha = 0.1f)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val (icon, color, label) = when (wsState) {
                    com.jarvis.assistant.data.remote.websocket.WsConnectionState.CONNECTED ->
                        Triple(Icons.Default.Wifi, JarvisGreen, "Bağlı")
                    com.jarvis.assistant.data.remote.websocket.WsConnectionState.CONNECTING ->
                        Triple(Icons.Default.WifiFind, JarvisOrange, "Bağlanıyor...")
                    com.jarvis.assistant.data.remote.websocket.WsConnectionState.RECONNECTING ->
                        Triple(Icons.Default.WifiFind, JarvisOrange, "Yeniden bağlanıyor...")
                    else -> Triple(Icons.Default.WifiOff, JarvisRed, "Bağlantı yok")
                }
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
                Text(label, color = color, style = MaterialTheme.typography.labelMedium)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Add Device Card
            item {
                GlowingCard(modifier = Modifier.fillMaxWidth(), glowColor = JarvisCyan) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.showAddDialog() }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AddCircle, null, tint = JarvisCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Yeni Cihaz Ekle", color = JarvisCyan, fontWeight = FontWeight.Medium)
                    }
                }
            }

            items(devices, key = { it.id }) { device ->
                DeviceCard(
                    device = device,
                    onConnect = { viewModel.connectDevice(device) },
                    onDisconnect = { viewModel.disconnectDevice(device) },
                    onRemove = { viewModel.removeDevice(device) }
                )
            }
        }
    }

    if (viewModel.showAddDialog) {
        AddDeviceDialog(
            onDismiss = { viewModel.dismissAddDialog() },
            onAdd = { ip, port -> viewModel.addDevice(ip, port) }
        )
    }
}

@Composable
fun DeviceCard(
    device: Device,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onRemove: () -> Unit
) {
    val statusColor = when (device.connectionStatus) {
        ConnectionStatus.CONNECTED -> JarvisGreen
        ConnectionStatus.CONNECTING -> JarvisOrange
        else -> JarvisTextSecondary
    }
    val deviceIcon = when (device.type) {
        DeviceType.PHONE -> Icons.Default.PhoneAndroid
        DeviceType.TABLET -> Icons.Default.Tablet
        DeviceType.TV -> Icons.Default.Tv
        else -> Icons.Default.Devices
    }

    GlowingCard(modifier = Modifier.fillMaxWidth(), glowColor = statusColor) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(deviceIcon, null, tint = statusColor, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(device.name, color = JarvisText, fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyLarge)
                Text("${device.ipAddress}:${device.port}", color = JarvisTextSecondary,
                    style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusIndicator(
                        isActive = device.connectionStatus == ConnectionStatus.CONNECTED,
                        label = device.connectionStatus.name
                    )
                    if (device.batteryLevel >= 0) {
                        Text("🔋 ${device.batteryLevel}%", color = JarvisTextSecondary,
                            style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                when (device.connectionStatus) {
                    ConnectionStatus.CONNECTED -> {
                        TextButton(onClick = onDisconnect) {
                            Text("Kes", color = JarvisRed)
                        }
                    }
                    ConnectionStatus.DISCONNECTED -> {
                        TextButton(onClick = onConnect) {
                            Text("Bağlan", color = JarvisBlue)
                        }
                    }
                    else -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp), color = JarvisOrange, strokeWidth = 2.dp)
                    }
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, null, tint = JarvisTextSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun AddDeviceDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var ip by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("8765") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisCard,
        title = { Text("Cihaz Ekle", color = JarvisBlue) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ip, onValueChange = { ip = it },
                    label = { Text("IP Adresi", color = JarvisTextSecondary) },
                    placeholder = { Text("192.168.1.100", color = JarvisTextSecondary.copy(0.5f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisBlue, unfocusedBorderColor = JarvisBorder,
                        focusedTextColor = JarvisText, unfocusedTextColor = JarvisText
                    )
                )
                OutlinedTextField(
                    value = port, onValueChange = { port = it },
                    label = { Text("Port", color = JarvisTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisBlue, unfocusedBorderColor = JarvisBorder,
                        focusedTextColor = JarvisText, unfocusedTextColor = JarvisText
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(ip, port.toIntOrNull() ?: 8765); onDismiss() }) {
                Text("Ekle", color = JarvisBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = JarvisTextSecondary) }
        }
    )
}
