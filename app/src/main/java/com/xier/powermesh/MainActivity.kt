package com.xier.powermesh

import android.os.Bundle
import com.xier.powermesh.data.BatteryAlertSettings
import com.xier.powermesh.ui.BatteryAlertsScreen
import com.xier.powermesh.ui.BatteryAlertEditorScreen

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.xier.powermesh.ui.AppScreen
import com.xier.powermesh.ui.DeviceListScreen
import com.xier.powermesh.ui.DeviceDetailScreen
import com.xier.powermesh.ui.SettingsScreen
import com.xier.powermesh.ui.DeveloperToolsScreen
import com.xier.powermesh.ui.RequestEditorScreen
import com.xier.powermesh.viewmodel.BatteryViewModel

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast

import androidx.activity.result.contract.ActivityResultContracts
import com.xier.powermesh.service.BatteryMonitorService
import com.xier.powermesh.service.MonitoringState
import com.xier.powermesh.ui.BackgroundMonitoringScreen
import com.xier.powermesh.data.MonitoringSettings
import com.xier.powermesh.data.DeviceStatusSettings
import com.xier.powermesh.ui.AboutScreen
import com.xier.powermesh.ui.ConnectionLogsScreen

import com.xier.powermesh.data.BatteryAlertEngine

import com.xier.powermesh.data.BatteryAlertMonitor

class MainActivity : AppCompatActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MonitoringSettings.initialize(applicationContext)
        DeviceStatusSettings.initialize(applicationContext)
        BatteryAlertSettings.initialize(applicationContext)

        setContent {

            // Device State
            val devices by viewModel.devices.collectAsState()

            // Server State
            val serverStatus by viewModel.serverStatus.collectAsState()
            val serverUrl by viewModel.serverUrl.collectAsState()
            val settingsMessage by viewModel.settingsMessage.collectAsState()

            // Synchronization State
            val lastSync by viewModel.lastSync.collectAsState()
            val isSyncing by viewModel.isSyncing.collectAsState()
            val isMonitoring by
            MonitoringState.isRunning.collectAsState()

            // Rename State
            val isRenaming by viewModel.isRenaming.collectAsState()
            val renameMessage by viewModel.renameMessage.collectAsState()

            // Navigation State
            var currentScreen by rememberSaveable {
                mutableStateOf(AppScreen.DEVICES)
            }

            var selectedDeviceId by rememberSaveable {
                mutableStateOf<String?>(null)
            }

            var selectedAlertId by rememberSaveable {
                mutableStateOf<String?>(null)
            }

            val selectedDevice = devices.find {
                it.id == selectedDeviceId
            }

            val returnToDevices: () -> Unit = {
                currentScreen = AppScreen.DEVICES
                selectedDeviceId = null
            }

            // Android Back Gesture
            BackHandler(
                enabled =
                    currentScreen == AppScreen.DEVICE_DETAIL ||
                            currentScreen == AppScreen.BACKGROUND_MONITORING ||
                            currentScreen == AppScreen.DEVELOPER_TOOLS ||
                            currentScreen == AppScreen.REQUEST_EDITOR ||
                            currentScreen == AppScreen.CONNECTION_LOGS ||
                            currentScreen == AppScreen.BATTERY_ALERTS ||
                            currentScreen == AppScreen.BATTERY_ALERT_EDITOR ||
                            currentScreen == AppScreen.ABOUT,

                onBack = {
                    when (currentScreen) {

                        AppScreen.DEVICE_DETAIL -> {
                            returnToDevices()
                        }

                        AppScreen.BACKGROUND_MONITORING -> {
                            currentScreen = AppScreen.SETTINGS
                        }

                        AppScreen.DEVELOPER_TOOLS -> {
                            currentScreen = AppScreen.SETTINGS
                        }

                        AppScreen.CONNECTION_LOGS -> {
                            currentScreen = AppScreen.DEVELOPER_TOOLS
                        }

                        AppScreen.REQUEST_EDITOR -> {
                            currentScreen = AppScreen.DEVELOPER_TOOLS
                        }

                        AppScreen.BATTERY_ALERTS -> {
                            currentScreen = AppScreen.SETTINGS
                        }

                        AppScreen.BATTERY_ALERT_EDITOR -> {
                            currentScreen = AppScreen.BATTERY_ALERTS
                        }

                        AppScreen.ABOUT -> {
                            currentScreen = AppScreen.SETTINGS
                        }

                        else -> Unit
                    }
                }
            )

            MaterialTheme {

                Scaffold(

                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(

                                selected =
                                    currentScreen == AppScreen.DEVICES ||
                                            currentScreen == AppScreen.DEVICE_DETAIL,

                                onClick = returnToDevices,

                                icon = {
                                    Text("D")
                                },

                                label = {
                                    Text(
                                        stringResource(R.string.devices)
                                    )
                                }
                            )

                            NavigationBarItem(

                                selected =
                                    currentScreen == AppScreen.SETTINGS ||
                                            currentScreen == AppScreen.BACKGROUND_MONITORING ||
                            currentScreen == AppScreen.DEVELOPER_TOOLS ||
                            currentScreen == AppScreen.REQUEST_EDITOR ||
                            currentScreen == AppScreen.CONNECTION_LOGS ||
                            currentScreen == AppScreen.BATTERY_ALERTS ||
                            currentScreen == AppScreen.BATTERY_ALERT_EDITOR ||
                                            currentScreen == AppScreen.ABOUT,

                                onClick = {
                                    currentScreen = AppScreen.SETTINGS
                                    selectedDeviceId = null
                                },

                                icon = {
                                    Text("S")
                                },

                                label = {
                                    Text(
                                        stringResource(R.string.settings)
                                    )
                                }
                            )
                        }
                    }

                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {

                        when (currentScreen) {

                            // Device List
                            AppScreen.DEVICES -> {

                                DeviceListScreen(
                                    devices = devices,

                                    onDeviceClick = { deviceId ->

                                        selectedDeviceId = deviceId
                                        currentScreen =
                                            AppScreen.DEVICE_DETAIL
                                    }
                                )
                            }

                            // Device Details
                            AppScreen.DEVICE_DETAIL -> {

                                val device = selectedDevice

                                if (device != null) {

                                    DeviceDetailScreen(
                                        device = device,
                                        onBack = returnToDevices,
                                        isRenaming = isRenaming,
                                        renameMessage = renameMessage,

                                        onRename = { displayName ->
                                            viewModel.renameDevice(
                                                deviceId = device.id,
                                                displayName = displayName
                                            )
                                        },

                                        onClearRenameMessage = {
                                            viewModel.clearRenameMessage()
                                        }
                                    )

                                } else {

                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {

                                        Text(stringResource(R.string.device_unavailable))

                                        TextButton(
                                            onClick = returnToDevices
                                        ) {
                                            Text(stringResource(R.string.back_to_devices))
                                        }
                                    }
                                }
                            }

                            // Server Settings
                            AppScreen.SETTINGS -> {

                                SettingsScreen(
                                    serverUrl = serverUrl,
                                    serverStatus = serverStatus,
                                    settingsMessage = settingsMessage,
                                    lastSync = lastSync,
                                    isSyncing = isSyncing,
                                    isMonitoring = isMonitoring,
                                    onBatteryAlertsChanged = { enabled ->
                                        setBatteryAlerts(enabled)
                                    },

                                    onMonitoringChanged = { enabled ->

                                        setBackgroundMonitoring(enabled)
                                    },

                                    onSave = { url ->

                                        viewModel.saveServerUrl(url)
                                    },

                                    onSync = {

                                        viewModel.syncNow()
                                    },

                                    onOpenBatteryAlerts = {
                                        currentScreen = AppScreen.BATTERY_ALERTS
                                    },

                                    onOpenAbout = {
                                        currentScreen = AppScreen.ABOUT
                                    },

                                    onOpenDeveloperTools = {
                                        currentScreen = AppScreen.DEVELOPER_TOOLS
                                    },

                                    onOpenMonitoringSettings = {

                                        currentScreen =
                                            AppScreen.BACKGROUND_MONITORING
                                    }
                                )
                            }


                            AppScreen.BATTERY_ALERTS -> {
                                BatteryAlertsScreen(
                                    serverUrl = serverUrl,
                                    onBack = {
                                        currentScreen = AppScreen.SETTINGS
                                    },
                                    onAdd = {
                                        selectedAlertId = null
                                        currentScreen = AppScreen.BATTERY_ALERT_EDITOR
                                    },
                                    onEdit = { ruleId ->
                                        selectedAlertId = ruleId
                                        currentScreen = AppScreen.BATTERY_ALERT_EDITOR
                                    }
                                )
                            }

                            AppScreen.BATTERY_ALERT_EDITOR -> {
                                BatteryAlertEditorScreen(
                                    devices = devices,
                                    serverUrl = serverUrl,
                                    ruleId = selectedAlertId,
                                    onBack = {
                                        currentScreen = AppScreen.BATTERY_ALERTS
                                    }
                                )
                            }


                            AppScreen.ABOUT -> {
                                AboutScreen(
                                    onBack = {
                                        currentScreen = AppScreen.SETTINGS
                                    }
                                )
                            }

                            AppScreen.DEVELOPER_TOOLS -> {
                                DeveloperToolsScreen(
                                    onBack = {
                                        currentScreen = AppScreen.SETTINGS
                                    },
                                    onOpenRequestEditor = {
                                        currentScreen = AppScreen.REQUEST_EDITOR
                                    },
                                    onOpenConnectionLogs = {
                                        currentScreen = AppScreen.CONNECTION_LOGS
                                    }
                                )
                            }

                            AppScreen.CONNECTION_LOGS -> {
                                ConnectionLogsScreen(onBack = {
                                    currentScreen = AppScreen.DEVELOPER_TOOLS
                                })
                            }

                            AppScreen.REQUEST_EDITOR -> {
                                RequestEditorScreen(
                                    onBack = {
                                        currentScreen = AppScreen.DEVELOPER_TOOLS
                                    }
                                )
                            }

                            AppScreen.BACKGROUND_MONITORING -> {

                                BackgroundMonitoringScreen(
                                    isMonitoring = isMonitoring,

                                    onMonitoringChanged = { enabled ->

                                        setBackgroundMonitoring(enabled)
                                    },

                                    onBack = {

                                        currentScreen = AppScreen.SETTINGS
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                startBatteryMonitoring()
            } else {
                notificationPermissionDenied()
            }
        }

    private fun startBatteryMonitoring() {

        val intent = Intent(
            this,
            BatteryMonitorService::class.java
        ).apply {

            action = BatteryMonitorService.ACTION_START
        }

        try {

            startForegroundService(intent)

        } catch (e: IllegalStateException) {

            Toast.makeText(
                this,
                getString(R.string.message_monitoring_start_failed),
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: SecurityException) {

            Toast.makeText(
                this,
                getString(R.string.message_monitoring_permission_denied),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun stopBatteryMonitoring() {

        stopService(
            Intent(
                this,
                BatteryMonitorService::class.java
            )
        )
    }

    private fun setBackgroundMonitoring(enabled: Boolean) {

        if (!enabled) {

            stopBatteryMonitoring()

            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            startBatteryMonitoring()
        }
    }
    private val batteryAlertPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                setBatteryAlerts(true)
            } else {
                setBatteryAlerts(false)
                notificationPermissionDenied()
            }
        }

    private fun setBatteryAlerts(enabled: Boolean) {

        if (!enabled) {

            BatteryAlertSettings.setEnabled(this, false)

            BatteryAlertEngine.resetAllStates(this)

            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            batteryAlertPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
            return
        }

        com.xier.powermesh.service.BatteryAlertNotifier.createChannel(this)

        val manager = getSystemService(
            android.app.NotificationManager::class.java
        )

        val channel = manager.getNotificationChannel(
            com.xier.powermesh.service.BatteryAlertNotifier.CHANNEL_ID
        )

        if (
            !manager.areNotificationsEnabled() ||
            channel?.importance ==
            android.app.NotificationManager.IMPORTANCE_NONE
        ) {
            BatteryAlertSettings.setEnabled(this, false)

            Toast.makeText(
                this,
                getString(R.string.message_notification_permission),
                Toast.LENGTH_SHORT
            ).show()

            startActivity(
                Intent(
                    android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
                ).putExtra(
                    android.provider.Settings.EXTRA_APP_PACKAGE,
                    packageName
                )
            )

            return
        }

        BatteryAlertSettings.setEnabled(this, true)

        val serverUrl = viewModel.serverUrl.value

        viewModel.devices.value.forEach { device ->

            BatteryAlertMonitor.process(
                context = applicationContext,
                device = device,
                serverUrl = serverUrl
            )
        }
    }
    private fun openNotificationSettings() {
        startActivity(
            Intent(
                android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).putExtra(
                android.provider.Settings.EXTRA_APP_PACKAGE,
                packageName
            )
        )
    }

    private fun notificationPermissionDenied() {
        Toast.makeText(
            this,
            getString(R.string.message_notification_permission),
            Toast.LENGTH_SHORT
        ).show()

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED &&
            !shouldShowRequestPermissionRationale(
                Manifest.permission.POST_NOTIFICATIONS
            )
        ) {
            openNotificationSettings()
        }
    }
    override fun onResume() {
        super.onResume()

        if (!BatteryAlertSettings.enabled.value) {
            return
        }

        val manager = getSystemService(
            android.app.NotificationManager::class.java
        )

        val channel = manager.getNotificationChannel(
            com.xier.powermesh.service.BatteryAlertNotifier.CHANNEL_ID
        )

        val permissionDenied =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED

        if (
            permissionDenied ||
            !manager.areNotificationsEnabled() ||
            channel?.importance ==
            android.app.NotificationManager.IMPORTANCE_NONE
        ) {
            setBatteryAlerts(false)
        }
    }
}
