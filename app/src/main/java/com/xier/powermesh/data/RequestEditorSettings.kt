package com.xier.powermesh.data

import android.content.Context
import com.xier.powermesh.network.RequestOverride
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RequestEditorConfig(
    val enabled: Boolean = false,
    val overrideJson: String = "{}"
)

object RequestEditorSettings {

    private const val PREFS_NAME = "request_editor_settings"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_OVERRIDE_JSON = "override_json"

    private val _config =
        MutableStateFlow(RequestEditorConfig())

    val config = _config.asStateFlow()

    fun initialize(context: Context) {

        val prefs = context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

        val json = prefs.getString(
            KEY_OVERRIDE_JSON,
            "{}"
        ) ?: "{}"

        _config.value = if (RequestOverride.isValid(json)) {
            RequestEditorConfig(
                enabled = prefs.getBoolean(
                    KEY_ENABLED,
                    false
                ),
                overrideJson = json
            )
        } else {
            RequestEditorConfig()
        }
    }

    fun save(
        context: Context,
        enabled: Boolean,
        overrideJson: String
    ): Boolean {

        if (!RequestOverride.isValid(overrideJson)) {
            return false
        }

        val prefs = context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

        prefs.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putString(KEY_OVERRIDE_JSON, overrideJson)
            .apply()

        _config.value = RequestEditorConfig(
            enabled = enabled,
            overrideJson = overrideJson
        )

        return true
    }

    fun reset(context: Context) {
        save(
            context = context,
            enabled = false,
            overrideJson = "{}"
        )
    }
}
