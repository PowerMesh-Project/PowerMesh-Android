package com.xier.powermesh.network

import org.json.JSONObject

data class TelemetryRequest(
    val deviceId: String,
    val deviceName: String,
    val deviceType: String = "android",
    val batteryLevel: Int,
    val voltage: Float? = null,
    val temperature: Float? = null,
    val isCharging: Boolean
) {

    fun toJson(): String {

        return JSONObject().apply {

            put("device_id", deviceId)
            put("device_name", deviceName)
            put("device_type", deviceType)
            put("battery_level", batteryLevel)

            put("voltage", voltage ?: JSONObject.NULL)
            put("temperature", temperature ?: JSONObject.NULL)

            put("is_charging", isCharging)

        }.toString()
    }
}