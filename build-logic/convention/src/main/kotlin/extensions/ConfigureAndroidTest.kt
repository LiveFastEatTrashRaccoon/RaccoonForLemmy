package extensions

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import utils.getBundle
import utils.getLibrary
import utils.libs

internal fun Project.configureTestAndroid(extension: KotlinMultiplatformExtension) {
    extension.apply {
        sourceSets.apply {
            commonTest {
                dependencies {
                    implementation(kotlin("test"))
                    implementation(libs.getBundle("coroutines-test"))
                }
            }

            configureEach {
                when (name) {
                    "androidHostTest", "androidDeviceTest" -> {
                        dependencies {
                            implementation(kotlin("test-junit"))
                            implementation(libs.getLibrary("mockk"))
                            implementation(project(":core:testutils"))
                        }
                    }
                }
            }

            maybeCreate("androidDeviceTest").dependencies {
                implementation(libs.getLibrary("compose-ui-test"))
                implementation(libs.getLibrary("compose-ui-test-manifest"))
                implementation(libs.getLibrary("androidx-test-ext-junit"))
                implementation(libs.getLibrary("androidx-test-runner"))
                implementation(libs.getLibrary("mockk-android"))
            }
        }
    }
}

internal fun Project.configureTestAndroidLibrary(target: KotlinMultiplatformAndroidLibraryTarget) {
    target.apply {
        withHostTest { }
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
}
