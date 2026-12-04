package com.xier.powermesh.data

enum class BatteryAlertCondition(
    val symbol: String
) {

    GREATER_THAN(">"),
    EQUAL_TO("="),
    LESS_THAN("<");

    fun matches(
        batteryLevel: Int,
        threshold: Int
    ): Boolean {

        return when (this) {
            GREATER_THAN -> batteryLevel > threshold
            EQUAL_TO -> batteryLevel == threshold
            LESS_THAN -> batteryLevel < threshold
        }
    }
}
