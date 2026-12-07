package ua.railian.gradle

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.ReturnValueCheckerMode
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

/**
 * Configures the Kotlin Multiplatform library project with various targets including
 * JVM, Android Native, iOS, WatchOS, tvOS, macOS, Linux, Windows, JS and WebAssembly.
 */
fun KotlinMultiplatformExtension.configureTargets(
    moduleName: String? = null,
) {
    // JVM target
    jvm {
        compilerOptions {
            // Set the JVM target version to 1.8
            jvmTarget.set(JvmTarget.JVM_1_8)
            moduleName?.let(this.moduleName::set)
        }
    }

    // Android Native targets
    androidNativeArm32() // Android ARM32
    androidNativeArm64() // Android ARM64
    androidNativeX86() // Android x86
    androidNativeX64() // Android x64

    // iOS targets
    iosArm64() // iOS ARM64
    iosX64() // iOS x64
    iosSimulatorArm64() // iOS simulator ARM64

    // WatchOS targets
    watchosArm64() // WatchOS ARM64
    watchosDeviceArm64() // WatchOS device ARM64
    watchosSimulatorArm64() // WatchOS simulator ARM64

    // tvOS targets
    tvosArm64() // tvOS ARM64
    tvosSimulatorArm64() // tvOS simulator ARM64

    // macOS targets
    macosArm64() // macOS ARM64

    // Linux targets
    linuxArm64() // Linux ARM64
    linuxX64() // Linux x64

    // Windows target
    mingwX64() // Windows x64 (MinGW)

    // JavaScript (JS) targets
    js {
        moduleName?.let(outputModuleName::set)
        browser() // web browsers
        nodejs()  // Node.js
    }

    // WebAssembly (Wasm) JS targets
    wasmJs {
        moduleName?.let(outputModuleName::set)
        browser() // web browsers
        nodejs() // Node.js
    }

    configureAbiValidation()
    configureReturnValueChecker()
}

@OptIn(ExperimentalAbiValidation::class)
fun KotlinMultiplatformExtension.configureAbiValidation() {
    abiValidation { keepLocallyUnsupportedTargets.set(true) }
}

@OptIn(ExperimentalKotlinGradlePluginApi::class)
private fun KotlinMultiplatformExtension.configureReturnValueChecker() {
    returnValueCheckerMode.set(ReturnValueCheckerMode.Full)
}
