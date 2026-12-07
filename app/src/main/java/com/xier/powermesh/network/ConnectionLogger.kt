package com.xier.powermesh.network

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ConnectionLogger {

    private const val MAX_LOGS = 500

    private var nextId = 0L

    private val _logs =
        MutableStateFlow<List<ConnectionLog>>(emptyList())

    val logs = _logs.asStateFlow()

    fun start(): Long =
        SystemClock.elapsedRealtime()

    @Synchronized
    fun record(
        operation: String,
        method: String,
        endpoint: String,
        startedAt: Long,
        statusCode: Int? = null,
        error: Throwable? = null,
        warning: String? = null
    ) {

        val level = when {
            error != null ->
                ConnectionLogLevel.ERROR

            statusCode != null && statusCode >= 500 ->
                ConnectionLogLevel.ERROR

            warning != null ->
                ConnectionLogLevel.WARN

            statusCode != null && statusCode !in 200..299 ->
                ConnectionLogLevel.WARN

            else ->
                ConnectionLogLevel.INFO
        }

        val message = when {
            error != null ->
                error.javaClass.simpleName

            warning != null ->
                warning

            statusCode != null ->
                "HTTP $statusCode"

            else ->
                "Completed"
        }

        val entry = ConnectionLog(
            id = ++nextId,
            timestamp = System.currentTimeMillis(),
            level = level,
            operation = operation,
            method = method,
            endpoint = endpoint,
            statusCode = statusCode,
            durationMs =
                SystemClock.elapsedRealtime() - startedAt,
            message = message
        )

        _logs.value =
            (listOf(entry) + _logs.value)
                .take(MAX_LOGS)
    }

    @Synchronized
    fun clear() {
        _logs.value = emptyList()
    }
}
