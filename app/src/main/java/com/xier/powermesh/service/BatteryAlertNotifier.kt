package com.xier.powermesh.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

import androidx.core.content.ContextCompat

import com.xier.powermesh.MainActivity
import com.xier.powermesh.R
import com.xier.powermesh.data.BatteryAlertFormatter
import com.xier.powermesh.data.BatteryAlertRule

object BatteryAlertNotifier {

    const val CHANNEL_ID = "battery_alerts"

    private const val NOTIFICATION_ID = 2001

    fun createChannel(context: Context) {

        val localizedContext =
            ContextCompat.getContextForLanguage(context)

        val channel = NotificationChannel(
            CHANNEL_ID,
            localizedContext.getString(
                R.string.battery_alert_channel_name
            ),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {

            description = localizedContext.getString(
                R.string.battery_alert_channel_description
            )

            enableVibration(true)
        }

        val manager = context.getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannel(channel)
    }

    fun notify(
        context: Context,
        rule: BatteryAlertRule,
        batteryLevel: Int,
        deviceName: String,
        deviceType: String
    ): Boolean {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        createChannel(context)

        val manager = context.getSystemService(
            NotificationManager::class.java
        )

        if (!manager.areNotificationsEnabled()) {
            return false
        }

        if (
            manager.getNotificationChannel(CHANNEL_ID)
                ?.importance == NotificationManager.IMPORTANCE_NONE
        ) {
            return false
        }

        val localizedContext =
            ContextCompat.getContextForLanguage(context)

        val triggeredAt = System.currentTimeMillis()

        val titleTemplate =
            rule.notificationTitle.ifBlank {

                localizedContext.getString(
                    R.string.battery_alert_default_title
                )
            }

        val messageTemplate =
            rule.notificationMessage.ifBlank {

                localizedContext.getString(
                    R.string.battery_alert_default_message
                )
            }

        val title = BatteryAlertFormatter.format(
            template = titleTemplate,
            rule = rule,
            batteryLevel = batteryLevel,
            deviceName = deviceName,
            deviceType = deviceType,
            triggeredAt = triggeredAt
        )

        val message = BatteryAlertFormatter.format(
            template = messageTemplate,
            rule = rule,
            batteryLevel = batteryLevel,
            deviceName = deviceName,
            deviceType = deviceType,
            triggeredAt = triggeredAt
        )

        val openIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            2001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = Notification.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(
                android.R.drawable.ic_dialog_alert
            )
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                Notification.BigTextStyle()
                    .bigText(message)
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_STATUS)
            .setWhen(triggeredAt)
            .setShowWhen(true)
            .build()

        return try {

            manager.notify(
                rule.id,
                NOTIFICATION_ID,
                notification
            )

            true

        } catch (e: SecurityException) {

            false
        }
    }
}