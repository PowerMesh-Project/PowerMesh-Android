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

    fun apply(
        originalJson: String,
        overrideJson: String
    ): String {

        val original = JSONObject(originalJson)
        val overrides = JSONObject(overrideJson)

        val keys = overrides.keys()

        while (keys.hasNext()) {
            val key = keys.next()

            original.put(
                key,
                overrides.get(key)
            )
        }

        return original.toString()
    }
}
