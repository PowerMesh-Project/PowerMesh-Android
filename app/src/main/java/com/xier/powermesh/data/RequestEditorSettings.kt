package com.xier.powermesh.data

import android.content.Context
import com.xier.powermesh.network.RequestOverride
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RequestEditorConfig(
    val overrideJson: String = "{}"
)

object RequestEditorSettings {

    private const val PREFS_NAME = "request_editor_settings"
    private const val KEY_OVERRIDE_JSON = "override_json"

    private val _config =
        MutableStateFlow(RequestEditorConfig())

    val config = _config.asStateFlow()

    @Synchronized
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
                overrideJson = json
            )

        } else {

            RequestEditorConfig()
        }

        // Remove legacy automatic override settings.
        prefs.edit()
            .remove("enabled")
            .apply()
    }

    @Synchronized
    fun save(
        context: Context,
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
            .putString(KEY_OVERRIDE_JSON, overrideJson)
            .remove("enabled")
            .apply()

        _config.value = RequestEditorConfig(
            overrideJson = overrideJson
        )

        return true
    }

    fun reset(context: Context) {

        save(
            context = context,
            overrideJson = "{}"
        )
    }
}