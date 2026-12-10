package com.xier.powermesh.data

object BatteryAlertEvaluator {

    fun evaluate(
        deviceId: String,
        batteryLevel: Int,
        serverUrl: String
    ): List<BatteryAlertRule> {

        if (!BatteryAlertSettings.enabled.value) {
            return emptyList()
        }

        if (batteryLevel !in 0..100) {
            return emptyList()
        }

        return BatteryAlertSettings.rules.value.filter { rule ->

            rule.enabled &&

                    rule.isValid() &&

                    rule.deviceId == deviceId &&

                    rule.serverUrl == serverUrl &&

                    rule.condition.matches(
                        batteryLevel,
                        rule.threshold
                    )
        }
    }
}