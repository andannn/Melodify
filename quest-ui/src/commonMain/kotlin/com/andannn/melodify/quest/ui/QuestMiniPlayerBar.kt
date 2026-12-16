/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andannn.melodify.domain.model.PlayerState
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.components.play.control.PlayerUiEvent
import com.andannn.melodify.shared.compose.components.play.control.PlayerUiState

@Composable
internal fun QuestMiniPlayerBar(
    playerUiState: PlayerUiState,
    activeSidePanel: QuestSidePanel,
    onToggleSidePanel: (QuestSidePanel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = playerUiState as? PlayerUiState.Active
    QuestMiniPlayerBarContent(
        title = active?.mediaItem?.name ?: "Nothing Playing",
        isPlaying = active?.playerState == PlayerState.PLAYING,
        progress = active?.progress ?: 0f,
        controlsEnabled = active != null,
        activeSidePanel = activeSidePanel,
        onPrevious = { active?.eventSink?.invoke(PlayerUiEvent.OnPreviousButtonClick) },
        onPlayPause = { active?.eventSink?.invoke(PlayerUiEvent.OnPlayButtonClick) },
        onNext = { active?.eventSink?.invoke(PlayerUiEvent.OnNextButtonClick) },
        onToggleSidePanel = onToggleSidePanel,
        modifier = modifier,
    )
}

@Composable
internal fun QuestMiniPlayerBarContent(
    title: String,
    isPlaying: Boolean,
    progress: Float,
    controlsEnabled: Boolean,
    activeSidePanel: QuestSidePanel,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleSidePanel: (QuestSidePanel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp),
            )
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = controlsEnabled,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                        )
                    }

                    FilledIconButton(
                        onClick = onPlayPause,
                        enabled = controlsEnabled,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                        )
                    }

                    IconButton(
                        onClick = onNext,
                        enabled = controlsEnabled,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconToggleButton(
                        checked = activeSidePanel == QuestSidePanel.Lyrics,
                        onCheckedChange = { checked ->
                            onToggleSidePanel(if (checked) QuestSidePanel.Lyrics else QuestSidePanel.None)
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Lyrics",
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconToggleButton(
                        checked = activeSidePanel == QuestSidePanel.Queue,
                        onCheckedChange = { checked ->
                            onToggleSidePanel(if (checked) QuestSidePanel.Queue else QuestSidePanel.None)
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Queue",
                        )
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 1280, heightDp = 96)
@Composable
private fun QuestMiniPlayerBarPreview() {
    MelodifyTheme {
        QuestMiniPlayerBarContent(
            title = "Nocturne Op. 9 No. 2 - Frédéric Chopin",
            isPlaying = true,
            progress = 0.42f,
            controlsEnabled = true,
            activeSidePanel = QuestSidePanel.Queue,
            onPrevious = {},
            onPlayPause = {},
            onNext = {},
            onToggleSidePanel = {},
        )
    }
}
