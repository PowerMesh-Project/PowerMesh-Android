package com.xier.powermesh.data

import android.content.Context

class DashboardSettings(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "dashboard_settings",
            Context.MODE_PRIVATE
        )

    fun getCardSize(deviceId: String): CardSize {

        val savedSize = preferences.getString(
            "card_size_$deviceId",
            CardSize.LARGE.name
        )

        return CardSize.entries.firstOrNull {
            it.name == savedSize
        } ?: CardSize.LARGE
    }

    fun setCardSize(
        deviceId: String,
        size: CardSize
    ) {

        preferences.edit()
            .putString(
                "card_size_$deviceId",
                size.name
            )
            .apply()
    }
}
