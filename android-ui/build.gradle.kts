plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
    id("kmp.ext")
}

kmpExt {
    withAndroidTarget()
}

kotlin {
    android {
        namespace = "com.andannn.melodify.android.ui"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.jetbrains.compose.material3.adaptive)
            api(libs.navigation3.runtime)
            api(project(":shared:compose:common"))
            api(project(":shared:compose:usecase"))
            api(project(":shared:compose:popup"))
            api(project(":shared:platform"))

            implementation(libs.navigation3.ui)
            implementation(libs.coil3.compose)

            implementation(project(":shared:syncer:api"))

            implementation(project(":shared:compose:components:lyrics"))
            implementation(project(":shared:compose:components:queue"))
            implementation(project(":shared:compose:components:play-control"))
            implementation(project(":shared:compose:components:tab-management"))
            implementation(project(":shared:compose:components:tab-selector"))
            implementation(project(":shared:compose:components:tab"))
            implementation(project(":shared:compose:components:tab-content"))
            implementation(project(":shared:compose:components:search"))
            implementation(project(":shared:compose:components:library-item"))
            implementation(project(":shared:compose:components:library-detail"))
        }

        androidMain.dependencies {
            implementation(project(":shared:player:impl-android"))
            implementation(libs.androidx.media3.ui.compose)
            implementation(libs.androidx.palette)
            implementation(libs.material.color.utilities.android)
        }
    }
}
