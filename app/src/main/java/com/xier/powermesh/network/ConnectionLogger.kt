package com.xier.powermesh.network

import android.content.Context
import android.os.SystemClock
import android.util.Log
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ConnectionLogger {
    private const val MAX_LOGS = 500
    private const val TAG = "ConnectionLogger"
    private var nextId = 0L
    private var storage: ConnectionLogStorage? = null
    private val writer = Executors.newSingleThreadExecutor()
    private val _logs = MutableStateFlow<List<ConnectionLog>>(emptyList())
    val logs = _logs.asStateFlow()

    @Synchronized
    fun initialize(context: Context) {
        if (storage != null) return
        val store = ConnectionLogStorage(context.applicationContext)
        storage = store
        // Restore before accepting new records, preserving ID and display order.
        try {
            val restored = store.load(MAX_LOGS)
            nextId = restored.maxOfOrNull { it.id } ?: 0L
            _logs.value = restored
        } catch (e: Exception) {
            Log.e(TAG, "Cannot restore connection logs", e)
        }
    }

    fun start(): Long = SystemClock.elapsedRealtime()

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
            error != null -> ConnectionLogLevel.ERROR
            statusCode != null && statusCode >= 500 -> ConnectionLogLevel.ERROR
            warning != null -> ConnectionLogLevel.WARN
            statusCode != null && statusCode !in 200..299 -> ConnectionLogLevel.WARN
            else -> ConnectionLogLevel.INFO
        }
        val message = when {
            error != null -> error.javaClass.simpleName
            warning != null -> warning
            statusCode != null -> "HTTP $statusCode"
            else -> "Completed"
        }
        val entry = ConnectionLog(
            id = ++nextId,
            timestamp = System.currentTimeMillis(),
            level = level,
            operation = operation,
            method = method,
            endpoint = endpoint,
            statusCode = statusCode,
            durationMs = SystemClock.elapsedRealtime() - startedAt,
            message = message
        )
        _logs.value = (listOf(entry) + _logs.value).take(MAX_LOGS)
        storage?.let { store ->
            writer.execute {
                try { store.append(entry) }
                catch (e: Exception) { Log.e(TAG, "Cannot persist connection log", e) }
            }
        }
    }

    @Synchronized
    fun clear() {
        _logs.value = emptyList()
        storage?.let { store ->
            writer.execute {
                try { store.clear() }
                catch (e: Exception) { Log.e(TAG, "Cannot clear persisted logs", e) }
            }
        }
    }
}
