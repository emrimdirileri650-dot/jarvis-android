package com.jarvis.assistant.presentation.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val openAiApiKey: String = "",
    val aiModel: String = "gpt-4o",
    val temperature: Float = 0.7f,
    val continuousListening: Boolean = true,
    val voiceResponse: Boolean = true,
    val wakeWords: String = "jarvis, asistan, hey jarvis",
    val serverPort: String = "8765",
    val autoReconnect: Boolean = true,
    val encryptConnection: Boolean = true,
    val biometricEnabled: Boolean = false,
    val auditLogging: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("jarvis_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(SettingsState(
        openAiApiKey = prefs.getString("openai_api_key", "") ?: "",
        aiModel = prefs.getString("ai_model", "gpt-4o") ?: "gpt-4o",
        temperature = prefs.getFloat("temperature", 0.7f),
        continuousListening = prefs.getBoolean("continuous_listening", true),
        voiceResponse = prefs.getBoolean("voice_response", true),
        wakeWords = prefs.getString("wake_words", "jarvis, asistan, hey jarvis") ?: "jarvis, asistan, hey jarvis",
        serverPort = prefs.getString("server_port", "8765") ?: "8765",
        autoReconnect = prefs.getBoolean("auto_reconnect", true),
        encryptConnection = prefs.getBoolean("encrypt_connection", true),
        biometricEnabled = prefs.getBoolean("biometric_enabled", false),
        auditLogging = prefs.getBoolean("audit_logging", true)
    ))
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    fun setOpenAiKey(key: String) { save("openai_api_key", key); _state.update { it.copy(openAiApiKey = key) } }
    fun setAiModel(model: String) { save("ai_model", model); _state.update { it.copy(aiModel = model) } }
    fun setTemperature(t: Float) { prefs.edit().putFloat("temperature", t).apply(); _state.update { it.copy(temperature = t) } }
    fun setContinuousListening(v: Boolean) { prefs.edit().putBoolean("continuous_listening", v).apply(); _state.update { it.copy(continuousListening = v) } }
    fun setVoiceResponse(v: Boolean) { prefs.edit().putBoolean("voice_response", v).apply(); _state.update { it.copy(voiceResponse = v) } }
    fun setWakeWords(w: String) { save("wake_words", w); _state.update { it.copy(wakeWords = w) } }
    fun setServerPort(p: String) { save("server_port", p); _state.update { it.copy(serverPort = p) } }
    fun setAutoReconnect(v: Boolean) { prefs.edit().putBoolean("auto_reconnect", v).apply(); _state.update { it.copy(autoReconnect = v) } }
    fun setEncryptConnection(v: Boolean) { prefs.edit().putBoolean("encrypt_connection", v).apply(); _state.update { it.copy(encryptConnection = v) } }
    fun setBiometricEnabled(v: Boolean) { prefs.edit().putBoolean("biometric_enabled", v).apply(); _state.update { it.copy(biometricEnabled = v) } }
    fun setAuditLogging(v: Boolean) { prefs.edit().putBoolean("audit_logging", v).apply(); _state.update { it.copy(auditLogging = v) } }

    private fun save(key: String, value: String) { prefs.edit().putString(key, value).apply() }
}
