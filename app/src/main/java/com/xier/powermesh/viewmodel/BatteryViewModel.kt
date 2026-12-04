package com.xier.powermesh.viewmodel

import com.xier.powermesh.ui.UiText

import com.xier.powermesh.R

import android.app.Application
import android.os.Build
import android.util.Log

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.xier.powermesh.data.BatteryInfo
import com.xier.powermesh.data.BatteryRepository
import com.xier.powermesh.data.DeviceInfo
import com.xier.powermesh.data.DeviceType
import com.xier.powermesh.data.ServerStatus
import com.xier.powermesh.network.ServerUrlValidator

import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import java.io.IOException
import java.time.format.DateTimeParseException
import org.json.JSONException

import com.xier.powermesh.service.MonitoringState

class BatteryViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        BatteryRepository(application)

    private val _batteryInfo =
        MutableStateFlow(BatteryInfo())

    val batteryInfo: StateFlow<BatteryInfo> =
        _batteryInfo.asStateFlow()

    private val _devices =
        MutableStateFlow<List<DeviceInfo>>(emptyList())

    val devices: StateFlow<List<DeviceInfo>> =
        _devices.asStateFlow()

    private val _serverStatus =
        MutableStateFlow(ServerStatus.UNKNOWN)

    val serverStatus: StateFlow<ServerStatus> =
        _serverStatus.asStateFlow()

    private val _serverUrl =
        MutableStateFlow(repository.getServerUrl())

    val serverUrl: StateFlow<String> =
        _serverUrl.asStateFlow()

    private val _settingsMessage =
        MutableStateFlow<UiText?>(null)

    val settingsMessage: StateFlow<UiText?> =
        _settingsMessage.asStateFlow()

    private var syncJob: Job? = null

    private var settingsJob: Job? = null

    private val _lastSync =
        MutableStateFlow<Long?>(null)

    val lastSync: StateFlow<Long?> =
        _lastSync.asStateFlow()

    private val _isSyncing =
        MutableStateFlow(false)

    val isSyncing: StateFlow<Boolean> =
        _isSyncing.asStateFlow()

    init {
        refreshBattery()
        observeBattery()
        startAutoSync()
    }

    fun refreshBattery() {

        updateLocalDevice(
            repository.getLocalBattery()
        )
    }

    private fun observeBattery() {

        viewModelScope.launch {

            repository.observeLocalBattery().collect { info ->
                updateLocalDevice(info)
            }
        }
    }

    private suspend fun syncDevices() {

        if (_isSyncing.value) {
            return
        }

        _isSyncing.value = true

        try {

            if (checkServerHealth()) {

                val backgroundRunning =
                    MonitoringState.isRunning.value

                val uploadSuccess =
                    if (backgroundRunning) {
                        true
                    } else {
                        uploadBattery()
                    }

                val downloadSuccess =
                    downloadDevices()

                if (uploadSuccess && downloadSuccess) {

                    _lastSync.value =
                        System.currentTimeMillis()

                    Log.d(
                        "PowerMeshAPI",
                        if (backgroundRunning) {
                            "Device list synchronized"
                        } else {
                            "Full synchronization successful"
                        }
                    )
                }
            }

        } finally {

            _isSyncing.value = false
        }
    }

    private fun updateLocalDevice(info: BatteryInfo) {

        _batteryInfo.value = info

        _devices.update { currentDevices ->

            val existingDevice = currentDevices.find {
                it.id == repository.localDeviceId
            }

            val localDevice = DeviceInfo(
                id = repository.localDeviceId,
                name = existingDevice?.name ?: Build.MODEL,
                type = DeviceType.ANDROID,
                battery = info,
                isLocal = true
            )

            listOf(localDevice) +
                    currentDevices.filterNot {
                        it.id == localDevice.id
                    }
        }
    }

    private suspend fun uploadBattery(): Boolean {

        return try {

            val success =
                repository.uploadLocalBattery()

            Log.d(
                "PowerMeshAPI",
                "Battery sync successful: $success"
            )

            success

        } catch (e: IOException) {

            Log.e("PowerMeshAPI", "Upload error", e)

            false
        }
    }

    private suspend fun downloadDevices(): Boolean {

        return try {

            val remoteDevices =
                repository.getRemoteDevices()

            _devices.update { currentDevices ->

                val serverLocalDevice = remoteDevices.find {
                    it.id == repository.localDeviceId
                }

                val localDevices = currentDevices
                    .filter { it.isLocal }
                    .map { localDevice ->

                        localDevice.copy(
                            name = serverLocalDevice?.name
                                ?: localDevice.name
                        )
                    }

                localDevices + remoteDevices.filterNot {
                    it.id == repository.localDeviceId
                }
            }

            Log.d(
                "PowerMeshAPI",
                "Remote devices: ${remoteDevices.size}"
            )

            true

        } catch (e: IOException) {

            Log.e("PowerMeshAPI", "Download error", e)

            false

        } catch (e: JSONException) {

            Log.e("PowerMeshAPI", "JSON parsing error", e)

            false

        } catch (e: DateTimeParseException) {

            Log.e("PowerMeshAPI", "Timestamp error", e)

            false
        }
    }

    private suspend fun checkServerHealth(): Boolean {

        _serverStatus.value = ServerStatus.CONNECTING

        val online = repository.checkServerHealth()

        _serverStatus.value = if (online) {

            ServerStatus.ONLINE

        } else {

            ServerStatus.OFFLINE
        }

        Log.d(
            "PowerMeshAPI",
            "Server status: ${_serverStatus.value}"
        )

        return online
    }

    private fun startAutoSync() {

        syncJob = viewModelScope.launch {

            while (isActive) {

                syncDevices()

                delay(30_000)
            }
        }
    }

    fun syncNow() {

        if (_isSyncing.value ||
            _isRenaming.value ||
            settingsJob?.isActive == true) {
            return
        }

        syncJob?.cancel()

        startAutoSync()
    }

    fun saveServerUrl(url: String) {
        if (_isRenaming.value) {
            _settingsMessage.value =
                UiText(R.string.message_wait_for_rename)

            return
        }
        val normalizedUrl =
            url.trim().trimEnd('/')

        if (!ServerUrlValidator.isValid(normalizedUrl)) {

            _settingsMessage.value =
                UiText(R.string.message_invalid_server, isError = true)

            return
        }

        if (settingsJob?.isActive == true) {
            return
        }

        settingsJob = viewModelScope.launch {

            // 停止舊伺服器的同步工作
            syncJob?.cancelAndJoin()

            repository.setServerUrl(normalizedUrl)

            _serverUrl.value =
                repository.getServerUrl()

            _settingsMessage.value =
                UiText(R.string.message_settings_saved)

            _serverStatus.value =
                ServerStatus.UNKNOWN

            // 清除舊伺服器的遠端裝置資料
            _devices.update { currentDevices ->

                currentDevices
                    .filter { it.isLocal }
                    .map {
                        it.copy(name = Build.MODEL)
                    }
            }

            _lastSync.value = null

            // 使用新網址重新開始同步
            startAutoSync()
        }
    }

    fun clearRenameMessage() {
        _renameMessage.value = null
    }

    private val _isRenaming = MutableStateFlow(false)

    val isRenaming: StateFlow<Boolean> =
        _isRenaming.asStateFlow()

    private val _renameMessage = MutableStateFlow<UiText?>(null)

    val renameMessage: StateFlow<UiText?> =
        _renameMessage.asStateFlow()

    fun renameDevice(
        deviceId: String,
        displayName: String?
    ) {
        if (_isRenaming.value ||
            settingsJob?.isActive == true) {
            return
        }

        val normalizedName = displayName?.trim()

        if (normalizedName != null &&
            (normalizedName.isBlank() ||
                    normalizedName.length > 64)) {

            _renameMessage.value =
                UiText(R.string.message_invalid_device_name, isError = true)

            return
        }

        _isRenaming.value = true
        _renameMessage.value = null

        viewModelScope.launch {

            try {

                syncJob?.cancelAndJoin()

                val success = repository.renameDevice(
                    deviceId = deviceId,
                    displayName = normalizedName
                )

                if (success) {

                    val refreshed = downloadDevices()

                    _renameMessage.value = if (refreshed) {
                        UiText(R.string.message_device_renamed)
                    } else {
                        UiText(R.string.message_rename_pending)
                    }

                } else {

                    _renameMessage.value =
                        UiText(R.string.message_rename_failed, isError = true)
                }

            } finally {

                _isRenaming.value = false

                startAutoSync()
            }
        }
    }

}