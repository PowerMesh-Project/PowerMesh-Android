package com.xier.powermesh.network

import com.xier.powermesh.data.ServerSettings

object ApiConfig {

    @Volatile
    var BASE_URL: String =
        ServerSettings.DEFAULT_SERVER_URL
        private set

    fun setBaseUrl(url: String) {

        BASE_URL = url.trim().trimEnd('/')
    }

    val HEALTH_ENDPOINT: String
        get() = "$BASE_URL/api/health"

    val TELEMETRY_ENDPOINT: String
        get() = "$BASE_URL/api/telemetry"

    val DEVICES_ENDPOINT: String
        get() = "$BASE_URL/api/devices"
}