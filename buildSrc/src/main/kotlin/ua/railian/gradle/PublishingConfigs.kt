package ua.railian.gradle

import com.vanniktech.maven.publish.DeploymentValidation
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import com.vanniktech.maven.publish.SourcesJar
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.plugins.signing.SigningExtension
import org.jetbrains.dokka.gradle.DokkaExtension

/**
 * Configures the project for Maven Central Portal publishing using
 * `com.vanniktech.maven.publish` with Dokka Javadoc JARs and conditional GPG signing.
 *
 * Expected Gradle properties (can also be supplied via `ORG_GRADLE_PROJECT_<property>` env vars):
 * - `mavenCentralUsername`
 * - `mavenCentralPassword`
 * - `mavenCentralAutomaticRelease` (optional, defaults to `false`)
 * - `signingInMemoryKey`
 * - `signingInMemoryKeyPassword`
 * - `signingInMemoryKeyId` (optional for subkeys)
 *
 * @param groupId The group ID of the Maven publication.
 * @param modifyArtifactId A lambda function to modify the base artifact ID.
 */
fun Project.configurePublishing(
    groupId: String = project.rootProject.group.toString(),
    modifyArtifactId: String.() -> String = { this },
) {
    plugins.apply("org.jetbrains.dokka")
    plugins.apply("com.vanniktech.maven.publish")

    val resolvedArtifactId = modifyArtifactId(project.name)

    extensions.configure<DokkaExtension> {
        moduleName.set(resolvedArtifactId)
        dokkaPublications.named("html") {
            failOnWarning.set(true)
        }
        dokkaSourceSets.named("commonMain") {
            val moduleDoc = file("Module.md")
            if (moduleDoc.exists()) {
                includes.from(moduleDoc)
            }
        }
    }

    extensions.configure<MavenPublishBaseExtension> {
        coordinates(
            groupId = groupId,
            artifactId = resolvedArtifactId,
            version = project.version.toString(),
        )

        configureKotlinMultiplatformArtifacts()

        publishToMavenCentral(
            automaticRelease = isAutomaticReleaseEnabled,
            validateDeployment = DeploymentValidation.VALIDATED,
        )

        configureSigning(project)

        configurePom(
            groupId = groupId,
            artifactId = resolvedArtifactId,
            githubRepositoryName = "data-result",
        )
    }
}

private fun MavenPublishBaseExtension.configureKotlinMultiplatformArtifacts() {
    configure(
        KotlinMultiplatform(
            javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationHtml"),
            sourcesJar = SourcesJar.Sources(),
        )
    )
}

private fun MavenPublishBaseExtension.configureSigning(project: Project) {
    val isRemotePublish = project.isPublishingToMavenCentral
    if (project.hasSigningKey || isRemotePublish) {
        signAllPublications()
    }
    project.extensions.findByType(SigningExtension::class.java)
        ?.apply { isRequired = isRemotePublish }
}

private fun MavenPublishBaseExtension.configurePom(
    groupId: String,
    artifactId: String,
    githubRepositoryName: String,
) {
    pom {
        // Set the name of the project
        name.set("$groupId:$artifactId")

        // Set the URL to the GitHub repository
        url.set("https://github.com/Railian/$githubRepositoryName")
        inceptionYear.set("2024")
        description.set(
            "DataResult is a discriminated union that encapsulates a successful outcome " +
                    "with a value of type [T] or a failure with an error of type [E]."
        )

        // Define the license for the project
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }

        // Define the source control management (SCM) information
        scm {
            url.set("https://github.com/Railian/$githubRepositoryName")
            connection.set("scm:git:git://github.com/Railian/$githubRepositoryName.git")
            developerConnection.set("scm:git:ssh://git@github.com/Railian/$githubRepositoryName.git")
        }

        // Add developer information
        developers {
            developer {
                id.set("YevhenRailian")
                name.set("Yevhen Railian")
                email.set("yevhen.railian.v@gmail.com")
                url.set("https://github.com/Railian")
            }
        }
    }
}

private val Project.isAutomaticReleaseEnabled: Boolean
    get() = findProperty(MAVEN_CENTRAL_AUTOMATIC_RELEASE)
        ?.toString()?.toBooleanStrictOrNull() ?: false

private val Project.hasSigningKey: Boolean
    get() = findProperty(SIGNING_KEY_ID) != null ||
            findProperty(SIGNING_IN_MEMORY_KEY) != null

private val Project.isPublishingToMavenCentral: Boolean
    get() = gradle.startParameter.taskNames
        .any { it.contains("MavenCentral", ignoreCase = true) }

private const val MAVEN_CENTRAL_AUTOMATIC_RELEASE = "mavenCentralAutomaticRelease"
private const val SIGNING_IN_MEMORY_KEY = "signingInMemoryKey"
private const val SIGNING_KEY_ID = "signing.keyId"
