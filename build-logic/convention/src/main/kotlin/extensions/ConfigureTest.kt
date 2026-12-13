package extensions

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import utils.getBundle
import utils.libs

internal fun Project.configureTest(extension: KotlinMultiplatformExtension) =
    extension.apply {
        sourceSets.apply {
            commonTest {
                dependencies {
                    implementation(kotlin("test"))
                    implementation(libs.getBundle("coroutines-test"))
                }
            }
        }
    }

internal fun configureCommonTestAndroidLibrary(target: KotlinMultiplatformAndroidLibraryTarget) =
    target.apply {
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
