package com.xier.powermesh.ui.components

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.DeviceInfo
import com.xier.powermesh.data.CardSize

@Composable
fun DeviceCard(
    device: DeviceInfo,
    onClick: () -> Unit = {},
    size: CardSize = CardSize.LARGE,
    isEditing: Boolean = false,
    onResize: () -> Unit = {}
) {

    val battery = device.battery

    val batteryColor = when {
        battery.level !in 0..100 ->
            MaterialTheme.colorScheme.onSurfaceVariant

        battery.level <= 20 ->
            Color(0xFFE53935)

        battery.level <= 40 ->
            Color(0xFFFF9800)

        else ->
            MaterialTheme.colorScheme.primary
    }

    val batteryText = if (battery.level in 0..100) {
        "${battery.level}%"
    } else {
        "--%"
    }

    Card(
        onClick = onClick,
        enabled = !isEditing,

        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp),

        shape = MaterialTheme.shapes.extraLarge,

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh,

            disabledContainerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh,

            disabledContentColor =
                MaterialTheme.colorScheme.onSurface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            if (size == CardSize.LARGE) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (device.isLocal) {
                                stringResource(R.string.this_device)
                            } else {
                                device.type.name
                            },

                            style =
                                MaterialTheme.typography.bodySmall,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = batteryText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = batteryColor
                    )
                }

            } else {

                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = device.type.name,
                    style = MaterialTheme.typography.bodySmall,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = batteryText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = batteryColor
                )
            }

            LinearProgressIndicator(
                progress = {
                    battery.level.coerceIn(0, 100) / 100f
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),

                color = batteryColor
            )

            DeviceStatusIndicator(
                device = device,
                showLastSeen = true
            )

            Text(
                text = when {
                    battery.level !in 0..100 -> stringResource(R.string.unavailable)
                    battery.isCharging -> stringResource(R.string.charging_full)
                    else -> stringResource(R.string.not_charging)
                },

                style = MaterialTheme.typography.bodySmall,

                color = if (battery.isCharging) {
                    Color(0xFF388E3C)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            if (isEditing && !device.isLocal) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.End,

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = if (size == CardSize.LARGE) {
                            stringResource(R.string.shrink)
                        } else {
                            stringResource(R.string.expand)
                        },

                        modifier = Modifier.weight(1f),

                        style = MaterialTheme.typography.labelSmall,

                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ResizeHandle(
                        size = size,
                        onResize = onResize
                    )
                }
            }
        }
    }
}