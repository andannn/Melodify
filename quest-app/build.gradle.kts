/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    namespace = "com.andannn.melodify.quest"

    defaultConfig {
        applicationId = "com.andannn.melodify.quest"
        versionCode = 1
        versionName = "0.1.0"

        compileSdk =
            libs.versions.android.compileSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":quest-ui"))
    implementation(project(":shared:compose:common"))
    implementation(project(":shared:compose:usecase"))
    implementation(project(":shared:domain:impl"))
    implementation(project(":shared:syncer:impl"))
    implementation(project(":shared:platform"))
    implementation(project(":shared:util:volume"))
    implementation(project(":shared:util:media-delete"))
    implementation(project(":shared:player:impl-android"))

    implementation(libs.jetbrains.compose.material3)

    implementation(project.dependencies.platform(libs.koin.bom))
    implementation(libs.koin.android)

    implementation(libs.napier)

    implementation(libs.androidx.media3.ui.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(libs.meta.spatial.sdk)
    implementation(libs.meta.spatial.sdk.toolkit)
    implementation(libs.meta.spatial.sdk.vr)
    implementation(libs.meta.spatial.sdk.compose)
}
