package com.xier.powermesh.ui

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.xier.powermesh.ui.components.SyncIntervalCard
import com.xier.powermesh.ui.components.DeviceStatusRulesCard

import com.xier.powermesh.ui.components.BackButton

@Composable
fun BackgroundMonitoringScreen(
    isMonitoring: Boolean,
    onMonitoringChanged: (Boolean) -> Unit,
    onBack: () -> Unit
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onBack = onBack)

            Text(
                text = stringResource(R.string.background_monitoring),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = stringResource(R.string.enable_monitoring),

                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (isMonitoring) {
                            stringResource(R.string.running)
                        } else {
                            stringResource(R.string.stopped)
                        },

                        color = if (isMonitoring) {
                            Color(0xFF4CAF50)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Switch(
                    checked = isMonitoring,

                    onCheckedChange =
                        onMonitoringChanged
                )
            }
        }

        Text(
            text = stringResource(R.string.synchronization),

            style =
                MaterialTheme.typography.titleLarge
        )

        SyncIntervalCard()

        Text(
            text = stringResource(R.string.device_status_rules),

            style =
                MaterialTheme.typography.titleLarge
        )

        DeviceStatusRulesCard()

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}