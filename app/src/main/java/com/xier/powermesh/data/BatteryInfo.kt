package com.xier.powermesh.data

data class BatteryInfo(
    val level: Int = -1,
    val voltage: Float = 0f,
    val temperature: Float = 0f,
    val isCharging: Boolean = false
)