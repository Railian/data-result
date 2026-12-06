import ua.railian.gradle.configureDetekt

plugins {
    //trick: for the same plugin versions in all submodules
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.vanniktechMavenPublish) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka)
}

subprojects {
    configureDetekt()
}
