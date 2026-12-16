/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

sealed interface QuestLibraryPanelUiState {
    data object PermissionRequired : QuestLibraryPanelUiState

    data object Connecting : QuestLibraryPanelUiState

    data object ConnectionFailed : QuestLibraryPanelUiState

    data object Ready : QuestLibraryPanelUiState
}

/**
 * Spatial media library panel entry UI for the Meta Quest player.
 */
@Composable
fun QuestLibraryPanel(
    uiState: QuestLibraryPanelUiState,
    onRequestPermission: () -> Unit,
    onRetryConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        when (uiState) {
            QuestLibraryPanelUiState.PermissionRequired -> {
                StatusMessageContent(
                    title = "Storage Permission Required",
                    description = "Grant audio and video access to scan and play your local media library on Quest.",
                    actionLabel = "Grant Permission",
                    onAction = onRequestPermission,
                )
            }

            QuestLibraryPanelUiState.Connecting -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Connecting to media service...",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            QuestLibraryPanelUiState.ConnectionFailed -> {
                StatusMessageContent(
                    title = "Media Service Unavailable",
                    description = "Failed to connect to the playback service. Please try again.",
                    actionLabel = "Retry",
                    onAction = onRetryConnect,
                )
            }

            QuestLibraryPanelUiState.Ready -> {
                QuestLibraryContent(
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
