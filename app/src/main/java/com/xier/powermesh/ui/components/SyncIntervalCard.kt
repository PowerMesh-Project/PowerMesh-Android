package com.xier.powermesh.ui.components

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.MonitoringSettings

@Composable
fun SyncIntervalCard() {

    val context = LocalContext.current

    val interval by
    MonitoringSettings.syncInterval.collectAsState()

    var input by rememberSaveable(interval) {
        mutableStateOf(interval.toString())
    }

    val inputValue = input.toLongOrNull()

    val isValid =
        inputValue != null &&
                inputValue in MonitoringSettings.MIN_INTERVAL..
                MonitoringSettings.MAX_INTERVAL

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

            Text(
                text = stringResource(R.string.sync_interval),

                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = stringResource(R.string.current_interval, interval),

                color =
                    MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = input,

                onValueChange = { value ->
                    if (value.all { it.isDigit() }) {
                        input = value
                    }
                },

                label = {
                    Text(stringResource(R.string.interval))
                },

                suffix = {
                    Text(stringResource(R.string.seconds))
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,

                isError = !isValid,

                supportingText = {
                    Text(stringResource(R.string.interval_range))
                },

                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled =
                    isValid && inputValue != interval,

                onClick = {

                    inputValue?.let { seconds ->

                        MonitoringSettings.setSyncInterval(
                            context,
                            seconds
                        )
                    }
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(stringResource(R.string.save_interval))
            }

            Text(
                text = stringResource(R.string.interval_warning),

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}