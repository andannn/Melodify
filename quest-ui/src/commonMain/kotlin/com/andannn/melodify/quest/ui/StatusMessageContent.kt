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

@Preview(widthDp = 520, heightDp = 580)
@Composable
private fun QuestLibraryPanelPermissionRequiredPreview() {
    MelodifyTheme(darkTheme = true) {
        QuestLibraryPanel(
            uiState = QuestLibraryPanelUiState.PermissionRequired,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 520, heightDp = 580)
@Composable
private fun QuestLibraryPanelConnectingPreview() {
    MelodifyTheme(darkTheme = true) {
        QuestLibraryPanel(
            uiState = QuestLibraryPanelUiState.Connecting,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 520, heightDp = 580)
@Composable
private fun QuestLibraryPanelConnectionFailedPreview() {
    MelodifyTheme(darkTheme = true) {
        QuestLibraryPanel(
            uiState = QuestLibraryPanelUiState.ConnectionFailed,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}

@Preview(widthDp = 520, heightDp = 580)
@Composable
private fun QuestLibraryPanelReadyPreview() {
    MelodifyTheme(darkTheme = true) {
        QuestLibraryPanel(
            uiState = QuestLibraryPanelUiState.Ready,
            onRequestPermission = {},
            onRetryConnect = {},
        )
    }
}
