plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.serialization")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

kotlin {
    sourceSets {
        androidMain {
            dependencies {
                implementation(libs.multiplatform.settings)
                // Kept solely for one-shot migration from legacy EncryptedSharedPreferences ("secret_shared_prefs")
                implementation(libs.androidx.security.crypto)
            }
        }
        commonMain {
            dependencies {
                implementation(libs.kotlinx.coroutines)
                implementation(libs.ktor.client.core)
                implementation(libs.multiplatform.settings)

                implementation(projects.core.utils)
            }
        }
        configureEach {
            if (name == "androidHostTest") {
                dependencies {
                    implementation(libs.ktor.client.mock)
                }
            }
        }
    }
}
