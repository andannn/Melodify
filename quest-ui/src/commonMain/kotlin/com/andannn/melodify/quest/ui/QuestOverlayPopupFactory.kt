/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.andannn.popup.PopupEntry
import io.github.andannn.popup.PopupFactory
import io.github.andannn.popup.PopupFactoryProvider
import io.github.andannn.popup.PopupFactoryScope

/**
 * Renders popups as an in-panel Compose overlay instead of a native Android Dialog window.
 * Meta Spatial SDK panels run inside a presentation WindowContext (type 2037), where creating a
 * standard type-2 Dialog window throws an IllegalArgumentException.
 */
internal class QuestOverlayPopupFactoryProvider : PopupFactoryProvider {
    override fun create(entry: PopupEntry<*>): PopupFactory = QuestOverlayPopupFactory(entry = entry)
}

private data class QuestOverlayPopupFactory(
    private val entry: PopupEntry<*>,
) : PopupFactory {
    @Composable
    override fun PopupFactoryScope.Content() {
        val scrimInteraction = remember { MutableInteractionSource() }
        val cardInteraction = remember { MutableInteractionSource() }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = onRequestDismiss,
                    ).padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier.clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {},
                    ),
            ) {
                entry.Content(
                    onAction = { onPerformAction(it) },
                )
            }
        }
    }
}
