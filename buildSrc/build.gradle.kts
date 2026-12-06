plugins {
    `kotlin-dsl`
    `kotlin-dsl-precompiled-script-plugins`
}

repositories {
    mavenCentral()
    gradlePluginPortal() // To use 'maven-publish' and 'signing' plugins in our own plugin
}

dependencies {
    implementation(gradleApi())
    val kotlinVersion = libs.versions.kotlin.get()
    implementation(kotlin("gradle-plugin", version = kotlinVersion))
    val detektVersion = libs.versions.detekt.get()
    implementation("io.gitlab.arturbosch.detekt:detekt-gradle-plugin:$detektVersion")
    val dokkaVersion = libs.versions.dokka.get()
    implementation("org.jetbrains.dokka:dokka-gradle-plugin:$dokkaVersion")
    val mavenPublishVersion = libs.versions.vanniktech.maven.publish.get()
    implementation("com.vanniktech:gradle-maven-publish-plugin:$mavenPublishVersion")
}
