package com.jarvis.assistant.data.remote.api

import retrofit2.http.*

data class AdbCommandRequest(val command: String, val deviceId: String = "")
data class AdbCommandResponse(val output: String, val exitCode: Int, val error: String = "")

interface AdbApi {
    @POST("adb/execute")
    suspend fun executeCommand(@Body request: AdbCommandRequest): AdbCommandResponse

    @GET("adb/devices")
    suspend fun listDevices(): List<String>

    @GET("adb/device-info")
    suspend fun getDeviceInfo(@Query("deviceId") deviceId: String): Map<String, String>
}
