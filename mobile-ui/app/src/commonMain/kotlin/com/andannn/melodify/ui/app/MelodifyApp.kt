/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.ui.app

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.andannn.melodify.shared.compose.common.LocalNavigationRequestEventSink
import com.andannn.melodify.shared.compose.common.NavigationRequestEventSink
import com.andannn.melodify.ui.LaunchNavigationRequestHandlerEffect
import com.andannn.melodify.ui.LocalWindowAdaptiveInfo
import com.andannn.melodify.ui.RootNavigator
import com.andannn.melodify.ui.Screen
import com.andannn.melodify.ui.buildSavedStateConfiguration
import com.andannn.melodify.ui.player.rememberPlayerProviderNavEntryDecorator
import com.andannn.melodify.ui.routes.home.homeEntryBuilder
import com.andannn.melodify.ui.routes.library.libraryEntryBuilder

@Composable
fun MelodifyApp(
    modifier: Modifier = Modifier,
    extraHomeActions: @Composable RowScope.() -> Unit = {},
) {
    val backStack = rememberNavBackStack(buildSavedStateConfiguration(), Screen.Home)
    val navigator = retain { RootNavigator() }

    DisposableEffect(backStack) {
        navigator.backStack = backStack

        onDispose {
            navigator.backStack = null
        }
    }

    val navigatorEventSink =
        retain {
            NavigationRequestEventSink()
        }

    LaunchNavigationRequestHandlerEffect(
        navigator = navigator,
        eventSink = navigatorEventSink,
    )

    val adaptiveInfo = currentWindowAdaptiveInfoV2()

    CompositionLocalProvider(
        LocalNavigationRequestEventSink provides navigatorEventSink,
        LocalWindowAdaptiveInfo provides adaptiveInfo,
    ) {
        NavDisplay(
            modifier = modifier,
            backStack = backStack,
            sceneStrategies =
                listOf(
                    DialogSceneStrategy(),
                    SinglePaneSceneStrategy(),
                ),
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberRetainedValueStoreNavEntryDecorator(),
                    rememberPopupControllerNavEntryDecorator(),
                    rememberSnackBarControllerNavEntryDecorator(),
                    rememberPlayerProviderNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    homeEntryBuilder(
                        navigator = navigator,
                        extraActions = extraHomeActions,
                    )
                    libraryEntryBuilder(navigator)
                },
        )
    }
}
