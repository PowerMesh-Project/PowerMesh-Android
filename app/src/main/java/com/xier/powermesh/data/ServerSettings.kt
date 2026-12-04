package com.xier.powermesh.data

import android.content.Context

class ServerSettings(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "powermesh_server",
            Context.MODE_PRIVATE
        )

    fun getServerUrl(): String {

        return preferences.getString(
            "server_url",
            DEFAULT_SERVER_URL
        ) ?: DEFAULT_SERVER_URL
    }

    fun setServerUrl(url: String) {

        preferences.edit()
            .putString("server_url", url.trim().trimEnd('/'))
            .apply()
    }

    companion object {

        const val DEFAULT_SERVER_URL =
            "http://127.0.0.1:8000"
    }
}