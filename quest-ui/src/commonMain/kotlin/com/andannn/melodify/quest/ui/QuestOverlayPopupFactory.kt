/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        var visible by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            visible = true
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = onRequestDismiss,
                    ).padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.94f),
                exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.96f),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 12.dp,
                    modifier =
                        Modifier
                            .widthIn(min = 280.dp, max = 460.dp)
                            .heightIn(max = 520.dp)
                            .clickable(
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
}
