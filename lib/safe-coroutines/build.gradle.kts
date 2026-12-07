import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import ua.railian.gradle.configurePublishing
import ua.railian.gradle.configureTargets

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    explicitApi = ExplicitApiMode.Strict

    configureTargets(moduleName = "data-result-safe-coroutines")

    sourceSets {
        commonMain.dependencies {
            api(projects.lib.safe)
            api(projects.lib.coreCoroutines)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

configurePublishing(
    modifyArtifactId = { "data-result-safe-coroutines" },
)
