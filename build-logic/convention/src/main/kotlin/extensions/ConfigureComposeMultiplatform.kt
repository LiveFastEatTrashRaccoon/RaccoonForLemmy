package extensions

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import utils.getBundle
import utils.getLibrary
import utils.libs

internal fun Project.configureComposeMultiplatform(extension: KotlinMultiplatformExtension) =
    extension.apply {
        sourceSets.apply {
            commonMain {
                dependencies {
                    implementation(libs.getBundle("compose-ui"))
                    implementation(libs.getLibrary("androidx-lifecycle-viewmodel-compose"))
                    implementation(libs.getLibrary("compose-navigationevent"))
                }
            }
        }
    }
