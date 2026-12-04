package com.xier.powermesh.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class LocalBatterySource(
    private val context: Context
) {

    private fun parseBatteryInfo(intent: Intent): BatteryInfo {

        val level = intent.getIntExtra(
            BatteryManager.EXTRA_LEVEL, -1
        )

        val scale = intent.getIntExtra(
            BatteryManager.EXTRA_SCALE, -1
        )

        val status = intent.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        )

        return BatteryInfo(
            level = if (level >= 0 && scale > 0)
                level * 100 / scale else -1,

            voltage = intent.getIntExtra(
                BatteryManager.EXTRA_VOLTAGE, 0
            ) / 1000f,

            temperature = intent.getIntExtra(
                BatteryManager.EXTRA_TEMPERATURE, 0
            ) / 10f,

            isCharging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
        )
    }

    fun getBatteryInfo(): BatteryInfo {

        val intent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return BatteryInfo()

        return parseBatteryInfo(intent)
    }

    fun observeBattery(): Flow<BatteryInfo> = callbackFlow {

        val receiver = object : BroadcastReceiver() {

            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                if (intent != null) {
                    trySend(parseBatteryInfo(intent))
                }
            }
        }

        context.registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        awaitClose {
            context.unregisterReceiver(receiver)
        }
    }
}