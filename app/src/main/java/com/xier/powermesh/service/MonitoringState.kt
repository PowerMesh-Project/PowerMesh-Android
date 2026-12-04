package com.xier.powermesh.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object MonitoringState {

    private val _isRunning =
        MutableStateFlow(false)

    val isRunning =
        _isRunning.asStateFlow()

    fun setRunning(running: Boolean) {

        _isRunning.value = running
    }
}
