package com.xier.powermesh.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RequestSnapshot(
    val originalRequest: String = "",
    val outgoingRequest: String = "",
    val responseBody: String? = null,
    val statusCode: Int? = null,
    val timestamp: Long = 0L,
    val error: String? = null
)

object RequestInspector {

    private val _latestRequest =
        MutableStateFlow(RequestSnapshot())

    val latestRequest =
        _latestRequest.asStateFlow()

    fun record(snapshot: RequestSnapshot) {
        _latestRequest.value = snapshot
    }

    fun clear() {
        _latestRequest.value = RequestSnapshot()
    }

    private val _manualRequest =
        MutableStateFlow(RequestSnapshot())

    val manualRequest =
        _manualRequest.asStateFlow()

    fun recordManual(snapshot: RequestSnapshot) {
        _manualRequest.value = snapshot
    }

    fun clearManual() {
        _manualRequest.value = RequestSnapshot()
    }
}
