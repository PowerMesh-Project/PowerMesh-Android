package com.xier.powermesh.ui.components

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

import com.xier.powermesh.R

@Composable
fun LanguageCard() {

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var selectedLanguage by remember {
        mutableStateOf(
            AppCompatDelegate
                .getApplicationLocales()
                .toLanguageTags()
        )
    }

    val systemDefault =
        stringResource(R.string.system_default)

    val languages = listOf(
        "" to systemDefault,
        "en" to "English",
        "zh-TW" to "繁體中文"
    )

    val currentLanguage = when {

        selectedLanguage.startsWith("zh") ->
            "繁體中文"

        selectedLanguage.startsWith("en") ->
            "English"

        else -> systemDefault
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                showDialog = true
            },

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = stringResource(R.string.language),

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = currentLanguage,

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "›",

                style =
                    MaterialTheme.typography.headlineSmall
            )
        }
    }

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text(
                    stringResource(R.string.language)
                )
            },

            text = {

                Column {

                    languages.forEach { (tag, label) ->

                        val selected = when (tag) {

                            "" -> selectedLanguage.isEmpty()

                            "en" ->
                                selectedLanguage.startsWith("en")

                            "zh-TW" ->
                                selectedLanguage.startsWith("zh")

                            else -> false
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selected,

                                    role = Role.RadioButton,

                                    onClick = {

                                        showDialog = false

                                        selectedLanguage = tag

                                        AppCompatDelegate
                                            .setApplicationLocales(
                                                LocaleListCompat
                                                    .forLanguageTags(tag)
                                            )
                                    }
                                )
                                .padding(vertical = 12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selected,
                                onClick = null
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Text(label)
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {

                    Text(
                        stringResource(R.string.cancel)
                    )
                }
            }
        )
    }
}
