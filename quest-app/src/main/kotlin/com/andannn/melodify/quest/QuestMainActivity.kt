/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.andannn.melodify.quest.ui.QuestRootView
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme

/**
 * Entry activity for Meta Quest.
 * Will be migrated to Meta Spatial SDK SpatialActivity in Phase 1.
 */
class QuestMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MelodifyTheme {
                QuestRootView()
            }
        }
    }
}
