package com.xier.powermesh.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R
import com.xier.powermesh.data.BatteryAlertSettings

@Composable
fun BatteryAlertsCard(
    serverUrl: String,
    onOpen: () -> Unit
) {

    val context = LocalContext.current

    val enabled by BatteryAlertSettings.enabled.collectAsState()

    val rules by BatteryAlertSettings.rules.collectAsState()

    val ruleCount = rules.count {
        it.serverUrl == serverUrl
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
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpen() }
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = stringResource(R.string.battery_alerts),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = stringResource(
                        R.string.battery_alert_rule_count,
                        ruleCount
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = {
                    BatteryAlertSettings.setEnabled(context, it)
                }
            )

            TextButton(
                onClick = onOpen,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.width(32.dp)
            ) {

                Text(
                    text = "›",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}
