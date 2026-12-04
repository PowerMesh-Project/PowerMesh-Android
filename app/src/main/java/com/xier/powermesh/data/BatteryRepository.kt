package com.xier.powermesh.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class BatteryRepository(context: Context) {

    private val localSource =
        LocalBatterySource(context.applicationContext)

    fun getLocalBattery(): BatteryInfo {
        return localSource.getBatteryInfo()
    }

    fun observeLocalBattery(): Flow<BatteryInfo> {
        return localSource.observeBattery()
    }
}