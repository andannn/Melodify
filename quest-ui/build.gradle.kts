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

            implementation(project(":shared:compose:common"))
            implementation(project(":shared:compose:usecase"))
            implementation(project(":shared:compose:components:tab-content"))
            implementation(project(":shared:compose:components:play-control"))
            implementation(project(":shared:domain:api"))
        }
    }
}
