/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andannn.melodify.shared.compose.components.tab.management.TabManagementUi
import com.andannn.melodify.shared.compose.components.tab.selector.TabSelector
import com.andannn.melodify.shared.compose.components.tab.selector.retainTabSelectorPresenter
import io.github.andannn.popup.PopupEntryProviderScope
import io.github.andannn.popup.PopupId

internal data object QuestTabManagementDialogID : PopupId<Any>

internal fun PopupEntryProviderScope<PopupId<*>>.addQuestTabManagementDialogEntry() {
    entry(
        dialogId = QuestTabManagementDialogID,
        metadata = emptyMap(),
    ) { _, _ ->
        Surface(
            modifier =
                Modifier
                    .widthIn(min = 420.dp, max = 640.dp)
                    .heightIn(min = 420.dp, max = 640.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabManagementUi(modifier = Modifier.weight(2f))

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()

                TabSelector(
                    modifier = Modifier.weight(3f),
                    state = retainTabSelectorPresenter().present(),
                )
            }
        }
    }
}
