package com.xier.powermesh.data

import android.content.Context

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeviceStatusRules(

    val onlineThreshold: Long = 120L,

    val offlineThreshold: Long = 300L,

    val onlineColor: Int = 0xFF4CAF50.toInt(),

    val idleColor: Int = 0xFFFF9800.toInt(),

    val offlineColor: Int = 0xFF757575.toInt()
)

object DeviceStatusSettings {

    private const val PREFS_NAME =
        "device_status_settings"

    private val _rules =
        MutableStateFlow(DeviceStatusRules())

    val rules = _rules.asStateFlow()

    fun initialize(context: Context) {

        val prefs =
            context.applicationContext
                .getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )

        val defaults = DeviceStatusRules()

        val savedRules = DeviceStatusRules(

            onlineThreshold = prefs.getLong(
                "online_threshold",
                defaults.onlineThreshold
            ),

            offlineThreshold = prefs.getLong(
                "offline_threshold",
                defaults.offlineThreshold
            ),

            onlineColor = prefs.getInt(
                "online_color",
                defaults.onlineColor
            ),

            idleColor = prefs.getInt(
                "idle_color",
                defaults.idleColor
            ),

            offlineColor = prefs.getInt(
                "offline_color",
                defaults.offlineColor
            )
        )

        _rules.value = if (isValid(savedRules)) {
            savedRules
        } else {
            defaults
        }
    }

    fun isValid(rules: DeviceStatusRules): Boolean {

        return rules.onlineThreshold > 0 &&
            rules.offlineThreshold >
                rules.onlineThreshold &&
            rules.offlineThreshold <= 604800L
    }

    fun save(
        context: Context,
        rules: DeviceStatusRules
    ): Boolean {

        if (!isValid(rules)) {
            return false
        }

        val prefs =
            context.applicationContext
                .getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )

        prefs.edit()

            .putLong(
                "online_threshold",
                rules.onlineThreshold
            )

            .putLong(
                "offline_threshold",
                rules.offlineThreshold
            )

            .putInt(
                "online_color",
                rules.onlineColor
            )

            .putInt(
                "idle_color",
                rules.idleColor
            )

            .putInt(
                "offline_color",
                rules.offlineColor
            )

            .apply()

        _rules.value = rules

        return true
    }

    fun reset(context: Context) {

        save(
            context,
            DeviceStatusRules()
        )
    }
}
