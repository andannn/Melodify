plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("kmp.ext")
    alias(libs.plugins.room3)
    alias(libs.plugins.ksp)
}

kmpExt {
    withAndroidTarget {
        enableHostTest = false
        enableDeviceTest = true
        includeDeviceTestToCommonTest = true
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    android {
        namespace = "com.andannn.melodify.ui.database"
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.androidx.sqlite.api)
            implementation(project(":shared:platform"))
            implementation(libs.room3.runtime)
            implementation(libs.room3.paging)
            implementation(libs.okio)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.room3.runtime)
        }
        commonTest.dependencies {
            implementation(libs.room3.testing)
            implementation(libs.okio)
        }
    }
}

dependencies {
    add("kspAndroid", libs.room3.compiler)
}
