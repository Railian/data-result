enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "data-result"

include(":lib:core")
include(":lib:core-coroutines")

include(":lib:base")
include(":lib:base-coroutines")

include(":lib:safe")
include(":lib:safe-coroutines")
