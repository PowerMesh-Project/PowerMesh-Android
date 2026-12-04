package com.xier.powermesh.data

import android.content.Context
import java.util.UUID

class WatchIdentity(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "powermesh_watch",
            Context.MODE_PRIVATE
        )

    fun getDeviceId(): String {

        val existingId =
            preferences.getString("device_id", null)

        if (existingId != null) {
            return existingId
        }

        val newId = UUID.randomUUID().toString()

        preferences.edit()
            .putString("device_id", newId)
            .apply()

        return newId
    }
}