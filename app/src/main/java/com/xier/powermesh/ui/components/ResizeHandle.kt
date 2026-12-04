package com.xier.powermesh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

import com.xier.powermesh.data.CardSize

@Composable
fun ResizeHandle(
    size: CardSize,
    onResize: () -> Unit,
    modifier: Modifier = Modifier
) {

    val threshold = with(LocalDensity.current) {
        40.dp.toPx()
    }

    val currentOnResize by rememberUpdatedState(onResize)

    var isDragging by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 48.dp)
            .pointerInput(size, threshold) {

                var totalDrag = 0f

                detectHorizontalDragGestures(

                    onDragStart = {
                        totalDrag = 0f
                        isDragging = true
                    },

                    onHorizontalDrag = { change, dragAmount ->

                        change.consume()
                        totalDrag += dragAmount
                    },

                    onDragEnd = {

                        isDragging = false

                        val shouldResize = when (size) {

                            CardSize.LARGE ->
                                totalDrag <= -threshold

                            CardSize.SMALL ->
                                totalDrag >= threshold
                        }

                        if (shouldResize) {
                            currentOnResize()
                        }

                        totalDrag = 0f
                    },

                    onDragCancel = {
                        totalDrag = 0f
                        isDragging = false
                    }
                )
            },

        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .width(5.dp)
                .height(28.dp)
                .background(
                    color = if (isDragging) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },

                    shape = RoundedCornerShape(50)
                )
        )
    }
}
