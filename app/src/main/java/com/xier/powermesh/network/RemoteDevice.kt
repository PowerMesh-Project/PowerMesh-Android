package com.xier.powermesh.network

data class RemoteDevice(
    val deviceId: String,
    val deviceName: String,
    val deviceType: String,
    val batteryLevel: Int,
    val voltage: Float?,
    val temperature: Float?,
    val isCharging: Boolean?,
    val lastUpdated: String,
    val displayName: String? = null
)