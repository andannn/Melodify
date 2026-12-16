/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andannn.melodify.shared.compose.components.tab.management.TabManagementUi
import io.github.andannn.popup.DialogFactoryProvider
import io.github.andannn.popup.PopupEntryProviderScope
import io.github.andannn.popup.PopupId

internal data object QuestTabManagementDialogID : PopupId<Any>

internal fun PopupEntryProviderScope<PopupId<*>>.addQuestTabManagementDialogEntry() {
    entry(
        dialogId = QuestTabManagementDialogID,
        metadata = DialogFactoryProvider.metadata(),
    ) { _, _ ->
        Surface(
            modifier =
                Modifier
                    .widthIn(min = 360.dp, max = 560.dp)
                    .heightIn(max = 520.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
        ) {
            TabManagementUi(modifier = Modifier.fillMaxWidth())
        }
    }
}
