package com.xier.powermesh.ui

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.DeviceInfo
import com.xier.powermesh.data.CardSize
import com.xier.powermesh.ui.components.DeviceCard

import androidx.compose.ui.platform.LocalContext
import com.xier.powermesh.data.DashboardSettings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceListScreen(
    devices: List<DeviceInfo>,
    onDeviceClick: (String) -> Unit = {}
) {

    val localDevice = devices.firstOrNull {
        it.isLocal
    }

    val remoteDevices = devices.filterNot {
        it.isLocal
    }

    var isEditing by rememberSaveable {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    val dashboardSettings = remember(context) {
        DashboardSettings(context)
    }

    val cardSizes = remember {
        mutableStateMapOf<String, CardSize>()
    }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "PowerMesh",
                style = MaterialTheme.typography.headlineLarge
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Current Device

                if (localDevice != null) {

                    Text(
                        text = stringResource(R.string.this_device),
                        style = MaterialTheme.typography.titleMedium
                    )

                    DeviceCard(
                        device = localDevice,
                        size = CardSize.LARGE,

                        onClick = {
                            onDeviceClick(localDevice.id)
                        }
                    )
                }

                // Remote Devices Header

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = stringResource(R.string.my_devices, remoteDevices.size),
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextButton(
                        onClick = {
                            isEditing = !isEditing
                        }
                    ) {

                        Text(
                            if (isEditing) stringResource(R.string.done) else stringResource(R.string.edit)
                        )
                    }
                }

                // Dynamic Device Layout

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    val spacing = 12.dp
                    val smallWidth = (maxWidth - spacing) / 2
                    val largeWidth = maxWidth

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),

                        maxItemsInEachRow = 2,

                        horizontalArrangement =
                            Arrangement.spacedBy(spacing),

                        verticalArrangement =
                            Arrangement.spacedBy(spacing)
                    ) {

                        remoteDevices.forEach { device ->

                            key(device.id) {

                                val size =
                                    cardSizes[device.id]
                                        ?: dashboardSettings.getCardSize(device.id)

                                Box(
                                    modifier = Modifier.width(
                                        if (size == CardSize.SMALL) {
                                            smallWidth
                                        } else {
                                            largeWidth
                                        }
                                    )
                                ) {

                                    DeviceCard(
                                        device = device,
                                        size = size,
                                        isEditing = isEditing,

                                        onClick = {
                                            onDeviceClick(device.id)
                                        },

                                        onResize = {

                                            val newSize =
                                                if (size == CardSize.LARGE) {
                                                    CardSize.SMALL
                                                } else {
                                                    CardSize.LARGE
                                                }

                                            cardSizes[device.id] = newSize

                                            dashboardSettings.setCardSize(
                                                deviceId = device.id,
                                                size = newSize
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )
            }
        }
    }
}