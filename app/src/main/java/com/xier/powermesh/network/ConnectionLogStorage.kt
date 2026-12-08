package com.xier.powermesh.network

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.IOException

internal class ConnectionLogStorage(context: Context) {
    private val directory = File(context.filesDir, "logs")
    private val active = File(directory, "powermesh.log")
    private val maxBytes = 1024L * 1024
    private fun archive(index: Int) = File(directory, "powermesh.log.$index")

    fun append(entry: ConnectionLog) {
        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IOException("Cannot create log directory")
        }
        val line = JSONObject().apply {
            put("id", entry.id)
            put("timestamp", entry.timestamp)
            put("level", entry.level.name)
            put("operation", entry.operation)
            put("method", entry.method)
            put("endpoint", entry.endpoint)
            put("statusCode", entry.statusCode ?: JSONObject.NULL)
            put("durationMs", entry.durationMs ?: JSONObject.NULL)
            put("message", entry.message)
        }.toString() + "\n"
        val bytes = line.toByteArray(Charsets.UTF_8)
        if (bytes.size > maxBytes) throw IOException("Log entry too large")
        if (active.length() + bytes.size > maxBytes) rotate()
        active.appendBytes(bytes)
    }

    private fun rotate() {
        val oldest = archive(3)
        if (oldest.exists() && !oldest.delete()) throw IOException("Cannot delete old log")
        for (i in 2 downTo 1) {
            val source = archive(i)
            if (source.exists() && !source.renameTo(archive(i + 1))) {
                throw IOException("Cannot rotate log")
            }
        }
        if (active.exists() && !active.renameTo(archive(1))) {
            throw IOException("Cannot rotate active log")
        }
    }

    fun load(limit: Int): List<ConnectionLog> {
        val entries = java.util.ArrayDeque<ConnectionLog>()
        for (file in listOf(archive(3), archive(2), archive(1), active)) {
            if (!file.isFile) continue
            file.useLines(Charsets.UTF_8) { lines ->
                lines.forEach { line ->
                    val entry = try {
                        val json = JSONObject(line)
                        ConnectionLog(
                            id = json.getLong("id"),
                            timestamp = json.getLong("timestamp"),
                            level = ConnectionLogLevel.valueOf(json.getString("level")),
                            operation = json.getString("operation"),
                            method = json.getString("method"),
                            endpoint = json.getString("endpoint"),
                            statusCode = if (json.isNull("statusCode")) null else json.getInt("statusCode"),
                            durationMs = if (json.isNull("durationMs")) null else json.getLong("durationMs"),
                            message = json.getString("message")
                        )
                    } catch (_: Exception) { null }
                    if (entry != null) {
                        entries.addLast(entry)
                        if (entries.size > limit) entries.removeFirst()
                    }
                }
            }
        }
        return entries.toList().asReversed()
    }

    fun clear() {
        for (file in listOf(active, archive(1), archive(2), archive(3))) {
            if (file.exists() && !file.delete()) throw IOException("Cannot clear ${file.name}")
        }
    }
}
