/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andannn.melodify.shared.compose.common.LocalNavigationRequestEventSink
import com.andannn.melodify.shared.compose.common.NavigationRequestEventSink
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.components.lyrics.Lyrics
import com.andannn.melodify.shared.compose.components.queue.PlayQueue
import com.andannn.melodify.shared.compose.components.tab.TabUi
import com.andannn.melodify.shared.compose.components.tab.content.TabContent
import com.andannn.melodify.shared.compose.components.tab.content.retainTabContentPresenter
import com.andannn.melodify.shared.compose.components.tab.retainTabUiPresenter
import com.andannn.melodify.shared.compose.popup.LocalPopupHostState
import com.andannn.melodify.shared.compose.popup.entry.alert.alertDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.option.addMediaOptionDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.play.list.addToPlayListDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.play.list.newPlayListDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.sort.rule.addChangeSortRuleDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.sort.rule.defaultSortRuleSettingDialogEntry
import com.andannn.melodify.shared.compose.popup.entry.sync.syncStatusDialogEntry
import com.andannn.melodify.shared.compose.popup.snackbar.LocalSnackBarController
import com.andannn.melodify.shared.compose.popup.snackbar.SnackBarController
import com.andannn.melodify.shared.compose.popup.snackbar.rememberAndSetupSnackBarHostState
import io.github.andannn.popup.PopupHost
import io.github.andannn.popup.PopupHostState
import io.github.andannn.popup.entryProvider
import kotlinx.coroutines.launch

enum class QuestSidePanel {
    None,
    Queue,
    Lyrics,
}

/**
 * Spatial media library content for Meta Quest driven by the same customizable Tabs as the Android app.
 */
@Composable
fun QuestLibraryContent(
    modifier: Modifier = Modifier,
) {
    val navigationEventSink = remember { NavigationRequestEventSink() }
    val popupHostState = remember { PopupHostState() }
    val snackBarController = remember { SnackBarController() }
    val snackbarHostState = rememberAndSetupSnackBarHostState(snackBarController)

    CompositionLocalProvider(
        LocalNavigationRequestEventSink provides navigationEventSink,
        LocalPopupHostState provides popupHostState,
        LocalSnackBarController provides snackBarController,
    ) {
        val tabUiState = retainTabUiPresenter().present()
        val tabContentState = retainTabContentPresenter(selectedTab = tabUiState.selectedTab).present()
        var activeSidePanel by rememberSaveable { mutableStateOf(QuestSidePanel.None) }
        val scope = rememberCoroutineScope()

        Box(modifier = modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            ) { innerPadding ->
                QuestLibraryLayout(
                    activeSidePanel = activeSidePanel,
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    mainContent = {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TabUi(
                                state = tabUiState,
                                onTabManagementClick = {
                                    scope.launch { popupHostState.showDialog(QuestTabManagementDialogID) }
                                },
                            )

                            TabContent(
                                state = tabContentState,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    },
                    sidePanelContent = { panel ->
                        when (panel) {
                            QuestSidePanel.Queue -> PlayQueue(modifier = Modifier.fillMaxSize())
                            QuestSidePanel.Lyrics -> Lyrics(modifier = Modifier.fillMaxSize())
                            QuestSidePanel.None -> Unit
                        }
                    },
                )
            }

            PopupHost(
                popupHostState = popupHostState,
                popupFactoryProvider =
                    listOf(
                        QuestOverlayPopupFactoryProvider(),
                    ),
                entryProvider =
                    entryProvider {
                        addMediaOptionDialogEntry()
                        addQuestTabManagementDialogEntry()
                        addChangeSortRuleDialogEntry()
                        newPlayListDialogEntry()
                        addToPlayListDialogEntry()
                        alertDialogEntry()
                        defaultSortRuleSettingDialogEntry()
                        syncStatusDialogEntry()
                    },
            )
        }
    }
}

@Composable
internal fun QuestLibraryLayout(
    activeSidePanel: QuestSidePanel,
    mainContent: @Composable () -> Unit,
    sidePanelContent: @Composable (QuestSidePanel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            mainContent()
        }

        if (activeSidePanel != QuestSidePanel.None) {
            VerticalDivider()
            Surface(
                modifier = Modifier.width(360.dp).fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                sidePanelContent(activeSidePanel)
            }
        }
    }
}

@Preview(widthDp = 520, heightDp = 580)
@Composable
private fun QuestLibraryLayoutPreview() {
    MelodifyTheme(darkTheme = true) {
        QuestLibraryLayout(
            activeSidePanel = QuestSidePanel.None,
            mainContent = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tab Content",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            },
            sidePanelContent = {},
        )
    }
}
