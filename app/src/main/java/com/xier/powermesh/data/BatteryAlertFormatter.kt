package com.xier.powermesh.data

import java.text.DateFormat
import java.util.Date

object BatteryAlertFormatter {

    private val variablePattern =
        Regex("\\{([a-z]+)\\}")

    fun format(
        template: String,
        rule: BatteryAlertRule,
        batteryLevel: Int,
        deviceName: String,
        deviceType: String,
        triggeredAt: Long = System.currentTimeMillis()
    ): String {

        val variables = mapOf(
            "device" to deviceName,
            "battery" to batteryLevel.toString(),
            "threshold" to rule.threshold.toString(),
            "condition" to rule.condition.symbol,
            "time" to DateFormat.getTimeInstance(
                DateFormat.SHORT
            ).format(Date(triggeredAt)),
            "os" to deviceType
        )

        return variablePattern.replace(template) { match ->

            variables[match.groupValues[1]]
                ?: match.value
        }
    }
}