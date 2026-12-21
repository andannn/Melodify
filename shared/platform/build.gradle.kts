plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    id("kmp.ext")
}

kmpExt {
    withAndroidTarget {
        enableDeviceTest = true
    }
}

kotlin {
    android {
        namespace = "com.andannn.melodify.core.platform"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(project(":shared:domain:api"))
            implementation(libs.androidx.activity.compose)
        }
    }
}
