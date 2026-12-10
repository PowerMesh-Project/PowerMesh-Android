package com.xier.powermesh.data

import android.content.Context

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import org.json.JSONArray
import org.json.JSONObject

object BatteryAlertSettings {

    private const val PREFS_NAME =
        "battery_alert_settings"

    private const val KEY_ENABLED =
        "enabled"

    private const val KEY_RULES =
        "rules"

    private val _enabled =
        MutableStateFlow(false)

    val enabled = _enabled.asStateFlow()

    private val _rules =
        MutableStateFlow<List<BatteryAlertRule>>(
            emptyList()
        )

    val rules = _rules.asStateFlow()

    @Synchronized
    fun initialize(context: Context) {

        val prefs = context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

        _enabled.value =
            prefs.getBoolean(KEY_ENABLED, false)

        val raw = prefs.getString(
            KEY_RULES,
            "[]"
        ) ?: "[]"

        _rules.value = runCatching {

            val array = JSONArray(raw)

            buildList {

                for (i in 0 until array.length()) {

                    val rule = runCatching {

                        val item = array.getJSONObject(i)

                        BatteryAlertRule(
                            id = item.getString("id"),
                            deviceId = item.getString("device_id"),
                            deviceName = item.getString("device_name"),
                            condition = BatteryAlertCondition.valueOf(
                                item.getString("condition")
                            ),
                            threshold = item.getInt("threshold"),
                            serverUrl = item.getString("server_url"),
                            enabled = item.optBoolean("enabled", true),
                            notificationTitle = item.optString(
                                "notification_title",
                                ""
                            ),
                            notificationMessage = item.optString(
                                "notification_message",
                                ""
                            )
                        )

                    }.getOrNull()

                    if (rule != null && rule.isValid()) {
                        add(rule)
                    }
                }
            }

        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun setEnabled(
        context: Context,
        enabled: Boolean
    ) {

        context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()

        _enabled.value = enabled

        if (!enabled) {
            BatteryAlertEngine.resetAllStates(context)
        }
    }

    @Synchronized
    fun saveRule(
        context: Context,
        rule: BatteryAlertRule
    ): Boolean {

        if (!rule.isValid()) {
            return false
        }

        val updated = _rules.value.toMutableList()

        val index = updated.indexOfFirst {
            it.id == rule.id
        }

        if (index >= 0) {
            updated[index] = rule
        } else {
            updated.add(rule)
        }

        persistRules(context, updated)

        return true
    }

    @Synchronized
    fun deleteRule(
        context: Context,
        ruleId: String
    ) {

        val updated = _rules.value.filterNot {
            it.id == ruleId
        }

        persistRules(context, updated)
    }

    private fun persistRules(
        context: Context,
        rules: List<BatteryAlertRule>
    ) {

        val array = JSONArray()

        rules.forEach { rule ->

            array.put(
                JSONObject().apply {

                    put("id", rule.id)
                    put("device_id", rule.deviceId)
                    put("device_name", rule.deviceName)
                    put("condition", rule.condition.name)
                    put("threshold", rule.threshold)
                    put("server_url", rule.serverUrl)
                    put("enabled", rule.enabled)

                    put(
                        "notification_title",
                        rule.notificationTitle
                    )

                    put(
                        "notification_message",
                        rule.notificationMessage
                    )
                }
            )
        }

        context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            .edit()
            .putString(KEY_RULES, array.toString())
            .apply()

        _rules.value = rules.toList()
    }
}
