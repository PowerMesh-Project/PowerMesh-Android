package com.xier.powermesh.service

import com.xier.powermesh.R

import androidx.core.content.ContextCompat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

import com.xier.powermesh.MainActivity

object BatteryNotification {

    const val CHANNEL_ID = "battery_monitoring"

    const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        val localizedContext =
            ContextCompat.getContextForLanguage(context)



        val channel = NotificationChannel(
            CHANNEL_ID,
            localizedContext.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {

            description =
                localizedContext.getString(R.string.notification_channel_description)

            setShowBadge(false)
        }

        val manager =
            context.getSystemService(
                NotificationManager::class.java
            )

        manager.createNotificationChannel(channel)
    }

    fun build(
        context: Context,
        message: String
    ): Notification {
        val localizedContext =
            ContextCompat.getContextForLanguage(context)

        createChannel(context)



        val openIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val openPendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

        val stopIntent = Intent(
            context,
            BatteryMonitorService::class.java
        ).apply {

            action = BatteryMonitorService.ACTION_STOP
        }

        val stopPendingIntent =
            PendingIntent.getService(
                context,
                1,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

        return Notification.Builder(
            context,
            CHANNEL_ID
        )
            .setContentTitle(localizedContext.getString(R.string.app_name))
            .setContentText(message)
            .setSmallIcon(
                android.R.drawable.ic_lock_idle_charging
            )
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                Notification.Action.Builder(
                    null,
                    localizedContext.getString(R.string.notification_stop),
                    stopPendingIntent
                ).build()
            )
            .build()
    }
}
