/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.ui.routes.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationEventHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.andannn.melodify.domain.model.MediaItemModel
import com.andannn.melodify.shared.compose.common.Presenter
import com.andannn.melodify.shared.compose.components.play.control.ResumePointIndicatorContainer
import com.andannn.melodify.shared.compose.components.search.result.SearchResultPage
import com.andannn.melodify.shared.compose.components.tab.TabUi
import com.andannn.melodify.shared.compose.components.tab.content.TabContent
import com.andannn.melodify.shared.compose.components.tab.content.TabContentState
import com.andannn.melodify.shared.compose.components.tab.content.header.GroupKeyWithParent
import com.andannn.melodify.shared.compose.components.tab.content.retainTabContentPresenter
import com.andannn.melodify.shared.compose.components.tab.retainTabUiPresenter
import com.andannn.melodify.shared.compose.popup.LocalPopupHostState
import com.andannn.melodify.shared.compose.popup.entry.sort.rule.DefaultSortRuleSettingPopup
import com.andannn.melodify.shared.compose.popup.entry.sync.SyncStatusPopup
import com.andannn.melodify.ui.LocalWindowAdaptiveInfo
import com.andannn.melodify.ui.Navigator
import com.andannn.melodify.ui.isExpandedWidth
import io.github.andannn.popup.PopupHostState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeUiScreen(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    extraActions: @Composable RowScope.() -> Unit = {},
    presenter: Presenter<HomeLayoutState> = retainHomeLayoutPresenter(),
    popupHostState: PopupHostState = LocalPopupHostState.current,
) {
    val tabUiState = retainTabUiPresenter().present()
    val tabContentState = retainTabContentPresenter(selectedTab = tabUiState.selectedTab).present()
    val layoutState = presenter.present()
    val selectedMediaSet = layoutState.selectedMediaSet
    val selectedGroup = layoutState.selectedGroup
    val scope = rememberCoroutineScope()

    NavigationEventHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = layoutState.homeState is HomeState.Search,
    ) {
        layoutState.eventSink.invoke(HomeLayoutEvent.OnExitSearch)
    }
    NavigationEventHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = layoutState.homeState is HomeState.MultiSelecting,
    ) {
        layoutState.eventSink.invoke(HomeLayoutEvent.OnExitSelecting)
    }

    HomeScaffoldLayout(
        modifier = modifier,
        homeLayoutState = layoutState,
        extraActions = extraActions,
        onExitSelecting = {
            layoutState.eventSink.invoke(HomeLayoutEvent.OnExitSelecting)
        },
        onMultiSelectionOptionClick = {
            layoutState.eventSink.invoke(HomeLayoutEvent.OnMultiSelectionOptionClick)
        },
        onMenuSelected = { selected ->
            when (selected) {
                MenuOption.DEFAULT_SORT -> {
                    scope.launch { popupHostState.changeSortRule() }
                }

                MenuOption.RE_SYNC_ALL_MEDIA -> {
                    scope.launch { popupHostState.showSyncDialog() }
                }
            }
        },
    ) {
        when (val state = layoutState.homeState) {
            HomeState.Library,
            HomeState.MultiSelecting,
            -> {
                val windowSizeClass = LocalWindowAdaptiveInfo.current.windowSizeClass

                if (windowSizeClass.isExpandedWidth) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        HomeTabSidebar(
                            state = tabUiState,
                            onTabManagementClick = {
                                scope.launch { popupHostState.showDialog(TabManagementDialogID) }
                            },
                        )
                        VerticalDivider()
                        HomeTabContent(
                            tabContentState = tabContentState,
                            isSelectingMode = state is HomeState.MultiSelecting,
                            selectedMediaSet = selectedMediaSet,
                            selectedGroup = selectedGroup,
                            onEvent = layoutState.eventSink::invoke,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TabUi(
                            state = tabUiState,
                            onTabManagementClick = {
                                scope.launch { popupHostState.showDialog(TabManagementDialogID) }
                            },
                        )

                        HomeTabContent(
                            tabContentState = tabContentState,
                            isSelectingMode = state is HomeState.MultiSelecting,
                            selectedMediaSet = selectedMediaSet,
                            selectedGroup = selectedGroup,
                            onEvent = layoutState.eventSink::invoke,
                        )
                    }
                }
            }

            is HomeState.Search -> {
                SearchResultPage(
                    query = state.query,
                    onResultItemClick = {
                        layoutState.eventSink.invoke(
                            HomeLayoutEvent.OnSearchResultItemClick(
                                it,
                            ),
                        )
                    },
                )
            }
        }
    }

    ResumePointIndicatorContainer(
        modifier = Modifier.zIndex(1f),
    )
}

private suspend fun PopupHostState.changeSortRule() {
    showDialog(
        DefaultSortRuleSettingPopup,
    )
}

private suspend fun PopupHostState.showSyncDialog() {
    showDialog(
        SyncStatusPopup,
    )
}

@Composable
private fun HomeTabContent(
    tabContentState: TabContentState,
    isSelectingMode: Boolean,
    selectedMediaSet: Set<MediaItemModel>,
    selectedGroup: Set<GroupKeyWithParent>,
    onEvent: (HomeLayoutEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    TabContent(
        state = tabContentState,
        modifier = modifier,
        isInSelectingMode = isSelectingMode,
        selectedMediaItemSet = selectedMediaSet,
        selectedGroupSet = selectedGroup,
        onClickHeaderWhenSelecting = { selectedTab, groupKey ->
            onEvent(HomeLayoutEvent.OnClickHeaderWhenSelecting(selectedTab, groupKey))
        },
        onClickMediaItemWhenSelecting = { item ->
            onEvent(HomeLayoutEvent.OnClickMediaItemWhenSelecting(item))
        },
    )
}
