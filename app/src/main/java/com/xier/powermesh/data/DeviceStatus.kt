package com.xier.powermesh.data

enum class DeviceStatus {

    LOCAL,

    ONLINE,

    IDLE,

    OFFLINE
}

fun DeviceInfo.getStatus(
    now: Long = System.currentTimeMillis(),
    rules: DeviceStatusRules =
        DeviceStatusSettings.rules.value
): DeviceStatus {

    if (isLocal) {
        return DeviceStatus.LOCAL
    }

    val elapsed =
        (now - lastUpdated).coerceAtLeast(0L)

    return when {

        elapsed < rules.onlineThreshold * 1000L -> {
            DeviceStatus.ONLINE
        }

        elapsed < rules.offlineThreshold * 1000L -> {
            DeviceStatus.IDLE
        }

        else -> {
            DeviceStatus.OFFLINE
        }
    }
}

fun DeviceInfo.getLastSeen(
    now: Long = System.currentTimeMillis()
): String {

    if (isLocal) {
        return "This device"
    }

    val seconds =
        ((now - lastUpdated) / 1000L)
            .coerceAtLeast(0L)

    return when {

        seconds < 10 ->
            "Just now"

        seconds < 60 ->
            "${seconds}s ago"

        seconds < 3600 ->
            "${seconds / 60}m ago"

        seconds < 86400 ->
            "${seconds / 3600}h ago"

        else ->
            "${seconds / 86400}d ago"
    }
}