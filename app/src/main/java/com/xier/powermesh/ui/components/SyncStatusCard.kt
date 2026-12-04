package com.xier.powermesh.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.ServerStatus

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncStatusCard(
    serverStatus: ServerStatus,
    lastSync: Long?,
    isSyncing: Boolean,
    onSync: () -> Unit
) {

    val statusColor = when (serverStatus) {

        ServerStatus.ONLINE -> Color(0xFF4CAF50)

        ServerStatus.OFFLINE -> Color(0xFFF44336)

        ServerStatus.CONNECTING -> Color(0xFFFF9800)

        ServerStatus.UNKNOWN -> Color.Gray
    }

    val syncTime = lastSync?.let {

        SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        ).format(Date(it))

    } ?: "Never"

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = "● Server ${serverStatus.name}",
                color = statusColor,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Last Sync: $syncTime"
            )

            Button(
                onClick = onSync,

                enabled = !isSyncing,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    if (isSyncing)
                        "Syncing..."
                    else
                        "Sync Now"
                )
            }
        }
    }
}