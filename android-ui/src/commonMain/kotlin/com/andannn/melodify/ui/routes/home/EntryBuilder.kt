/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.ui.routes.home

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.andannn.melodify.ui.Navigator
import com.andannn.melodify.ui.Screen

fun EntryProviderScope<NavKey>.homeEntryBuilder(
    navigator: Navigator,
    extraActions: @Composable RowScope.() -> Unit = {},
) {
    entry<Screen.Home> {
        HomeUiScreen(
            navigator = navigator,
            extraActions = extraActions,
        )
    }
}
