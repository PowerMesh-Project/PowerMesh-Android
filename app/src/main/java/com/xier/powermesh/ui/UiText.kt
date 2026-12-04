package com.xier.powermesh.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

data class UiText(
    @StringRes val resId: Int,
    val isError: Boolean = false
) {

    @Composable
    fun asString(): String {
        return stringResource(resId)
    }
}
