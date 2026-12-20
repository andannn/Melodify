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
        versionCode =
            libs.versions.app.versionCode
                .get()
                .toInt()
        versionName = libs.versions.app.versionName.get()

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
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )

            val shouldSign = project.findProperty("android.releaseSigning") == "true"
            if (shouldSign) {
                signingConfigs {
                    create("release") {
                        storeFile = file(System.getenv("SIGNING_KEYSTORE_PATH"))
                        storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                        keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                        keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
                    }
                }
                signingConfig = signingConfigs.getByName("release")
            } else {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":quest-ui"))
    implementation(project(":mobile-ui:app"))
    implementation(project(":mobile-ui:common"))
    implementation(project(":mobile-ui:feature-player"))
    implementation(project(":shared:compose:common"))
    implementation(project(":shared:compose:usecase"))
    implementation(project(":shared:domain:impl"))
    implementation(project(":shared:syncer:impl"))
    implementation(project(":shared:platform"))
    implementation(project(":shared:util:brightness"))
    implementation(project(":shared:util:immersive"))
    implementation(project(":shared:util:orientation"))
    implementation(project(":shared:util:volume"))
    implementation(project(":shared:util:media-delete"))
    implementation(project(":shared:player:impl-android"))

    implementation(libs.jetbrains.compose.material3)
    implementation(libs.jetbrains.material.icons.extended)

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
