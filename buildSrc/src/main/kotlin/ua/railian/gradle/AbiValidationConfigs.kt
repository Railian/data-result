package ua.railian.gradle

import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

/**
 * Enables built-in Kotlin Gradle Plugin ABI validation for all JVM and KLib targets.
 *
 * `keepLocallyUnsupportedTargets` is enabled so that CI runners on non-macOS hosts
 * (such as `ubuntu-latest`) preserve Apple target declarations from the checked-in
 * reference dumps when running `checkKotlinAbi`.
 */
@OptIn(ExperimentalAbiValidation::class)
fun KotlinMultiplatformExtension.configureAbiValidation() {
    abiValidation {
        keepLocallyUnsupportedTargets.set(true)
    }
}
