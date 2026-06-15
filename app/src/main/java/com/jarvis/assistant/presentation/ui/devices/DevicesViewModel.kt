package com.jarvis.assistant.presentation.ui.devices

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.remote.websocket.WebSocketClient
import com.jarvis.assistant.data.remote.websocket.WsConnectionState
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.IDeviceRepository
import com.jarvis.assistant.security.SecurityManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DevicesViewModel @Inject constructor(
    private val deviceRepository: IDeviceRepository,
    private val webSocketClient: WebSocketClient,
    private val securityManager: SecurityManager
) : ViewModel() {

    val devices: StateFlow<List<Device>> = deviceRepository.getAllDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wsState: StateFlow<WsConnectionState> = webSocketClient.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WsConnectionState.DISCONNECTED)

    var showAddDialog by mutableStateOf(false)
        private set

    fun connectDevice(device: Device) {
        viewModelScope.launch {
            val token = securityManager.generateDeviceToken()
            deviceRepository.connectToDevice(device, token)
            Timber.i("Cihaza bağlanılıyor: ${device.name}")
        }
    }

    fun disconnectDevice(device: Device) {
        viewModelScope.launch { deviceRepository.disconnectDevice(device) }
    }

    fun removeDevice(device: Device) {
        viewModelScope.launch { deviceRepository.removeDevice(device) }
    }

    fun addDevice(ip: String, port: Int) {
        viewModelScope.launch {
            val device = Device(
                id = java.util.UUID.randomUUID().toString(),
                name = "Cihaz ($ip)",
                type = DeviceType.UNKNOWN,
                ipAddress = ip,
                port = port,
                connectionStatus = ConnectionStatus.DISCONNECTED
            )
            deviceRepository.addDevice(device)
        }
    }

    fun showAddDialog() { showAddDialog = true }
    fun dismissAddDialog() { showAddDialog = false }
}
