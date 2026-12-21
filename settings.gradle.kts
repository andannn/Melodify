pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Melodify"

include(":android-app")
include(":android-ui")

include(":quest-app")
include(":quest-ui")

include(":shared:compose:resource")
include(":shared:compose:common")
include(":shared:compose:popup")
include(":shared:compose:usecase")
include(":shared:compose:components:tab")
include(":shared:compose:components:lyrics")
include(":shared:compose:components:queue")
include(":shared:compose:components:search")
include(":shared:compose:components:library-item")
include(":shared:compose:components:library-detail")
include(":shared:compose:components:play-control")
include(":shared:compose:components:tab-content")
include(":shared:compose:components:tab-management")
include(":shared:compose:components:tab-selector")

include(":shared:domain:api")
include(":shared:domain:impl")

include(":shared:player:common")
include(":shared:player:sleep-timer")
include(":shared:player:impl-android")

include(":shared:datastore")
include(":shared:database")

include(":shared:network:common")
include(":shared:network:service:lrclib")

include(":shared:syncer:api")
include(":shared:syncer:impl")
include(":shared:syncer:scanner:api")
include(":shared:syncer:scanner:common")
include(":shared:syncer:scanner:impl-local")

include(":shared:platform")
