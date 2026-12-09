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
        inspect: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        val logEndpoint = runCatching { URL(ApiConfig.TELEMETRY_ENDPOINT).path }.getOrDefault("/api/telemetry")
        val logStart = ConnectionLogger.start()
        var logCode: Int? = null
        var logError: Throwable? = null
        var logWarning: String? = null
        try {


        val originalJson = telemetry.toJson()

        val outgoingJson = originalJson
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
            logCode = code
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
                    logError = e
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
            logError = e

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
    
        } catch (e: kotlinx.coroutines.CancellationException) {
            logWarning = "Cancelled"
            throw e
        } catch (e: Exception) {
            logError = e
            throw e
        } finally {
            ConnectionLogger.record("Telemetry upload", "POST", logEndpoint, logStart, logCode, logError, logWarning)
        }
    }

    suspend fun getDevices(): List<RemoteDevice> =
        withContext(Dispatchers.IO) {
        val logEndpoint = runCatching { URL(ApiConfig.DEVICES_ENDPOINT).path }.getOrDefault("/api/devices")
        val logStart = ConnectionLogger.start()
        var logCode: Int? = null
        var logError: Throwable? = null
        var logWarning: String? = null
        try {


            val connection =
                URL(ApiConfig.DEVICES_ENDPOINT)
                    .openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                logCode = connection.responseCode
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
        
        } catch (e: kotlinx.coroutines.CancellationException) {
            logWarning = "Cancelled"
            throw e
        } catch (e: Exception) {
            logError = e
            throw e
        } finally {
            ConnectionLogger.record("Fetch devices", "GET", logEndpoint, logStart, logCode, logError, logWarning)
        }
    }

    suspend fun checkHealth(): Boolean =
        withContext(Dispatchers.IO) {
        val logEndpoint = runCatching { URL(ApiConfig.HEALTH_ENDPOINT).path }.getOrDefault("/api/health")
        val logStart = ConnectionLogger.start()
        var logCode: Int? = null
        var logError: Throwable? = null
        var logWarning: String? = null
        try {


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
                logCode = responseCode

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

                (json.optString("status") == "online").also { if (!it) logWarning = "Server status is not online" }

            } catch (e: IOException) {
                logError = e

                Log.e(
                    "PowerMeshAPI",
                    "Health check network error",
                    e
                )

                false

            } catch (e: JSONException) {
                logError = e

                Log.e(
                    "PowerMeshAPI",
                    "Health check JSON error",
                    e
                )

                false

            } finally {

                connection.disconnect()
            }
        
        } catch (e: kotlinx.coroutines.CancellationException) {
            logWarning = "Cancelled"
            throw e
        } catch (e: Exception) {
            logError = e
            throw e
        } finally {
            ConnectionLogger.record("Health check", "GET", logEndpoint, logStart, logCode, logError, logWarning)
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
        val logEndpoint = runCatching { URL(ApiConfig.DEVICES_ENDPOINT).path }.getOrDefault("/api/devices/{deviceId}") + "/{deviceId}"
        val logStart = ConnectionLogger.start()
        var logCode: Int? = null
        var logError: Throwable? = null
        var logWarning: String? = null
        try {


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
                    logCode = response.code

                    Log.d(
                        "PowerMeshAPI",
                        "Rename response: ${response.code}"
                    )

                    response.isSuccessful
                }

        } catch (e: IOException) {
            logError = e

            Log.e(
                "PowerMeshAPI",
                "Rename device failed",
                e
            )

            false
        }
    
        } catch (e: kotlinx.coroutines.CancellationException) {
            logWarning = "Cancelled"
            throw e
        } catch (e: Exception) {
            logError = e
            throw e
        } finally {
            ConnectionLogger.record("Rename device", "PATCH", logEndpoint, logStart, logCode, logError, logWarning)
        }
    }

    suspend fun sendCustomRequest(
        json: String
    ): RequestSnapshot = withContext(Dispatchers.IO) {
        val logEndpoint = runCatching { URL(ApiConfig.TELEMETRY_ENDPOINT).path }.getOrDefault("/api/telemetry")
        val logStart = ConnectionLogger.start()
        var logCode: Int? = null
        var logError: Throwable? = null
        var logWarning: String? = null
        try {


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
            logCode = code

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
            logError = e

            RequestSnapshot(
                outgoingRequest = json,
                statusCode = statusCode,
                timestamp = timestamp,
                error = e.message ?: e.javaClass.simpleName
            )

        } finally {
            connection?.disconnect()
        }
    
        } catch (e: kotlinx.coroutines.CancellationException) {
            logWarning = "Cancelled"
            throw e
        } catch (e: Exception) {
            logError = e
            throw e
        } finally {
            ConnectionLogger.record("Manual request", "POST", logEndpoint, logStart, logCode, logError, logWarning)
        }
    }

}
