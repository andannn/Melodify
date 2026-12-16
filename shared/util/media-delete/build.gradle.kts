/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("kmp.ext")
}

kmpExt {
    withAndroidTarget()
}

kotlin {
    android {
        namespace = "com.andannn.melodify.util.mediadelete"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(project(":shared:domain:api"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.napier)
        }
    }
}
