package com.xier.powermesh.data

import java.util.UUID

data class BatteryAlertRule(

    val id: String = UUID.randomUUID().toString(),

    val deviceId: String,

    val deviceName: String,

    val condition: BatteryAlertCondition,

    val threshold: Int,

    val serverUrl: String,

    val enabled: Boolean = true,

    val notificationTitle: String = "",

    val notificationMessage: String = ""

) {

    fun isValid(): Boolean {

        return deviceId.isNotBlank() &&
                threshold in 0..100
    }
}