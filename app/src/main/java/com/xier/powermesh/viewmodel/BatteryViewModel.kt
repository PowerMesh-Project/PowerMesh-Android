package com.xier.powermesh.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xier.powermesh.data.BatteryInfo
import com.xier.powermesh.data.BatteryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BatteryViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        BatteryRepository(application)

    private val _batteryInfo =
        MutableStateFlow(BatteryInfo())

    val batteryInfo: StateFlow<BatteryInfo> =
        _batteryInfo.asStateFlow()

    init {
        refreshBattery()
        observeBattery()
    }

    fun refreshBattery() {
        _batteryInfo.value =
            repository.getLocalBattery()
    }

    private fun observeBattery() {
        viewModelScope.launch {

            repository.observeLocalBattery().collect { info ->

                _batteryInfo.value = info

            }
        }
    }
}