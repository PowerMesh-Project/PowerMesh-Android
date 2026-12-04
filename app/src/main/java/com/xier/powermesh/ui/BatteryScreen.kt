package com.xier.powermesh.ui

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xier.powermesh.data.BatteryInfo
import com.xier.powermesh.ui.components.DeviceCard

@Composable
fun BatteryScreen(
    batteryInfo: BatteryInfo,
    onDeviceClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize()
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
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = stringResource(R.string.this_device),
                style = MaterialTheme.typography.titleMedium
            )

            DeviceCard(
                battery = batteryInfo,
                onClick = onDeviceClick
            )
        }
    }
}
