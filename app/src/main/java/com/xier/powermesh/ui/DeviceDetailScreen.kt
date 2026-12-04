package com.xier.powermesh.ui

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xier.powermesh.data.BatteryInfo

@Composable
fun DeviceDetailScreen(
    battery: BatteryInfo,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.back))
            }

            Text(
                text = Build.MODEL,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = stringResource(R.string.this_device),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (battery.level in 0..100) {
                            "${battery.level}%"
                        } else {
                            "--%"
                        },

                        style = MaterialTheme.typography.displayLarge
                    )

                    LinearProgressIndicator(
                        progress = {
                            battery.level.coerceIn(0, 100) / 100f
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )

                    Text(
                        text = when {
                            battery.level !in 0..100 ->
                                stringResource(R.string.unavailable)

                            battery.isCharging ->
                                stringResource(R.string.charging_full)

                            else ->
                                stringResource(R.string.not_charging)
                        }
                    )
                }
            }

            Text(
                text = stringResource(R.string.battery_information),
                style = MaterialTheme.typography.titleLarge
            )

            DetailRow(
                label = stringResource(R.string.voltage),
                value = if (battery.voltage > 0f) {
                    "${battery.voltage} V"
                } else {
                    stringResource(R.string.unavailable)
                }
            )

            DetailRow(
                label = stringResource(R.string.temperature),
                value = if (battery.temperature != 0f) {
                    "${battery.temperature} °C"
                } else {
                    stringResource(R.string.unavailable)
                }
            )

            HorizontalDivider()

            Text(
                text = stringResource(R.string.device_information),
                style = MaterialTheme.typography.titleLarge
            )

            DetailRow(
                label = stringResource(R.string.device_name),
                value = Build.MODEL
            )

            DetailRow(
                label = stringResource(R.string.system),
                value = "Android"
            )

            DetailRow(
                label = stringResource(R.string.android_version),
                value = Build.VERSION.RELEASE
            )

            DetailRow(
                label = stringResource(R.string.api_level),
                value = Build.VERSION.SDK_INT.toString()
            )

            DetailRow(
                label = stringResource(R.string.source),
                value = stringResource(R.string.this_device)
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(16.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(text = value)
    }
}
