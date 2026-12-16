package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme

@Composable
internal fun StatusMessageContent(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onAction) {
            Text(text = actionLabel)
        }
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun QuestRootViewPermissionRequiredPreview() {
    MelodifyTheme {
        QuestRootView(
            uiState = QuestRootUiState.PermissionRequired,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun QuestRootViewConnectingPreview() {
    MelodifyTheme {
        QuestRootView(
            uiState = QuestRootUiState.Connecting,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun QuestRootViewConnectionFailedPreview() {
    MelodifyTheme {
        QuestRootView(
            uiState = QuestRootUiState.ConnectionFailed,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun QuestRootViewReadyPreview() {
    MelodifyTheme {
        QuestRootView(
            uiState = QuestRootUiState.Ready,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}
