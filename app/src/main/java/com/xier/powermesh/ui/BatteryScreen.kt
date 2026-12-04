package com.xier.powermesh.ui

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xier.powermesh.data.BatteryInfo

@Composable
fun BatteryScreen(
    batteryInfo: BatteryInfo,
    onRefresh: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PowerMesh",
                fontSize = 32.sp
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = Build.MODEL,
                fontSize = 22.sp
            )

            Text(
                text = if (batteryInfo.level >= 0)
                    "${batteryInfo.level}%"
                else "--%",
                fontSize = 72.sp
            )

            LinearProgressIndicator(
                progress = {
                    (batteryInfo.level / 100f)
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (batteryInfo.isCharging)
                    "Charging / Full"
                else "Not Charging"
            )

            Text(
                text = "Voltage: ${batteryInfo.voltage} V"
            )

            Text(
                text = "Temperature: ${batteryInfo.temperature} °C"
            )

            Spacer(Modifier.height(24.dp))

            Button(onClick = onRefresh) {
                Text("Refresh")
            }
        }
    }
}