package com.xier.powermesh.ui

import androidx.compose.ui.platform.LocalConfiguration

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.DeviceInfo

import java.text.DateFormat
import java.util.Date

import com.xier.powermesh.ui.components.DeviceStatusIndicator

@Composable
fun DeviceDetailScreen(
    device: DeviceInfo,
    onBack: () -> Unit,
    isRenaming: Boolean,
    renameMessage: UiText?,
    onRename: (String?) -> Unit,
    onClearRenameMessage: () -> Unit
) {

    val battery = device.battery

    val appLocale =
        LocalConfiguration.current.locales[0]

    var showRenameDialog by rememberSaveable(device.id) {
        mutableStateOf(false)
    }

    var newName by rememberSaveable(device.id) {
        mutableStateOf(device.name)
    }

    val normalizedName = newName.trim()

    val isNameValid =
        normalizedName.isNotEmpty() &&
                normalizedName.length <= 64

    if (showRenameDialog) {

        AlertDialog(

            onDismissRequest = {
                showRenameDialog = false
            },

            title = {
                Text(stringResource(R.string.rename_device))
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = newName,

                        onValueChange = {
                            newName = it
                        },

                        label = {
                            Text(stringResource(R.string.device_name))
                        },

                        singleLine = true,

                        isError = !isNameValid,

                        supportingText = {
                            Text("${normalizedName.length}/64")
                        },

                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(
                        enabled = !isRenaming,

                        onClick = {
                            showRenameDialog = false
                            onRename(null)
                        }
                    ) {
                        Text(stringResource(R.string.reset_device_name))
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled = isNameValid && !isRenaming,

                    onClick = {
                        showRenameDialog = false
                        onRename(normalizedName)
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRenameDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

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
                text = device.name,
                style = MaterialTheme.typography.headlineLarge
            )

            DeviceStatusIndicator(
                device = device,
                showLastSeen = true
            )

            Text(
                text = device.type.name,
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedButton(

                enabled = !isRenaming,

                onClick = {

                    onClearRenameMessage()

                    newName = device.name

                    showRenameDialog = true
                }

            ) {

                Text(
                    if (isRenaming) {
                        stringResource(R.string.saving)
                    } else {
                        stringResource(R.string.rename_device)
                    }
                )
            }

            if (isRenaming) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (renameMessage != null) {

                Text(
                    text = renameMessage.asString(),
                    color = if (renameMessage.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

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

                        style =
                            MaterialTheme.typography.displayLarge
                    )

                    LinearProgressIndicator(

                        progress = {
                            battery.level
                                .coerceIn(0, 100) / 100f
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )

                    Text(
                        text = if (battery.isCharging) {
                            stringResource(R.string.charging_full)
                        } else {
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
                value = device.name
            )

            DetailRow(
                label = stringResource(R.string.system),
                value = device.type.name
            )

            DetailRow(
                label = stringResource(R.string.source),

                value = if (device.isLocal) {
                    stringResource(R.string.this_device)
                } else {
                    stringResource(R.string.remote_device)
                }
            )

            DetailRow(
                label = stringResource(R.string.last_updated),

                value = DateFormat
                    .getDateTimeInstance(
                        DateFormat.DEFAULT,
                        DateFormat.DEFAULT,
                        appLocale
                    )
                    .format(Date(device.lastUpdated))
            )

            Text(
                text = stringResource(R.string.device_id),
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = device.id,
                style = MaterialTheme.typography.bodySmall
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