package com.xier.powermesh.ui

import androidx.compose.ui.platform.LocalConfiguration

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.ServerStatus

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.xier.powermesh.data.MonitoringSettings

import com.xier.powermesh.ui.components.LanguageCard
import com.xier.powermesh.ui.components.BatteryAlertsCard

@Composable
fun SettingsScreen(
    serverUrl: String,
    serverStatus: ServerStatus,
    settingsMessage: UiText?,
    lastSync: Long?,
    isSyncing: Boolean,
    isMonitoring: Boolean,
    onMonitoringChanged: (Boolean) -> Unit,
    onSave: (String) -> Unit,
    onSync: () -> Unit,
    onOpenMonitoringSettings: () -> Unit,
    onOpenDeveloperTools: () -> Unit,
    onOpenBatteryAlerts: () -> Unit,
    onOpenAbout: () -> Unit,
    onBatteryAlertsChanged: (Boolean) -> Unit
) {

    var url by rememberSaveable(serverUrl) {
        mutableStateOf(serverUrl)
    }

    val syncInterval by
    MonitoringSettings.syncInterval.collectAsState()

    val statusColor = when (serverStatus) {
        ServerStatus.ONLINE -> Color(0xFF4CAF50)
        ServerStatus.OFFLINE -> Color(0xFFF44336)
        ServerStatus.CONNECTING -> Color(0xFFFF9800)
        ServerStatus.UNKNOWN -> Color.Gray
    }

    val appLocale =
        LocalConfiguration.current.locales[0]

    val syncTime = lastSync?.let {
        SimpleDateFormat(
            "HH:mm:ss",
            appLocale
        ).format(Date(it))
    } ?: stringResource(R.string.never)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineLarge
        )

        // Server Connection Card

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

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column {

                        Text(
                            text = stringResource(R.string.server_ip),
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "● " + stringResource(
                                when (serverStatus.name) {
                                    "ONLINE" -> R.string.online
                                    "OFFLINE" -> R.string.offline
                                    "CONNECTING" -> R.string.connecting
                                    else -> R.string.unknown
                                }
                            ),
                            color = statusColor,

                            style =
                                MaterialTheme.typography.labelMedium
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {

                        Text(
                            text = stringResource(R.string.last_sync),

                            style =
                                MaterialTheme.typography.labelMedium,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = syncTime,

                            style =
                                MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                OutlinedTextField(
                    value = url,

                    onValueChange = {
                        url = it
                    },

                    label = {
                        Text(stringResource(R.string.server_address))
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.End
                ) {

                    Button(
                        enabled = !isSyncing,

                        onClick = {

                            if (url.trim().trimEnd('/') == serverUrl) {

                                onSync()

                            } else {

                                onSave(url)
                            }
                        }
                    ) {

                        Text(
                            if (isSyncing) {
                                stringResource(R.string.connecting)
                            } else {
                                stringResource(R.string.connect)
                            }
                        )
                    }
                }

                if (settingsMessage != null) {

                    Text(
                        text = settingsMessage.asString(),

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = if (
                            settingsMessage.isError
                        ) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }

        // Background Monitoring Card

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
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onOpenMonitoringSettings()
                        }
                        .padding(vertical = 8.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = stringResource(R.string.background_monitoring),

                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (isMonitoring) {
                            stringResource(R.string.running_interval, syncInterval)
                        } else {
                            stringResource(R.string.stopped_interval, syncInterval)
                        },

                        style = MaterialTheme.typography.bodySmall,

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

                TextButton(
                    onClick = onOpenMonitoringSettings,

                    contentPadding = PaddingValues(0.dp),

                    modifier = Modifier.width(32.dp)
                ) {

                    Text(
                        text = "›",

                        style =
                            MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }
        BatteryAlertsCard(
            serverUrl = serverUrl,
            onOpen = onOpenBatteryAlerts,
            onEnabledChanged = onBatteryAlertsChanged
        )

        LanguageCard()

        // Developer Tools Card
        Card(
            onClick = onOpenDeveloperTools,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.developer_tools),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(R.string.developer_tools_description),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text("›")
            }
        }

        // About Card
        Card(
            onClick = onOpenAbout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.about_app),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(R.string.about_app_description),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text("›")
            }
        }
    }
}