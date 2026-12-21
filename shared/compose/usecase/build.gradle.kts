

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
        namespace = "com.andannn.melodify.shared.compose.usecase"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared:domain:api"))
            api(project(":shared:compose:common"))
            api(project(":shared:compose:popup"))
            implementation(project(":shared:syncer:api"))
        }
    }
}
