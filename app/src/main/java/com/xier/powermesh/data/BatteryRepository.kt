package com.xier.powermesh.data

import android.content.Context
import android.os.Build

import com.xier.powermesh.network.PowerMeshApi
import com.xier.powermesh.network.TelemetryRequest

import kotlinx.coroutines.flow.Flow

import java.time.Instant
import java.time.OffsetDateTime

import com.xier.powermesh.network.ApiConfig
class BatteryRepository(context: Context) {

    private val localSource =
        LocalBatterySource(context.applicationContext)

    private val deviceIdentity =
        DeviceIdentity(context.applicationContext)

    val localDeviceId: String =
        deviceIdentity.getDeviceId()

    fun getLocalBattery(): BatteryInfo {
        return localSource.getBatteryInfo()
    }

    fun observeLocalBattery(): Flow<BatteryInfo> {
        return localSource.observeBattery()
    }

    suspend fun uploadLocalBattery(): Boolean {

        val battery = getLocalBattery()

        if (battery.level !in 0..100) {
            return false
        }

        val telemetry = TelemetryRequest(
            deviceId = localDeviceId,
            deviceName = Build.MODEL,
            batteryLevel = battery.level,
            voltage = battery.voltage,
            temperature = battery.temperature,
            isCharging = battery.isCharging
        )

        val config = RequestEditorSettings.config.value

        return PowerMeshApi.uploadTelemetry(
            telemetry = telemetry,
            inspect = true,
            overrideJson = if (config.enabled) {
                config.overrideJson
            } else {
                null
            }
        )
    }
    suspend fun getRemoteDevices(): List<DeviceInfo> {

        return PowerMeshApi.getDevices()

            .map { remote ->

                DeviceInfo(
                    id = remote.deviceId,
                    name = remote.displayName
                        ?.takeIf { it.isNotBlank() }
                        ?: remote.deviceName,

                    type = when (remote.deviceType.lowercase()) {

                        "android" -> DeviceType.ANDROID

                        "meshtastic" -> DeviceType.MESHTASTIC

                        "linux" -> DeviceType.LINUX

                        "wear_os" -> DeviceType.WEAR_OS

                        else -> DeviceType.UNKNOWN
                    },

                    battery = BatteryInfo(
                        level = remote.batteryLevel,
                        voltage = remote.voltage ?: 0f,
                        temperature = remote.temperature ?: 0f,
                        isCharging = remote.isCharging ?: false
                    ),

                    isLocal = false,

                    lastUpdated = OffsetDateTime.parse(
                        remote.lastUpdated
                    ).toInstant().toEpochMilli()
                )
            }
    }

    private val serverSettings =
        ServerSettings(context.applicationContext)

    init {
        RequestEditorSettings.initialize(context.applicationContext)

        ApiConfig.setBaseUrl(
            serverSettings.getServerUrl()
        )
    }

    fun getServerUrl(): String {

        return serverSettings.getServerUrl()
    }

    fun setServerUrl(url: String) {

        serverSettings.setServerUrl(url)

        ApiConfig.setBaseUrl(
            serverSettings.getServerUrl()
        )
    }

    suspend fun checkServerHealth(): Boolean {

        return PowerMeshApi.checkHealth()
    }

    suspend fun renameDevice(
        deviceId: String,
        displayName: String?
    ): Boolean {

        return PowerMeshApi.renameDevice(
            deviceId = deviceId,
            displayName = displayName
        )
    }

}