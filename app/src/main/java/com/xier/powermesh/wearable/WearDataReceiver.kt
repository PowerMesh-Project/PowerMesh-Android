package com.xier.powermesh.wearable

import android.util.Log

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService

import com.xier.powermesh.data.ServerSettings
import com.xier.powermesh.network.ApiConfig
import com.xier.powermesh.network.PowerMeshApi
import com.xier.powermesh.network.TelemetryRequest

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel

import java.io.IOException

class WearDataReceiver : WearableListenerService() {

    private val serviceScope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        )

    override fun onDataChanged(
        dataEvents: DataEventBuffer
    ) {

        for (event in dataEvents) {

            if (event.type != DataEvent.TYPE_CHANGED) {
                continue
            }

            if (
                event.dataItem.uri.path !=
                "/powermesh/battery"
            ) {
                continue
            }

            val dataMap =
                DataMapItem.fromDataItem(
                    event.dataItem
                ).dataMap

            val deviceId =
                dataMap.getString("device_id")
                    ?.takeIf { it.isNotBlank() }
                    ?: continue

            val deviceName =
                dataMap.getString("device_name")
                    ?: "Wear OS Watch"

            val batteryLevel =
                dataMap.getInt("battery_level", -1)

            val isCharging =
                dataMap.getBoolean("is_charging")

            if (batteryLevel !in 0..100) {
                continue
            }

            val telemetry = TelemetryRequest(
                deviceId = deviceId,
                deviceName = deviceName,
                deviceType = "wear_os",
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )

            Log.d(
                "PowerMeshWear",
                "Watch received: $deviceName $batteryLevel%"
            )

            serviceScope.launch {

                try {

                    val settings =
                        ServerSettings(applicationContext)

                    ApiConfig.setBaseUrl(
                        settings.getServerUrl()
                    )

                    val success =
                        PowerMeshApi.uploadTelemetry(
                            telemetry
                        )

                    Log.d(
                        "PowerMeshWear",
                        "Watch upload successful: $success"
                    )

                } catch (e: IOException) {

                    Log.e(
                        "PowerMeshWear",
                        "Watch upload failed",
                        e
                    )
                }
            }
        }
    }

    override fun onDestroy() {

        serviceScope.cancel()

        super.onDestroy()
    }
}