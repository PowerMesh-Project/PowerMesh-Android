package com.xier.powermesh.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

data class WatchBatteryInfo(
    val level: Int,
    val isCharging: Boolean
)

class WatchBatterySource(
    private val context: Context
) {

    fun getBatteryInfo(): WatchBatteryInfo {

        val intent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = intent?.getIntExtra(
            BatteryManager.EXTRA_LEVEL, -1
        ) ?: -1

        val scale = intent?.getIntExtra(
            BatteryManager.EXTRA_SCALE, -1
        ) ?: -1

        val status = intent?.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        ) ?: -1

        val percentage = if (level >= 0 && scale > 0) {
            (level * 100f / scale)
                .toInt()
                .coerceIn(0, 100)
        } else {
            -1
        }

        return WatchBatteryInfo(
            level = percentage,
            isCharging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
        )
    }
}