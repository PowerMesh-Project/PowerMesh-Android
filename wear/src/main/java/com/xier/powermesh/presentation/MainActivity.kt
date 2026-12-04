package com.xier.powermesh.presentation

import android.os.Bundle
import android.util.Log

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.wear.compose.material3.Text

import com.xier.powermesh.data.WatchBatterySource
import com.xier.powermesh.network.WearDataSender
import com.xier.powermesh.presentation.theme.PowerMeshTheme

import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val batterySource =
            WatchBatterySource(applicationContext)

        val dataSender =
            WearDataSender(applicationContext)

        setContent {

            var battery by remember {
                mutableStateOf(
                    batterySource.getBatteryInfo()
                )
            }

            LaunchedEffect(Unit) {

                while (true) {

                    battery =
                        batterySource.getBatteryInfo()

                    Log.d(
                        "PowerMeshWear",
                        "Battery level: ${battery.level}%"
                    )

                    if (battery.level in 0..100) {

                        dataSender.sendBattery(battery)
                    }

                    delay(30_000)
                }
            }

            PowerMeshTheme {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterVertically
                        )
                ) {

                    Text(
                        text = "PowerMesh",
                        fontSize = 18.sp
                    )

                    Text(
                        text = if (battery.level >= 0)
                            "${battery.level}%"
                        else
                            "--%",

                        fontSize = 36.sp
                    )

                    Text(
                        text = if (battery.isCharging)
                            "Charging / Full"
                        else
                            "Not Charging",

                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}