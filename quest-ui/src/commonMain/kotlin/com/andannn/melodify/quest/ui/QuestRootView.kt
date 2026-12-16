/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

sealed interface QuestRootUiState {
    data object PermissionRequired : QuestRootUiState

    data object Connecting : QuestRootUiState

    data object ConnectionFailed : QuestRootUiState

    data object Ready : QuestRootUiState
}

/**
 * Root spatial panel entry UI for the Meta Quest player.
 */
@Composable
fun QuestRootView(
    uiState: QuestRootUiState,
    onRequestPermission: () -> Unit,
    onRetryConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (uiState) {
            QuestRootUiState.PermissionRequired -> {
                StatusMessageContent(
                    title = "Storage Permission Required",
                    description = "Grant audio and video access to scan and play your local media library on Quest.",
                    actionLabel = "Grant Permission",
                    onAction = onRequestPermission,
                )
            }

            QuestRootUiState.Connecting -> {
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

            QuestRootUiState.ConnectionFailed -> {
                StatusMessageContent(
                    title = "Media Service Unavailable",
                    description = "Failed to connect to the playback service. Please try again.",
                    actionLabel = "Retry",
                    onAction = onRetryConnect,
                )
            }

            QuestRootUiState.Ready -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Melodify Quest",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Media service connected and library sync ready.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

