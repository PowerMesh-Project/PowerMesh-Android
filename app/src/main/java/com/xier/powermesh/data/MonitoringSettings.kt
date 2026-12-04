package com.xier.powermesh.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object MonitoringSettings {

    private const val PREFS_NAME =
        "monitoring_settings"

    private const val KEY_SYNC_INTERVAL =
        "sync_interval"

    const val DEFAULT_INTERVAL = 30L

    const val MIN_INTERVAL = 15L

    const val MAX_INTERVAL = 86400L

    private val _syncInterval =
        MutableStateFlow(DEFAULT_INTERVAL)

    val syncInterval =
        _syncInterval.asStateFlow()

    fun initialize(context: Context) {

        val preferences =
            context.applicationContext
                .getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )

        _syncInterval.value =
            preferences.getLong(
                KEY_SYNC_INTERVAL,
                DEFAULT_INTERVAL
            ).coerceIn(
                MIN_INTERVAL,
                MAX_INTERVAL
            )
    }

    fun setSyncInterval(
        context: Context,
        seconds: Long
    ): Boolean {

        if (seconds !in MIN_INTERVAL..MAX_INTERVAL) {
            return false
        }

        val preferences =
            context.applicationContext
                .getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )

        preferences.edit()
            .putLong(KEY_SYNC_INTERVAL, seconds)
            .apply()

        _syncInterval.value = seconds

        return true
    }

    fun reset(context: Context) {

        setSyncInterval(
            context,
            DEFAULT_INTERVAL
        )
    }
}
