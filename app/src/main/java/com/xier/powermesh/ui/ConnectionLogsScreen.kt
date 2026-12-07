package com.xier.powermesh.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.xier.powermesh.R
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

import com.xier.powermesh.network.ConnectionLog
import com.xier.powermesh.network.ConnectionLogger
import com.xier.powermesh.network.ConnectionLogLevel
import com.xier.powermesh.ui.components.BackButton

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConnectionLogsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val logs by ConnectionLogger.logs.collectAsState()

    var filter by rememberSaveable {
        mutableStateOf("ALL")
    }

    val filteredLogs = logs.filter {
        filter == "ALL" || it.level.name == filter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            BackButton(onBack = onBack)

            Text(
                text = stringResource(R.string.connection_logs_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {

            TextButton(
                enabled = filteredLogs.isNotEmpty(),

                onClick = {
                    val clipboard =
                        context.getSystemService(
                            Context.CLIPBOARD_SERVICE
                        ) as ClipboardManager

                    val content = filteredLogs.joinToString("\n\n") {
                        formatConnectionLog(it)
                    }

                    clipboard.setPrimaryClip(
                        ClipData.newPlainText(
                            "PowerMesh Connection Logs",
                            content
                        )
                    )
                }
            ) {
                Text(stringResource(R.string.connection_logs_copy))
            }

            TextButton(
                enabled = logs.isNotEmpty(),
                onClick = {
                    ConnectionLogger.clear()
                }
            ) {
                Text(stringResource(R.string.connection_logs_clear))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            listOf(
                "ALL",
                "INFO",
                "WARN",
                "ERROR"
            ).forEach { item ->

                FilterChip(
                    selected = filter == item,
                    onClick = {
                        filter = item
                    },
                    label = {
                        Text(connectionLevelLabel(item))
                    }
                )
            }
        }

        Text(
            text = stringResource(R.string.connection_logs_count, filteredLogs.size, logs.size),
            style = MaterialTheme.typography.bodySmall
        )

        if (filteredLogs.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.connection_logs_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(
                    items = filteredLogs,
                    key = { it.id }
                ) { log ->

                    ConnectionLogCard(log)
                }
            }
        }
    }
}

@Composable
private fun ConnectionLogCard(
    log: ConnectionLog
) {

    val levelColor = when (log.level) {
        ConnectionLogLevel.INFO ->
            Color(0xFF4CAF50)

        ConnectionLogLevel.WARN ->
            Color(0xFFFF9800)

        ConnectionLogLevel.ERROR ->
            MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = formatLogTime(log.timestamp),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = connectionLevelLabel(log.level.name),
                    color = levelColor,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = connectionOperationLabel(log.operation),
                style = MaterialTheme.typography.titleMedium
            )

            SelectionContainer {

                Text(
                    text = "${log.method} ${log.endpoint}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = log.message,
                color = levelColor
            )

            log.durationMs?.let { duration ->

                Text(
                    text = "${duration} ms",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun formatLogTime(
    timestamp: Long
): String {

    return SimpleDateFormat(
        "HH:mm:ss.SSS",
        Locale.getDefault()
    ).format(Date(timestamp))
}

private fun formatConnectionLog(
    log: ConnectionLog
): String {

    return buildString {

        append(formatLogTime(log.timestamp))
        append(" [${log.level.name}] ")
        appendLine(log.operation)

        appendLine("${log.method} ${log.endpoint}")
        appendLine(log.message)

        log.durationMs?.let {
            append("${it} ms")
        }
    }
}

@Composable
private fun connectionLevelLabel(level: String): String = when (level) {
    "ALL" -> stringResource(R.string.connection_logs_all)
    "INFO" -> stringResource(R.string.connection_logs_info)
    "WARN" -> stringResource(R.string.connection_logs_warn)
    "ERROR" -> stringResource(R.string.connection_logs_error)
    else -> level
}

@Composable
private fun connectionOperationLabel(operation: String): String = when (operation) {
    "Health check" -> stringResource(R.string.connection_logs_health)
    "Fetch devices" -> stringResource(R.string.connection_logs_fetch)
    "Telemetry upload" -> stringResource(R.string.connection_logs_upload)
    "Manual request" -> stringResource(R.string.connection_logs_manual)
    "Rename device" -> stringResource(R.string.connection_logs_rename)
    else -> operation
}
