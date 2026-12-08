package com.xier.powermesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R
import com.xier.powermesh.data.BatteryAlertCondition
import com.xier.powermesh.data.BatteryAlertRule
import com.xier.powermesh.data.BatteryAlertSettings
import com.xier.powermesh.data.DeviceInfo

import com.xier.powermesh.ui.components.BackButton

import com.xier.powermesh.data.BatteryAlertMonitor

@Composable
fun BatteryAlertEditorScreen(
    devices: List<DeviceInfo>,
    serverUrl: String,
    ruleId: String?,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val rules by BatteryAlertSettings.rules.collectAsState()

    val existingRule = rules.find {
        it.id == ruleId && it.serverUrl == serverUrl
    }

    var threshold by rememberSaveable(ruleId, serverUrl) {
        mutableStateOf(
            existingRule?.threshold?.toString() ?: ""
        )
    }

    var condition by rememberSaveable(ruleId, serverUrl) {
        mutableStateOf(
            existingRule?.condition
                ?: BatteryAlertCondition.LESS_THAN
        )
    }

    var selectedDeviceId by rememberSaveable(ruleId, serverUrl) {
        mutableStateOf(existingRule?.deviceId)
    }

    var notificationTitle by rememberSaveable(ruleId, serverUrl) {
        mutableStateOf(
            existingRule?.notificationTitle ?: ""
        )
    }

    var notificationMessage by rememberSaveable(ruleId, serverUrl) {
        mutableStateOf(
            existingRule?.notificationMessage ?: ""
        )
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val selectedDevice = devices.find {
        it.id == selectedDeviceId
    }

    val thresholdValue = threshold.toIntOrNull()

    val validThreshold =
        thresholdValue != null &&
                thresholdValue in 0..100

    val canSave =
        validThreshold &&
                selectedDevice != null &&
                (ruleId == null || existingRule != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp)
    ) {

        // Navigation

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            BackButton(onBack = onBack)

            Spacer(Modifier.weight(1f))

            if (existingRule != null) {

                TextButton(
                    onClick = {
                        showDeleteDialog = true
                    }
                ) {

                    Text(
                        text = stringResource(
                            R.string.battery_alert_delete
                        ),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Scrollable editor

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),

            verticalArrangement =
                Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = stringResource(
                    if (existingRule == null) {
                        R.string.battery_alert_add
                    } else {
                        R.string.battery_alert_edit
                    }
                ),

                style = MaterialTheme.typography.headlineLarge
            )

            // Battery threshold

            OutlinedTextField(
                value = threshold,

                onValueChange = { value ->

                    if (
                        value.length <= 3 &&
                        value.all { it in '0'..'9' }
                    ) {
                        threshold = value
                    }
                },

                label = {
                    Text(
                        stringResource(
                            R.string.battery_alert_level
                        )
                    )
                },

                suffix = {
                    Text("%")
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,

                isError =
                    threshold.isNotEmpty() && !validThreshold,

                supportingText = {
                    Text(
                        stringResource(
                            R.string.battery_alert_level_hint
                        )
                    )
                },

                modifier = Modifier.fillMaxWidth()
            )

            // Condition selector

            Column(
                modifier = Modifier.selectableGroup()
            ) {

                Text(
                    text = stringResource(
                        R.string.battery_alert_condition
                    ),

                    style = MaterialTheme.typography.titleMedium
                )

                BatteryAlertCondition.entries.forEach { option ->

                    val label = when (option) {

                        BatteryAlertCondition.GREATER_THAN ->
                            R.string.battery_alert_greater

                        BatteryAlertCondition.EQUAL_TO ->
                            R.string.battery_alert_equal

                        BatteryAlertCondition.LESS_THAN ->
                            R.string.battery_alert_less
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = condition == option,
                                onClick = {
                                    condition = option
                                },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = condition == option,
                            onClick = null
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = stringResource(label) +
                                    " (${option.symbol})"
                        )
                    }
                }
            }

            // Device selector

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = stringResource(
                        R.string.battery_alert_device
                    ),

                    style = MaterialTheme.typography.titleMedium
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            expanded = true
                        },

                        enabled = devices.isNotEmpty(),

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = selectedDevice?.name
                                ?: existingRule?.deviceName
                                    ?.takeIf {
                                        selectedDeviceId ==
                                                existingRule.deviceId
                                    }
                                ?: stringResource(
                                    R.string.battery_alert_select_device
                                ),

                            modifier = Modifier.weight(1f)
                        )

                        Text("▾")
                    }

                    DropdownMenu(
                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }
                    ) {

                        devices.forEach { device ->

                            DropdownMenuItem(
                                text = {

                                    Column {

                                        Text(device.name)

                                        Text(
                                            text = device.id.take(8),
                                            style = MaterialTheme
                                                .typography.bodySmall
                                        )
                                    }
                                },

                                onClick = {

                                    selectedDeviceId = device.id

                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (
                    selectedDeviceId != null &&
                    selectedDevice == null
                ) {

                    Text(
                        text = stringResource(
                            R.string.device_unavailable
                        ),

                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            HorizontalDivider()

            // Custom notification settings

            Column(
                modifier = Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = stringResource(
                        R.string.battery_alert_custom_notification
                    ),

                    style = MaterialTheme.typography.titleMedium
                )

                // Notification title

                OutlinedTextField(
                    value = notificationTitle,

                    onValueChange = {
                        notificationTitle = it
                    },

                    label = {
                        Text(
                            stringResource(
                                R.string.battery_alert_notification_title
                            )
                        )
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                // Notification message

                OutlinedTextField(
                    value = notificationMessage,

                    onValueChange = {
                        notificationMessage = it
                    },

                    label = {
                        Text(
                            stringResource(
                                R.string.battery_alert_notification_message
                            )
                        )
                    },

                    minLines = 3,

                    maxLines = 6,

                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(
                        R.string.battery_alert_notification_hint
                    ),

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                // Available template variables

                Text(
                    text = stringResource(
                        R.string.battery_alert_available_variables
                    ),

                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    text = stringResource(
                        R.string.battery_alert_variable_description
                    ),

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(16.dp))

        // Save rule

        Button(
            enabled = canSave,

            modifier = Modifier.fillMaxWidth(),

            onClick = {

                val device =
                    selectedDevice ?: return@Button

                val level =
                    thresholdValue ?: return@Button

                val rule = existingRule?.copy(

                    deviceId = device.id,

                    deviceName = device.name,

                    condition = condition,

                    threshold = level,

                    notificationTitle = notificationTitle,

                    notificationMessage = notificationMessage

                ) ?: BatteryAlertRule(

                    deviceId = device.id,

                    deviceName = device.name,

                    condition = condition,

                    threshold = level,

                    serverUrl = serverUrl,

                    notificationTitle = notificationTitle,

                    notificationMessage = notificationMessage
                )

                if (
                    BatteryAlertSettings.saveRule(
                        context,
                        rule
                    )
                ) {
                    BatteryAlertMonitor.process(
                        context = context.applicationContext,
                        device = device,
                        serverUrl = serverUrl
                    )

                    onBack()
                }
            }
        ) {

            Text(stringResource(R.string.save))
        }
    }

    // Delete confirmation

    if (showDeleteDialog && existingRule != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text(
                    stringResource(
                        R.string.battery_alert_delete
                    )
                )
            },

            text = {
                Text(
                    stringResource(
                        R.string.battery_alert_delete_message
                    )
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        BatteryAlertSettings.deleteRule(
                            context,
                            existingRule.id
                        )

                        showDeleteDialog = false

                        onBack()
                    }
                ) {

                    Text(
                        text = stringResource(
                            R.string.battery_alert_delete
                        ),

                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {

                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}