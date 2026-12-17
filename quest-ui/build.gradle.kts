/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    id("kmp.ext")
}

kmpExt {
    withAndroidTarget()
}

kotlin {
    android {
        namespace = "com.andannn.melodify.quest.ui"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.material.icons.extended)
            implementation(libs.popuphost)

            implementation(project(":shared:compose:common"))
            implementation(project(":shared:compose:usecase"))
            implementation(project(":shared:compose:popup:dialog:common"))
            implementation(project(":shared:compose:popup:dialog:entry:option"))
            implementation(project(":shared:compose:popup:dialog:entry:sort-rule"))
            implementation(project(":shared:compose:popup:dialog:entry:alert"))
            implementation(project(":shared:compose:popup:dialog:entry:sync"))
            implementation(project(":shared:compose:popup:dialog:entry:play-list"))
            implementation(project(":shared:compose:popup:snack-bar"))
            implementation(project(":shared:compose:components:tab"))
            implementation(project(":shared:compose:components:tab-management"))
            implementation(project(":shared:compose:components:tab-selector"))
            implementation(project(":shared:compose:components:tab-content"))
            implementation(project(":shared:compose:components:play-control"))
            implementation(project(":shared:compose:components:queue"))
            implementation(project(":shared:compose:components:lyrics"))
            implementation(project(":shared:domain:api"))
            implementation(project(":shared:util:volume"))
        }
    }
}
