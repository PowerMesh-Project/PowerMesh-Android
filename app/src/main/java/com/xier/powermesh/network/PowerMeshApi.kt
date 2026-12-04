package com.xier.powermesh.network

import android.security.NetworkSecurityPolicy
import android.util.Log

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONException

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object PowerMeshApi {

    suspend fun uploadTelemetry(
        telemetry: TelemetryRequest,
        inspect: Boolean = false,
        overrideJson: String? = null
    ): Boolean = withContext(Dispatchers.IO) {

        val originalJson = telemetry.toJson()

        val outgoingJson = if (overrideJson != null) {
            RequestOverride.apply(
                originalJson = originalJson,
                overrideJson = overrideJson
            )
        } else {
            originalJson
        }
        val timestamp = System.currentTimeMillis()

        var statusCode: Int? = null
        var connection: HttpURLConnection? = null

        try {
            val conn = URL(ApiConfig.TELEMETRY_ENDPOINT)
                .openConnection() as HttpURLConnection

            connection = conn

            conn.requestMethod = "POST"
            conn.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.doOutput = true

            conn.outputStream.use {
                it.write(
                    outgoingJson.toByteArray(Charsets.UTF_8)
                )
            }

            val code = conn.responseCode
            statusCode = code
            val success = code in 200..299

            if (inspect) {
                val responseBody = try {
                    val stream = if (success) {
                        conn.inputStream
                    } else {
                        conn.errorStream
                    }

                    stream?.bufferedReader()?.use {
                        it.readText()
                    }
                } catch (e: IOException) {
                    null
                }

                RequestInspector.record(
                    RequestSnapshot(
                        originalRequest = originalJson,
                        outgoingRequest = outgoingJson,
                        responseBody = responseBody,
                        statusCode = code,
                        timestamp = timestamp
                    )
                )

                Log.d(
                    "RequestInspector",
                    "Telemetry HTTP status: $code"
                )
            }

            success

        } catch (e: IOException) {

            if (inspect) {
                RequestInspector.record(
                    RequestSnapshot(
                        originalRequest = originalJson,
                        outgoingRequest = outgoingJson,
                        statusCode = statusCode,
                        timestamp = timestamp,
                        error = e.message
                    )
                )
            }

            throw e

        } finally {
            connection?.disconnect()
        }
    }

    suspend fun getDevices(): List<RemoteDevice> =
        withContext(Dispatchers.IO) {

            val connection =
                URL(ApiConfig.DEVICES_ENDPOINT)
                    .openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                if (connection.responseCode !in 200..299) {

                    throw IOException(
                        "HTTP ${connection.responseCode}"
                    )
                }

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                val jsonArray = JSONArray(response)

                val devices = mutableListOf<RemoteDevice>()

                for (i in 0 until jsonArray.length()) {

                    val item = jsonArray.getJSONObject(i)

                    devices.add(
                        RemoteDevice(
                            deviceId =
                                item.getString("device_id"),

                            deviceName =
                                item.getString("device_name"),

                            deviceType =
                                item.getString("device_type"),

                            batteryLevel =
                                item.getInt("battery_level"),

                            voltage =
                                if (item.isNull("voltage"))
                                    null
                                else
                                    item.getDouble("voltage").toFloat(),

                            temperature =
                                if (item.isNull("temperature"))
                                    null
                                else
                                    item.getDouble("temperature").toFloat(),

                            isCharging =
                                if (item.isNull("is_charging"))
                                    null
                                else
                                    item.getBoolean("is_charging"),

                            lastUpdated =
                                item.getString("last_updated"),

                            displayName =
                                if (item.isNull("display_name")) {
                                    null
                                } else {
                                    item.getString("display_name")
                                }
                        )
                    )
                }

                devices

            } finally {

                connection.disconnect()
            }
        }

    suspend fun checkHealth(): Boolean =
        withContext(Dispatchers.IO) {

            val url = URL(ApiConfig.HEALTH_ENDPOINT)

            Log.d(
                "PowerMeshAPI",
                "Server URL: $url"
            )

            Log.d(
                "PowerMeshAPI",
                "Cleartext permitted: ${
                    NetworkSecurityPolicy.getInstance()
                        .isCleartextTrafficPermitted(url.host)
                }"
            )

            val connection =
                url.openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val responseCode = connection.responseCode

                Log.d(
                    "PowerMeshAPI",
                    "Health HTTP code: $responseCode"
                )

                if (responseCode !in 200..299) {
                    return@withContext false
                }

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                Log.d(
                    "PowerMeshAPI",
                    "Health response: $response"
                )

                val json = JSONObject(response)

                json.optString("status") == "online"

            } catch (e: IOException) {

                Log.e(
                    "PowerMeshAPI",
                    "Health check network error",
                    e
                )

                false

            } catch (e: JSONException) {

                Log.e(
                    "PowerMeshAPI",
                    "Health check JSON error",
                    e
                )

                false

            } finally {

                connection.disconnect()
            }
        }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()
    suspend fun renameDevice(
        deviceId: String,
        displayName: String?
    ): Boolean = withContext(Dispatchers.IO) {

        val json = JSONObject().apply {
            put(
                "display_name",
                displayName ?: JSONObject.NULL
            )
        }

        val requestBody = json.toString()
            .toRequestBody(
                "application/json".toMediaType()
            )

        val request = Request.Builder()
            .url("${ApiConfig.DEVICES_ENDPOINT}/$deviceId")
            .patch(requestBody)
            .build()

        try {

            httpClient.newCall(request)
                .execute()
                .use { response ->

                    Log.d(
                        "PowerMeshAPI",
                        "Rename response: ${response.code}"
                    )

                    response.isSuccessful
                }

        } catch (e: IOException) {

            Log.e(
                "PowerMeshAPI",
                "Rename device failed",
                e
            )

            false
        }
    }

    suspend fun sendCustomRequest(
        json: String
    ): RequestSnapshot = withContext(Dispatchers.IO) {

        val timestamp = System.currentTimeMillis()
        var statusCode: Int? = null
        var connection: HttpURLConnection? = null

        try {
            val conn = URL(ApiConfig.TELEMETRY_ENDPOINT)
                .openConnection() as HttpURLConnection

            connection = conn

            conn.requestMethod = "POST"
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.doOutput = true

            conn.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            conn.outputStream.use {
                it.write(json.toByteArray(Charsets.UTF_8))
            }

            val code = conn.responseCode
            statusCode = code

            val stream = if (code in 200..299) {
                conn.inputStream
            } else {
                conn.errorStream
            }

            val body = stream?.bufferedReader()?.use {
                it.readText()
            }

            RequestSnapshot(
                outgoingRequest = json,
                responseBody = body,
                statusCode = code,
                timestamp = timestamp
            )

        } catch (e: IOException) {

            RequestSnapshot(
                outgoingRequest = json,
                statusCode = statusCode,
                timestamp = timestamp,
                error = e.message ?: e.javaClass.simpleName
            )

        } finally {
            connection?.disconnect()
        }
    }

}