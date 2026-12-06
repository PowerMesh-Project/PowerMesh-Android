package com.xier.powermesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R
import com.xier.powermesh.data.BatteryAlertSettings

import com.xier.powermesh.ui.components.BackButton

@Composable
fun BatteryAlertsScreen(
    serverUrl: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit
) {

    val allRules by BatteryAlertSettings.rules.collectAsState()

    val rules = allRules.filter {
        it.serverUrl == serverUrl
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onBack = onBack)

            Text(
                text = stringResource(R.string.battery_alerts),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onAdd) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Text(
            text = stringResource(R.string.battery_alerts),
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(
                items = rules,
                key = { it.id }
            ) { rule ->

                Card(
                    onClick = { onEdit(rule.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = rule.deviceName,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = stringResource(
                                R.string.battery_alert_rule_summary,
                                rule.condition.symbol,
                                rule.threshold
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
