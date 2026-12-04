package com.xier.powermesh.data

enum class CardSize(
    val span: Int
) {
    SMALL(1),
    LARGE(2)
}

data class DeviceLayout(
    val deviceId: String,
    val order: Int,
    val size: CardSize = CardSize.LARGE
)