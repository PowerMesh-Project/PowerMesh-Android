package com.xier.powermesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xier.powermesh.R
import com.xier.powermesh.data.RequestEditorSettings

@Composable
fun DeveloperToolsScreen(
    onBack: () -> Unit,
    onOpenRequestEditor: () -> Unit
) {
    val config by RequestEditorSettings.config.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.back_to_settings))
        }

        Text(
            stringResource(R.string.developer_tools),
            style = MaterialTheme.typography.headlineLarge
        )

        Card(
            onClick = onOpenRequestEditor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.request_editor),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    stringResource(R.string.request_editor_description)
                )

                Text(
                    stringResource(
                        if (config.enabled)
                            R.string.request_override_active
                        else
                            R.string.request_override_inactive
                    ),
                    color = if (config.enabled)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
