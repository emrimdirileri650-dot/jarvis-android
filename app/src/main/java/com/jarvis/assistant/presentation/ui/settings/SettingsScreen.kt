package com.jarvis.assistant.presentation.ui.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jarvis.assistant.presentation.components.GlowingCard
import com.jarvis.assistant.presentation.components.JarvisTopBar
import com.jarvis.assistant.presentation.theme.*

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    var showApiKey by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        JarvisTopBar(title = "⚙️ Ayarlar")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // AI Settings
            SettingsSection(title = "🤖 Yapay Zeka") {
                SettingsTextField(
                    label = "OpenAI API Anahtarı",
                    value = state.openAiApiKey,
                    onValueChange = viewModel::setOpenAiKey,
                    isPassword = true,
                    showPassword = showApiKey,
                    onTogglePassword = { showApiKey = !showApiKey }
                )
                SettingsDropdown(
                    label = "Model",
                    selected = state.aiModel,
                    options = listOf("gpt-4o", "gpt-4o-mini", "gpt-4-turbo", "gpt-3.5-turbo"),
                    onSelect = viewModel::setAiModel
                )
                SettingsSlider(
                    label = "Sıcaklık (${String.format("%.1f", state.temperature)})",
                    value = state.temperature,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::setTemperature
                )
            }

            // Voice Settings
            SettingsSection(title = "🎤 Ses Asistan") {
                SettingsSwitch(
                    label = "Sürekli Dinleme",
                    description = "Uyandırma kelimesi için arka planda dinle",
                    checked = state.continuousListening,
                    onCheckedChange = viewModel::setContinuousListening
                )
                SettingsSwitch(
                    label = "Sesli Yanıt",
                    description = "Yanıtları sesli olarak oku",
                    checked = state.voiceResponse,
                    onCheckedChange = viewModel::setVoiceResponse
                )
                SettingsTextField(
                    label = "Uyandırma Kelimeleri",
                    value = state.wakeWords,
                    onValueChange = viewModel::setWakeWords
                )
            }

            // Connection Settings
            SettingsSection(title = "📡 Bağlantı") {
                SettingsTextField(
                    label = "Sunucu Portu",
                    value = state.serverPort,
                    onValueChange = viewModel::setServerPort
                )
                SettingsSwitch(
                    label = "Otomatik Yeniden Bağlan",
                    description = "Bağlantı kesilince otomatik bağlan",
                    checked = state.autoReconnect,
                    onCheckedChange = viewModel::setAutoReconnect
                )
                SettingsSwitch(
                    label = "Şifreli Bağlantı",
                    description = "TLS ile güvenli bağlantı kullan",
                    checked = state.encryptConnection,
                    onCheckedChange = viewModel::setEncryptConnection
                )
            }

            // Security Settings
            SettingsSection(title = "🔐 Güvenlik") {
                SettingsSwitch(
                    label = "Parmak İzi Kilidi",
                    description = "Uygulama açılışında parmak izi sor",
                    checked = state.biometricEnabled,
                    onCheckedChange = viewModel::setBiometricEnabled
                )
                SettingsSwitch(
                    label = "İşlem Günlüğü",
                    description = "Tüm komutları kaydet",
                    checked = state.auditLogging,
                    onCheckedChange = viewModel::setAuditLogging
                )
            }

            // About
            SettingsSection(title = "ℹ️ Hakkında") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sürüm", color = JarvisTextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Text("1.0.0", color = JarvisText, style = MaterialTheme.typography.bodyMedium)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Geliştirici", color = JarvisTextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Text("Jarvis Team", color = JarvisText, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    GlowingCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = JarvisBlue, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = JarvisBorder, thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SettingsSwitch(label: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = JarvisText, style = MaterialTheme.typography.bodyLarge)
            Text(description, color = JarvisTextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = checked, onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = JarvisDark,
                checkedTrackColor = JarvisBlue,
                uncheckedTrackColor = JarvisBorder
            )
        )
    }
}

@Composable
fun SettingsTextField(
    label: String, value: String, onValueChange: (String) -> Unit,
    isPassword: Boolean = false, showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = JarvisTextSecondary, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (isPassword && !showPassword)
                PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { onTogglePassword?.invoke() }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = JarvisTextSecondary
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisBlue, unfocusedBorderColor = JarvisBorder,
                focusedTextColor = JarvisText, unfocusedTextColor = JarvisText
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
        )
    }
}

@Composable
fun SettingsDropdown(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = JarvisTextSecondary, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selected, onValueChange = {},
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisBlue, unfocusedBorderColor = JarvisBorder,
                    focusedTextColor = JarvisText, unfocusedTextColor = JarvisText
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                modifier = Modifier.background(JarvisCard)) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = JarvisText) },
                        onClick = { onSelect(option); expanded = false },
                        modifier = Modifier.background(
                            if (option == selected) JarvisBlue.copy(alpha = 0.2f) else androidx.compose.ui.graphics.Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSlider(label: String, value: Float, valueRange: ClosedFloatingPointRange<Float>, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = JarvisTextSecondary, style = MaterialTheme.typography.labelMedium)
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange,
            colors = SliderDefaults.colors(thumbColor = JarvisBlue, activeTrackColor = JarvisBlue,
                inactiveTrackColor = JarvisBorder))
    }
}
