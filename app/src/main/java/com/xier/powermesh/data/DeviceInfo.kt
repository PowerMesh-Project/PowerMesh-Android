package com.xier.powermesh.data

data class DeviceInfo(
    val id: String,
    val name: String,
    val type: DeviceType,
    val battery: BatteryInfo,
    val isLocal: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)