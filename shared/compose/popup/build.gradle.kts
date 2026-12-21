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
        namespace = "com.andannn.melodify.shared.compose.popup"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.popuphost)
            implementation(project(":shared:compose:common"))
            implementation(project(":shared:domain:api"))
            implementation(project(":shared:syncer:api"))
        }
    }
}
