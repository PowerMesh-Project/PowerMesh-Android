package com.xier.powermesh.data

import android.content.Context

object BatteryAlertMonitor {

    private const val MAX_REMOTE_AGE = 300_000L

    fun process(
        context: Context,
        device: DeviceInfo,
        serverUrl: String
    ) {

        if (device.battery.level !in 0..100) {
            return
        }

        if (!device.isLocal) {

            val age =
                System.currentTimeMillis() -
                        device.lastUpdated

            if (age !in 0..MAX_REMOTE_AGE) {
                return
            }
        }

        BatteryAlertEngine.process(
            context = context,
            deviceId = device.id,
            deviceName = device.name,
            deviceType = device.type.name,
            batteryLevel = device.battery.level,
            serverUrl = serverUrl
        )
    }
}