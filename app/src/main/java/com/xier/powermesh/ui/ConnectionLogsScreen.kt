package com.xier.powermesh.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.unit.sp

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
    }.asReversed()

    val listState = rememberLazyListState()

    LaunchedEffect(filter, filteredLogs.lastOrNull()?.id) {
        if (filteredLogs.isNotEmpty()) {
            listState.scrollToItem(filteredLogs.lastIndex)
        }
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

                    val content = filteredLogs.joinToString("\n") {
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
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {

                items(
                    items = filteredLogs,
                    key = { it.id }
                ) { log ->

                    ConnectionLogLine(log)
                }
            }
        }
    }
}

@Composable
private fun ConnectionLogLine(log: ConnectionLog) {
    val levelColor = when (log.level) {
        ConnectionLogLevel.INFO -> MaterialTheme.colorScheme.onSurface
        ConnectionLogLevel.WARN -> Color(0xFFB45309)
        ConnectionLogLevel.ERROR -> MaterialTheme.colorScheme.error
    }

    SelectionContainer {
        Text(
            text = formatConnectionLog(log),
            modifier = Modifier.fillMaxWidth(),
            color = levelColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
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
        append(" [${log.level.name}] ${log.method} ${log.endpoint}")
        append(" | ${log.message}")
        log.durationMs?.let { append(" | ${it}ms") }
        append(" | ${log.operation}")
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

