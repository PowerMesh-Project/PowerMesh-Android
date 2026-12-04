package com.xier.powermesh.data

import android.content.Context
import android.os.Build
import com.xier.powermesh.network.TelemetryRequest
import org.json.JSONObject
import java.util.UUID

object RequestTemplate {

    fun create(context: Context): String {

        val source = LocalBatterySource(
            context.applicationContext
        )

        val battery = source.getBatteryInfo()

        val telemetry = TelemetryRequest(
            deviceId = UUID.randomUUID().toString(),
            deviceName = Build.MODEL,
            deviceType = "android",
            batteryLevel = battery.level,
            voltage = battery.voltage,
            temperature = battery.temperature,
            isCharging = battery.isCharging
        )

        return JSONObject(
            telemetry.toJson()
        ).toString(4)
    }
}
