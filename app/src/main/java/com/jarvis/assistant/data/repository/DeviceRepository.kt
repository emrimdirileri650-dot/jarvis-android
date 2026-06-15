package com.jarvis.assistant.data.repository

import com.jarvis.assistant.data.database.dao.DeviceDao
import com.jarvis.assistant.data.database.entities.DeviceEntity
import com.jarvis.assistant.data.remote.websocket.WebSocketClient
import com.jarvis.assistant.domain.model.*
import com.jarvis.assistant.domain.repository.IDeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val deviceDao: DeviceDao,
    private val webSocketClient: WebSocketClient
) : IDeviceRepository {

    override fun getAllDevices(): Flow<List<Device>> =
        deviceDao.getAllDevices().map { list -> list.map { it.toDomain() } }

    override fun getConnectedDevices(): Flow<List<Device>> =
        deviceDao.getConnectedDevices().map { list -> list.map { it.toDomain() } }

    override suspend fun addDevice(device: Device) {
        deviceDao.insertDevice(device.toEntity())
        Timber.i("Cihaz eklendi: ${device.name} @ ${device.ipAddress}")
    }

    override suspend fun removeDevice(device: Device) {
        deviceDao.deleteDevice(device.toEntity())
    }

    override suspend fun connectToDevice(device: Device, token: String) {
        webSocketClient.connect(device.ipAddress, device.port, token)
        deviceDao.insertDevice(
            device.copy(connectionStatus = ConnectionStatus.CONNECTING).toEntity()
        )
    }

    override suspend fun disconnectDevice(device: Device) {
        webSocketClient.disconnect()
        deviceDao.insertDevice(
            device.copy(connectionStatus = ConnectionStatus.DISCONNECTED).toEntity()
        )
    }

    override suspend fun updateDevice(device: Device) {
        deviceDao.updateDevice(device.toEntity())
    }

    private fun DeviceEntity.toDomain() = Device(
        id = id, name = name,
        type = DeviceType.valueOf(type),
        ipAddress = ipAddress, port = port,
        connectionStatus = ConnectionStatus.valueOf(connectionStatus),
        isCurrentDevice = isCurrentDevice,
        batteryLevel = batteryLevel,
        androidVersion = androidVersion,
        lastSeen = lastSeen,
        publicKey = publicKey,
        isVerified = isVerified
    )

    private fun Device.toEntity() = DeviceEntity(
        id = id, name = name, type = type.name,
        ipAddress = ipAddress, port = port,
        connectionStatus = connectionStatus.name,
        isCurrentDevice = isCurrentDevice,
        batteryLevel = batteryLevel,
        androidVersion = androidVersion,
        lastSeen = lastSeen,
        publicKey = publicKey,
        isVerified = isVerified
    )
}
