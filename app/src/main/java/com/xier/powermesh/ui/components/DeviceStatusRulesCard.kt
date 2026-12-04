package com.xier.powermesh.ui.components

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.DeviceStatusRules
import com.xier.powermesh.data.DeviceStatusSettings

@Composable
fun DeviceStatusRulesCard() {

    val context = LocalContext.current

    val rules by
        DeviceStatusSettings.rules.collectAsState()

    var onlineInput by rememberSaveable(
        rules.onlineThreshold
    ) {
        mutableStateOf(
            rules.onlineThreshold.toString()
        )
    }

    var offlineInput by rememberSaveable(
        rules.offlineThreshold
    ) {
        mutableStateOf(
            rules.offlineThreshold.toString()
        )
    }

    var onlineColor by rememberSaveable(
        rules.onlineColor
    ) {
        mutableIntStateOf(rules.onlineColor)
    }

    var idleColor by rememberSaveable(
        rules.idleColor
    ) {
        mutableIntStateOf(rules.idleColor)
    }

    var offlineColor by rememberSaveable(
        rules.offlineColor
    ) {
        mutableIntStateOf(rules.offlineColor)
    }

    var editingColor by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val draftRules = DeviceStatusRules(

        onlineThreshold =
            onlineInput.toLongOrNull() ?: 0L,

        offlineThreshold =
            offlineInput.toLongOrNull() ?: 0L,

        onlineColor = onlineColor,

        idleColor = idleColor,

        offlineColor = offlineColor
    )

    val isValid =
        DeviceStatusSettings.isValid(draftRules)

    val hasChanges = draftRules != rules

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // Online

            StatusColorRow(
                name = stringResource(R.string.online),
                color = onlineColor,

                onEdit = {
                    editingColor = "online"
                }
            )

            Text(
                text = if (isValid) {
                    stringResource(R.string.online_range, onlineInput)
                } else {
                    stringResource(R.string.invalid_time_range)
                },

                style =
                    MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = onlineInput,

                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        onlineInput = it
                    }
                },

                label = {
                    Text(stringResource(R.string.online_threshold))
                },

                suffix = {
                    Text(stringResource(R.string.seconds))
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,

                isError = !isValid,

                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // Idle

            StatusColorRow(
                name = stringResource(R.string.idle),
                color = idleColor,

                onEdit = {
                    editingColor = "idle"
                }
            )

            Text(
                text = if (isValid) {
                    stringResource(R.string.idle_range, onlineInput, offlineInput)
                } else {
                    stringResource(R.string.invalid_time_range)
                },

                style =
                    MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = offlineInput,

                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        offlineInput = it
                    }
                },

                label = {
                    Text(stringResource(R.string.offline_threshold))
                },

                suffix = {
                    Text(stringResource(R.string.seconds))
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,

                isError = !isValid,

                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // Offline

            StatusColorRow(
                name = stringResource(R.string.offline),
                color = offlineColor,

                onEdit = {
                    editingColor = "offline"
                }
            )

            Text(
                text = if (isValid) {
                    stringResource(R.string.offline_range, offlineInput)
                } else {
                    stringResource(R.string.invalid_time_range)
                },

                style =
                    MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            if (!isValid) {

                Text(
                    text =
                        stringResource(R.string.status_rule_requirement),

                    color =
                        MaterialTheme.colorScheme.error,

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }

            Button(
                enabled = isValid && hasChanges,

                onClick = {

                    DeviceStatusSettings.save(
                        context,
                        draftRules
                    )
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(stringResource(R.string.save_rules))
            }

            Text(
                text = if (hasChanges) {
                    stringResource(R.string.unsaved_changes)
                } else {
                    stringResource(R.string.settings_saved)
                },

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    editingColor?.let { target ->

        val initialColor = when (target) {

            "online" -> onlineColor

            "idle" -> idleColor

            else -> offlineColor
        }

        StatusColorPicker(
            initialColor = initialColor,

            onDismiss = {
                editingColor = null
            },

            onConfirm = { color ->

                when (target) {

                    "online" -> onlineColor = color

                    "idle" -> idleColor = color

                    "offline" -> offlineColor = color
                }

                editingColor = null
            }
        )
    }
}

@Composable
private fun StatusColorRow(
    name: String,
    color: Int,
    onEdit: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = Color(color),
                        shape = CircleShape
                    )
            )

            Text(
                text = name,

                style =
                    MaterialTheme.typography.titleMedium
            )
        }

        OutlinedButton(
            onClick = onEdit
        ) {

            Text(stringResource(R.string.edit_color))
        }
    }
}
