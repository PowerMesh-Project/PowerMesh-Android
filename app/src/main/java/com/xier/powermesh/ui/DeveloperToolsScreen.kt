package com.xier.powermesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R

import androidx.compose.ui.Alignment
import com.xier.powermesh.ui.components.BackButton

@Composable
fun DeveloperToolsScreen(
    onBack: () -> Unit,
    onOpenRequestEditor: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onBack = onBack)

            Text(
                text = stringResource(R.string.developer_tools),
                style = MaterialTheme.typography.headlineMedium
            )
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
                    stringResource(
                        R.string.request_editor_description
                    )
                )

                Text(
                    stringResource(
                        R.string.request_manual_only
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}