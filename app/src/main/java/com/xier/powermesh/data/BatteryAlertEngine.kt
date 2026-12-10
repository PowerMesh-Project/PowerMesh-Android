package com.xier.powermesh.data

import android.content.Context

import com.xier.powermesh.service.BatteryAlertNotifier

object BatteryAlertEngine {

    private const val PREFS_NAME =
        "battery_alert_runtime"

    fun process(
        context: Context,
        deviceId: String,
        deviceName: String,
        deviceType: String,
        batteryLevel: Int,
        serverUrl: String
    ): Unit = synchronized(BatteryAlertSettings) {

        if (batteryLevel !in 0..100) {
            return
        }

        val prefs = context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

        val allRules = BatteryAlertSettings.rules.value

        val validKeys = allRules.map {
            stateKey(it)
        }.toSet()

        // Remove obsolete runtime states.

        val cleanup = prefs.edit()

        prefs.all.keys
            .filter { it !in validKeys }
            .forEach {
                cleanup.remove(it)
            }

        cleanup.apply()

        // Reset states when alerts are disabled.

        if (!BatteryAlertSettings.enabled.value) {

            resetAllStates(context)

            return
        }

        val matchingRules = BatteryAlertEvaluator.evaluate(
            deviceId = deviceId,
            batteryLevel = batteryLevel,
            serverUrl = serverUrl
        ).map {
            it.id
        }.toSet()

        val deviceRules = allRules.filter {

            it.deviceId == deviceId &&
                    it.serverUrl == serverUrl
        }

        deviceRules.forEach { rule ->

            val key = stateKey(rule)

            if (
                !rule.enabled ||
                !rule.isValid() ||
                rule.id !in matchingRules
            ) {

                prefs.edit()
                    .remove(key)
                    .apply()

                return@forEach
            }

            val alreadyTriggered =
                prefs.getBoolean(key, false)

            if (alreadyTriggered) {
                return@forEach
            }

            val delivered = BatteryAlertNotifier.notify(
                context = context,
                rule = rule,
                batteryLevel = batteryLevel,
                deviceName = deviceName,
                deviceType = deviceType
            )

            if (delivered) {

                prefs.edit()
                    .putBoolean(key, true)
                    .apply()
            }
        }
    }

    private fun stateKey(
        rule: BatteryAlertRule
    ): String {

        return listOf(
            rule.id,
            rule.deviceId,
            rule.serverUrl,
            rule.condition.name,
            rule.threshold.toString()
        ).joinToString("|")
    }

    fun resetAllStates(context: Context): Unit = synchronized(BatteryAlertSettings) {

        context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            .edit()
            .clear()
            .apply()
    }
}
