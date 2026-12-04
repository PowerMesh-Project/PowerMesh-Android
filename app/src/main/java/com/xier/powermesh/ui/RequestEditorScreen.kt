package com.xier.powermesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R
import com.xier.powermesh.data.RequestEditorSettings
import com.xier.powermesh.data.RequestTemplate
import com.xier.powermesh.network.PowerMeshApi
import com.xier.powermesh.network.RequestInspector
import com.xier.powermesh.network.RequestOverride
import com.xier.powermesh.network.RequestSnapshot

import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun RequestEditorScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val scope = rememberCoroutineScope()

    val config by
    RequestEditorSettings.config.collectAsState()

    val snapshot by
    RequestInspector.manualRequest.collectAsState()

    var enabled by rememberSaveable {
        mutableStateOf(config.enabled)
    }

    var json by rememberSaveable {
        mutableStateOf(
            if (config.overrideJson == "{}") {
                RequestTemplate.create(context)
            } else {
                config.overrideJson
            }
        )
    }

    var isSending by remember {
        mutableStateOf(false)
    }

    var showConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    var showReset by rememberSaveable {
        mutableStateOf(false)
    }

    var pendingRun by rememberSaveable {
        mutableStateOf(false)
    }

    val isValid = remember(json) {
        RequestOverride.isValid(json)
    }

    val hasChanges =
        enabled != config.enabled ||
                json != config.overrideJson

    val unavailable =
        stringResource(R.string.unavailable)

    val requestTime =
        if (snapshot.timestamp > 0) {
            SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                locale
            ).format(Date(snapshot.timestamp))
        } else {
            unavailable
        }

    fun saveRequest(run: Boolean) {

        val saved = RequestEditorSettings.save(
            context,
            enabled,
            json
        )

        if (!saved || !run) return

        val payload = json

        isSending = true

        scope.launch {
            try {
                val result =
                    PowerMeshApi.sendCustomRequest(payload)

                RequestInspector.recordManual(result)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                RequestInspector.recordManual(
                    RequestSnapshot(
                        outgoingRequest = payload,
                        timestamp = System.currentTimeMillis(),
                        error = e.message
                            ?: e.javaClass.simpleName
                    )
                )

            } finally {
                isSending = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp)
    ) {

        // Top bar

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack,
                enabled = !isSending
            ) {
                Text(stringResource(R.string.back))
            }

            Spacer(Modifier.weight(1f))

            TextButton(
                enabled = !isSending,
                onClick = {
                    showReset = true
                }
            ) {
                Text(
                    stringResource(R.string.request_reset)
                )
            }

            TextButton(
                enabled = isValid && !isSending,
                onClick = {
                    pendingRun = true
                    showConfirmation = true
                }
            ) {

                if (isSending) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "▶",
                        style =
                            MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        stringResource(R.string.request_run)
                    )
                }
            }
        }

        // Scrollable content

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                stringResource(R.string.request_editor),
                style =
                    MaterialTheme.typography.headlineLarge
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        stringResource(
                            R.string.request_enable_override
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = enabled,
                        enabled = !isSending,
                        onCheckedChange = {
                            enabled = it
                        }
                    )
                }
            }

            if (config.enabled) {

                Text(
                    stringResource(
                        R.string.request_override_active
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = json,
                onValueChange = {
                    json = it
                },
                enabled = !isSending,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        stringResource(
                            R.string.request_custom_json
                        )
                    )
                },
                minLines = 10,
                maxLines = 20,
                isError = !isValid,
                textStyle =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                supportingText = {
                    Text(
                        stringResource(
                            if (isValid)
                                R.string.request_valid_json
                            else
                                R.string.request_invalid_json
                        )
                    )
                }
            )

            RequestResultCard(
                title = stringResource(
                    R.string.request_http_status
                ),
                value = snapshot.statusCode
                    ?.toString() ?: unavailable,
                snapshot = snapshot
            )

            RequestResultCard(
                title = stringResource(
                    R.string.request_response
                ),
                value = prettyJson(
                    snapshot.responseBody
                        ?: snapshot.error
                        ?: unavailable
                ),
                snapshot = snapshot
            )

            Text(
                text = stringResource(
                    R.string.request_last_time
                ) + ": " + requestTime,
                style =
                    MaterialTheme.typography.bodySmall
            )

            Text(
                stringResource(
                    if (hasChanges)
                        R.string.unsaved_changes
                    else
                        R.string.settings_saved
                ),
                style =
                    MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },
            title = {
                Text(
                    stringResource(
                        R.string.request_warning_title
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.request_warning
                    )
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showConfirmation = false
                        saveRequest(pendingRun)
                    }
                ) {
                    Text(
                        stringResource(
                            if (pendingRun)
                                R.string.request_run
                            else
                                R.string.apply
                        )
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text(
                        stringResource(R.string.cancel)
                    )
                }
            }
        )
    }

    if (showReset) {

        AlertDialog(
            onDismissRequest = {
                showReset = false
            },
            title = {
                Text(
                    stringResource(R.string.request_reset)
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.request_reset_message
                    )
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        val template =
                            RequestTemplate.create(context)

                        RequestEditorSettings.save(
                            context,
                            false,
                            template
                        )

                        enabled = false
                        json = template

                        RequestInspector.clearManual()

                        showReset = false
                    }
                ) {
                    Text(
                        stringResource(R.string.request_reset)
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showReset = false
                    }
                ) {
                    Text(
                        stringResource(R.string.cancel)
                    )
                }
            }
        )
    }
}

@Composable
private fun RequestResultCard(
    title: String,
    value: String,
    snapshot: RequestSnapshot
) {

    val hasResult = snapshot.timestamp > 0

    val success =
        snapshot.error == null &&
                snapshot.statusCode?.let {
                    it in 200..299
                } == true

    val statusColor = when {
        !hasResult ->
            MaterialTheme.colorScheme.onSurfaceVariant

        success ->
            Color(0xFF4CAF50)

        else ->
            MaterialTheme.colorScheme.error
    }

    val statusText = stringResource(
        when {
            !hasResult -> R.string.request_ready
            success -> R.string.request_success
            else -> R.string.request_failed
        }
    )

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    title,
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.small
                ) {

                    Text(
                        text = statusText,
                        color = statusColor,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        style =
                            MaterialTheme.typography.labelMedium
                    )
                }
            }

            SelectionContainer {

                Text(
                    value,
                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace
                        )
                )
            }
        }
    }
}

private fun prettyJson(value: String): String {

    return runCatching {
        JSONObject(value).toString(4)
    }.getOrDefault(value)
}