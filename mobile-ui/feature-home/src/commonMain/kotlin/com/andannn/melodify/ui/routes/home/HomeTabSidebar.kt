/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.ui.routes.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.andannn.melodify.shared.compose.common.getCategoryResource
import com.andannn.melodify.shared.compose.components.tab.TabUiEvent
import com.andannn.melodify.shared.compose.components.tab.TabUiState

/**
 * Vertical text-only tab sidebar for expanded-width screens, matching the style of [TabUi].
 */
@Composable
internal fun HomeTabSidebar(
    state: TabUiState,
    onTabManagementClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = state.tabList
    val selectedIndex = state.selectedIndex

    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .width(188.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            IconButton(onClick = onTabManagementClick) {
                Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = "Manage tabs",
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val label = getCategoryResource(item)
                Surface(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            state.eventSink.invoke(TabUiEvent.OnClickTab(index))
                        } else {
                            state.eventSink.invoke(TabUiEvent.OnShowTabOption(item))
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            Color.Transparent
                        },
                    contentColor =
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}
