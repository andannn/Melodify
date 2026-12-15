/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import androidx.compose.ui.platform.ComposeView
import com.andannn.melodify.quest.ui.QuestRootView
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.meta.spatial.compose.ComposeFeature
import com.meta.spatial.compose.ComposeViewPanelRegistration
import com.meta.spatial.core.Entity
import com.meta.spatial.core.Pose
import com.meta.spatial.core.SpatialFeature
import com.meta.spatial.core.Vector3
import com.meta.spatial.runtime.ReferenceSpace
import com.meta.spatial.toolkit.AppSystemActivity
import com.meta.spatial.toolkit.DpDisplayOptions
import com.meta.spatial.toolkit.Grabbable
import com.meta.spatial.toolkit.Panel
import com.meta.spatial.toolkit.PanelRegistration
import com.meta.spatial.toolkit.QuadShapeOptions
import com.meta.spatial.toolkit.Transform
import com.meta.spatial.toolkit.UIPanelSettings
import com.meta.spatial.toolkit.Visible
import com.meta.spatial.vr.VRFeature

/**
 * Spatial entry activity for Meta Quest using Meta Spatial SDK.
 */
class QuestMainActivity : AppSystemActivity() {
    override fun registerFeatures(): List<SpatialFeature> =
        listOf(
            VRFeature(this),
            ComposeFeature(),
        )

    override fun registerPanels(): List<PanelRegistration> =
        listOf(
            ComposeViewPanelRegistration(
                registrationId = R.id.panel_quest_root,
                composeViewCreator = { _, context ->
                    ComposeView(context).apply {
                        setContent {
                            MelodifyTheme {
                                QuestRootView()
                            }
                        }
                    }
                },
                settingsCreator = { _ ->
                    UIPanelSettings(
                        shape = QuadShapeOptions(width = 1.6f, height = 1.0f),
                        display = DpDisplayOptions(width = 1280f, height = 800f),
                    )
                },
            ),
        )

    override fun onSceneReady() {
        super.onSceneReady()

        scene.setReferenceSpace(ReferenceSpace.LOCAL)
        scene.enablePassthrough(false)

        Entity.create(
            listOf(
                Panel(R.id.panel_quest_root),
                Transform(Pose(Vector3(0f, 0f, 1.8f))),
                Visible(true),
                Grabbable(),
            ),
        )
    }
}
