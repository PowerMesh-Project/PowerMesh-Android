package com.xier.powermesh.ui.components

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.DeviceInfo
import com.xier.powermesh.data.DeviceStatus
import com.xier.powermesh.data.getStatus

import kotlinx.coroutines.delay

import com.xier.powermesh.data.DeviceStatusSettings

@Composable
fun DeviceStatusIndicator(
    device: DeviceInfo,
    showLastSeen: Boolean = true
) {

    var now by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(device.id, device.lastUpdated) {

        while (true) {

            now = System.currentTimeMillis()

            delay(5_000L)
        }
    }

    val rules by
    DeviceStatusSettings.rules.collectAsState()
    val status = device.getStatus(now, rules)

    val statusColor = when (status) {

        DeviceStatus.LOCAL ->
            MaterialTheme.colorScheme.primary

        DeviceStatus.ONLINE ->
            Color(rules.onlineColor)

        DeviceStatus.IDLE ->
            Color(rules.idleColor)

        DeviceStatus.OFFLINE ->
            Color(rules.offlineColor)
    }

    val statusText = when (status) {

        DeviceStatus.LOCAL -> stringResource(R.string.local)

        DeviceStatus.ONLINE -> stringResource(R.string.online)

        DeviceStatus.IDLE -> stringResource(R.string.idle)

        DeviceStatus.OFFLINE -> stringResource(R.string.offline)
    }

    Column(
        verticalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(6.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = statusColor,
                        shape = CircleShape
                    )
            )

            Text(
                text = statusText,
                color = statusColor,
                style = MaterialTheme.typography.labelMedium
            )
        }

        if (showLastSeen && !device.isLocal) {

            Text(
                text = stringResource(R.string.last_seen_format, localizedLastSeen(device, now)),

                style = MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
private fun localizedLastSeen(
    device: DeviceInfo,
    now: Long
): String {

    if (device.isLocal) {
        return stringResource(R.string.this_device)
    }

    val seconds =
        ((now - device.lastUpdated) / 1000L)
            .coerceAtLeast(0L)

    return when {

        seconds < 10 ->
            stringResource(R.string.just_now)

        seconds < 60 ->
            stringResource(
                R.string.seconds_ago,
                seconds
            )

        seconds < 3600 ->
            stringResource(
                R.string.minutes_ago,
                seconds / 60
            )

        seconds < 86400 ->
            stringResource(
                R.string.hours_ago,
                seconds / 3600
            )

        else ->
            stringResource(
                R.string.days_ago,
                seconds / 86400
            )
    }
}
