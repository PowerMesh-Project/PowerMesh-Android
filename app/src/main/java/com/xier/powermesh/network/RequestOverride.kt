package com.xier.powermesh.network

import org.json.JSONObject
import org.json.JSONException

object RequestOverride {

    fun isValid(json: String): Boolean {

        return try {

            JSONObject(json)

            true

        } catch (e: JSONException) {

            false
        }
    }
}