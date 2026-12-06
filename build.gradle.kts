import ua.railian.gradle.Version
import ua.railian.gradle.configureDetekt
import ua.railian.gradle.loadLocalProperties

plugins {
    //trick: for the same plugin versions in all submodules
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka) apply false
}

group = "io.github.railian.data"

subprojects {
    configureDetekt()
    loadLocalProperties()
    group = rootProject.group
    version = Version(
        name = "0.3.0-alpha06",
        isSnapshot = false,
    )
}
