package extensions

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import utils.getBundle
import utils.libs

internal fun Project.configureUiTest(extension: KotlinMultiplatformExtension) =
    extension.apply {
        sourceSets.apply {
            configureEach {
                if (name == "androidHostTest") {
                    dependencies {
                        implementation(libs.getBundle("compose-test"))
                    }
                }
            }
        }
    }
