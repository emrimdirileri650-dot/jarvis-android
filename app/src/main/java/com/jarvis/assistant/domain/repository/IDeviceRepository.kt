package com.jarvis.assistant.domain.repository

import com.jarvis.assistant.domain.model.Device
import kotlinx.coroutines.flow.Flow

interface IDeviceRepository {
    fun getAllDevices(): Flow<List<Device>>
    fun getConnectedDevices(): Flow<List<Device>>
    suspend fun addDevice(device: Device)
    suspend fun removeDevice(device: Device)
    suspend fun connectToDevice(device: Device, token: String)
    suspend fun disconnectDevice(device: Device)
    suspend fun updateDevice(device: Device)
}
