package com.xier.powermesh

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

import com.xier.powermesh.ui.AppScreen
import com.xier.powermesh.ui.BatteryScreen
import com.xier.powermesh.ui.DeviceDetailScreen
import com.xier.powermesh.ui.SettingsScreen
import com.xier.powermesh.ui.theme.PowerMeshTheme
import com.xier.powermesh.viewmodel.BatteryViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val batteryInfo by
                viewModel.batteryInfo.collectAsState()

            var currentScreen by rememberSaveable {
                mutableStateOf(AppScreen.DEVICES)
            }

            BackHandler(
                enabled = currentScreen != AppScreen.DEVICES
            ) {
                currentScreen = AppScreen.DEVICES
            }

            PowerMeshTheme {

                Scaffold(
                    bottomBar = {
                        NavigationBar {

                            NavigationBarItem(
                                selected =
                                    currentScreen == AppScreen.DEVICES ||
                                    currentScreen == AppScreen.DEVICE_DETAIL,

                                onClick = {
                                    currentScreen = AppScreen.DEVICES
                                },

                                icon = {
                                    Text("D")
                                },

                                label = {
                                    Text(stringResource(R.string.devices))
                                }
                            )

                            NavigationBarItem(
                                selected =
                                    currentScreen == AppScreen.SETTINGS,

                                onClick = {
                                    currentScreen = AppScreen.SETTINGS
                                },

                                icon = {
                                    Text("S")
                                },

                                label = {
                                    Text(stringResource(R.string.settings))
                                }
                            )
                        }
                    }
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        when (currentScreen) {

                            AppScreen.DEVICES -> {
                                BatteryScreen(
                                    batteryInfo = batteryInfo,
                                    onDeviceClick = {
                                        currentScreen =
                                            AppScreen.DEVICE_DETAIL
                                    }
                                )
                            }

                            AppScreen.DEVICE_DETAIL -> {
                                DeviceDetailScreen(
                                    battery = batteryInfo,
                                    onBack = {
                                        currentScreen =
                                            AppScreen.DEVICES
                                    }
                                )
                            }

                            AppScreen.SETTINGS -> {
                                SettingsScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
