package com.xier.powermesh.ui.components

import com.xier.powermesh.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StatusColorPicker(
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {

    var red by rememberSaveable {
        mutableIntStateOf((initialColor shr 16) and 0xFF)
    }

    var green by rememberSaveable {
        mutableIntStateOf((initialColor shr 8) and 0xFF)
    }

    var blue by rememberSaveable {
        mutableIntStateOf(initialColor and 0xFF)
    }

    var hex by rememberSaveable {
        mutableStateOf(
            String.format(
                Locale.ROOT,
                "#%02X%02X%02X",
                red,
                green,
                blue
            )
        )
    }

    val selectedColor = android.graphics.Color.rgb(
        red,
        green,
        blue
    )

    val validHex =
        hex.matches(Regex("#?[0-9a-fA-F]{6}"))

    fun updateHex() {

        hex = String.format(
            Locale.ROOT,
            "#%02X%02X%02X",
            red,
            green,
            blue
        )
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(stringResource(R.string.status_color))
        },

        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Color Preview

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(
                            color = Color(selectedColor),
                            shape = RoundedCornerShape(12.dp)
                        )
                )

                ColorChannelSlider(
                    label = stringResource(R.string.red),
                    value = red,
                    color = Color.Red,

                    onValueChange = {
                        red = it
                        updateHex()
                    }
                )

                ColorChannelSlider(
                    label = stringResource(R.string.green),
                    value = green,
                    color = Color(0xFF4CAF50),

                    onValueChange = {
                        green = it
                        updateHex()
                    }
                )

                ColorChannelSlider(
                    label = stringResource(R.string.blue),
                    value = blue,
                    color = Color.Blue,

                    onValueChange = {
                        blue = it
                        updateHex()
                    }
                )

                OutlinedTextField(
                    value = hex,

                    onValueChange = { input ->

                        hex = input

                        if (
                            input.matches(
                                Regex("#?[0-9a-fA-F]{6}")
                            )
                        ) {

                            val rgb = input
                                .removePrefix("#")
                                .toInt(16)

                            red = (rgb shr 16) and 0xFF
                            green = (rgb shr 8) and 0xFF
                            blue = rgb and 0xFF
                        }
                    },

                    label = {
                        Text(stringResource(R.string.hex_color))
                    },

                    singleLine = true,

                    isError = !validHex,

                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {

            TextButton(
                enabled = validHex,

                onClick = {
                    onConfirm(selectedColor)
                }
            ) {
                Text(stringResource(R.string.apply))
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ColorChannelSlider(
    label: String,
    value: Int,
    color: Color,
    onValueChange: (Int) -> Unit
) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(label)

            Text(value.toString())
        }

        Slider(
            value = value.toFloat(),

            onValueChange = {
                onValueChange(it.roundToInt())
            },

            valueRange = 0f..255f,

            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color
            )
        )
    }
}
