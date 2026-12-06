


}
},

dismissButton = {

    TextButton(
        onClick = {
            showReset = false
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

@Composable
private fun RequestResultCard(
    title: String,
    value: String,
    snapshot: RequestSnapshot
) {

    val hasResult =
        snapshot.timestamp > 0

    val success =
        snapshot.error == null &&
                snapshot.statusCode?.let {
                    it in 200..299
                } == true

    val statusColor = when {

        !hasResult ->
            MaterialTheme.colorScheme.onSurfaceVariant

        success ->
            Color(0xFF4CAF50)

        else ->
            MaterialTheme.colorScheme.error
    }

    val statusText = stringResource(
        when {

            !hasResult -> R.string.request_ready

            success -> R.string.request_success

            else -> R.string.request_failed
        }
    )

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    title,
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.small
                ) {

                    Text(
                        text = statusText,
                        color = statusColor,

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),

                        style =
                            MaterialTheme.typography.labelMedium
                    )
                }
            }

            SelectionContainer {

                Text(
                    value,

                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace
                        )
                )
            }
        }
    }
}

private fun prettyJson(value: String): String {

    return runCatching {

        JSONObject(value).toString(4)

    }.getOrDefault(value)
}

