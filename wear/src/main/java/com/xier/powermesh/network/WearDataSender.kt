package com.xier.powermesh.network

import android.content.Context
import android.os.Build
import android.util.Log

import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

import com.xier.powermesh.data.WatchBatteryInfo
import com.xier.powermesh.data.WatchIdentity

class WearDataSender(context: Context) {

    private val appContext =
        context.applicationContext

    private val identity =
        WatchIdentity(appContext)

    fun sendBattery(battery: WatchBatteryInfo) {

        if (battery.level !in 0..100) {
            return
        }

        val request =
            PutDataMapRequest.create(
                "/powermesh/battery"
            ).apply {

                dataMap.putString(
                    "device_id",
                    identity.getDeviceId()
                )

                dataMap.putString(
                    "device_name",
                    Build.MODEL
                )

                dataMap.putString(
                    "device_type",
                    "wear_os"
                )

                dataMap.putInt(
                    "battery_level",
                    battery.level
                )

                dataMap.putBoolean(
                    "is_charging",
                    battery.isCharging
                )

                dataMap.putLong(
                    "timestamp",
                    System.currentTimeMillis()
                )

            }.asPutDataRequest().setUrgent()

        Wearable.getDataClient(appContext)
            .putDataItem(request)

            .addOnSuccessListener {

                Log.d(
                    "PowerMeshWear",
                    "Battery data published: ${battery.level}%"
                )
            }

            .addOnFailureListener { error ->

                Log.e(
                    "PowerMeshWear",
                    "Battery publish failed",
                    error
                )
            }
    }
}