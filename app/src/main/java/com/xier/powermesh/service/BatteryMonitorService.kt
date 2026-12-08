package com.xier.powermesh.service

import android.app.Service
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log

import androidx.core.content.ContextCompat

import com.xier.powermesh.R
import com.xier.powermesh.data.BatteryRepository
import com.xier.powermesh.data.BatteryAlertSettings
import com.xier.powermesh.data.BatteryAlertMonitor
import com.xier.powermesh.data.DeviceInfo
import com.xier.powermesh.data.DeviceType
import com.xier.powermesh.data.MonitoringSettings

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

class BatteryMonitorService : Service() {

    companion object {

        const val ACTION_START =
            "com.xier.powermesh.START_MONITORING"

        const val ACTION_STOP =
            "com.xier.powermesh.STOP_MONITORING"

        private const val TAG = "PowerMeshService"
    }

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private lateinit var repository: BatteryRepository

    private var syncJob: Job? = null

    override fun onCreate() {

        super.onCreate()

        MonitoringSettings.initialize(applicationContext)

        BatteryAlertSettings.initialize(applicationContext)

        BatteryNotification.createChannel(this)

        BatteryAlertNotifier.createChannel(this)

        Log.d(TAG, "Service created")
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == ACTION_STOP) {

            stopSelf()

            return START_NOT_STICKY
        }

        startForeground(
            BatteryNotification.NOTIFICATION_ID,
            BatteryNotification.build(
                this,
                localizedString(
                    R.string.notification_starting
                )
            )
        )

        if (!::repository.isInitialized) {

            repository =
                BatteryRepository(applicationContext)
        }

        MonitoringState.setRunning(true)

        startMonitoring()

        return START_NOT_STICKY
    }

    private fun startMonitoring() {

        if (syncJob?.isActive == true) {
            return
        }

        syncJob = serviceScope.launch {

            Log.d(TAG, "Background monitoring started")

            MonitoringSettings.syncInterval.collectLatest { seconds ->

                val intervalMillis = seconds * 1000L

                Log.d(
                    TAG,
                    "Sync interval updated: ${seconds}s"
                )

                while (isActive) {

                    syncBattery()

                    delay(intervalMillis)
                }
            }
        }
    }

    private suspend fun syncBattery() {

        try {

            val battery = repository.getLocalBattery()
            val serverUrl = repository.getServerUrl()

            // Local battery alerts

            val localDevice = DeviceInfo(
                id = repository.localDeviceId,
                name = Build.MODEL,
                type = DeviceType.ANDROID,
                battery = battery,
                isLocal = true
            )

            BatteryAlertMonitor.process(
                context = applicationContext,
                device = localDevice,
                serverUrl = serverUrl
            )

            // Upload battery telemetry independently

            val success = try {

                repository.uploadLocalBattery()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                currentCoroutineContext().ensureActive()

                Log.e(TAG, "Telemetry upload failed", e)

                false
            }

            currentCoroutineContext().ensureActive()

            // Remote alerts must not depend on upload success

            checkRemoteAlerts()

            currentCoroutineContext().ensureActive()

            // Update foreground notification

            val message = if (success) {

                localizedString(
                    R.string.notification_synced,
                    battery.level
                )

            } else {

                localizedString(
                    R.string.notification_sync_failed,
                    battery.level
                )
            }

            updateNotification(message)

            Log.d(
                TAG,
                "Battery: ${battery.level}% | Sync: $success"
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            currentCoroutineContext().ensureActive()

            Log.e(TAG, "Background sync failed", e)

            updateNotification(
                localizedString(
                    R.string.notification_retrying
                )
            )
        }
    }

    private suspend fun checkRemoteAlerts() {

        if (!BatteryAlertSettings.enabled.value) {
            return
        }

        val serverUrl = repository.getServerUrl()

        val hasRemoteRules =
            BatteryAlertSettings.rules.value.any { rule ->

                rule.enabled &&
                        rule.serverUrl == serverUrl &&
                        rule.deviceId != repository.localDeviceId
            }

        if (!hasRemoteRules) {
            return
        }

        try {

            val devices =
                repository.getRemoteDevices()

            currentCoroutineContext().ensureActive()

            if (serverUrl != repository.getServerUrl()) {
                return
            }

            devices
                .filterNot {
                    it.id == repository.localDeviceId
                }
                .forEach { device ->

                    BatteryAlertMonitor.process(
                        context = applicationContext,
                        device = device,
                        serverUrl = serverUrl
                    )
                }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Remote battery alert check failed",
                e
            )
        }
    }

    private fun updateNotification(
        message: String
    ) {

        val manager =
            getSystemService(
                NotificationManager::class.java
            )

        manager.notify(
            BatteryNotification.NOTIFICATION_ID,

            BatteryNotification.build(
                this,
                message
            )
        )
    }

    private fun localizedString(
        resId: Int,
        vararg args: Any
    ): String {

        val localizedContext =
            ContextCompat.getContextForLanguage(this)

        return localizedContext.getString(
            resId,
            *args
        )
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? {

        return null
    }

    override fun onTimeout(
        startId: Int,
        fgsType: Int
    ) {

        Log.w(TAG, "Foreground service timeout")

        stopSelf()
    }

    override fun onDestroy() {

        serviceScope.cancel()

        MonitoringState.setRunning(false)

        stopForeground(STOP_FOREGROUND_REMOVE)

        Log.d(TAG, "Background monitoring stopped")

        super.onDestroy()
    }
}