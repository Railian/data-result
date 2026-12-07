import ua.railian.gradle.configureDetekt

plugins {
    //trick: for the same plugin versions in all submodules
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.vanniktechMavenPublish) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka)
}

dependencies {
    dokka(projects.lib.core)
    dokka(projects.lib.coreCoroutines)
    dokka(projects.lib.base)
    dokka(projects.lib.baseCoroutines)
    dokka(projects.lib.safe)
    dokka(projects.lib.safeCoroutines)
}

subprojects {
    configureDetekt()
}
