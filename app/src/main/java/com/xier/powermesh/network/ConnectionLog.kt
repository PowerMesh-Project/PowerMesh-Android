package com.xier.powermesh.network

enum class ConnectionLogLevel {
    INFO,
    WARN,
    ERROR
}

data class ConnectionLog(
    val id: Long,
    val timestamp: Long,
    val level: ConnectionLogLevel,
    val operation: String,
    val method: String,
    val endpoint: String,
    val statusCode: Int? = null,
    val durationMs: Long? = null,
    val message: String
)
