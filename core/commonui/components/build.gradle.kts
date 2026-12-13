plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.coil.compose)
                implementation(libs.compose.multiplatform.media.player)

                implementation(projects.core.appearance)
                implementation(projects.core.di.utils)
                implementation(projects.core.resources)
                implementation(projects.core.utils)
            }
        }
    }
}

spotless {
    kotlin {
        target("**/SwipeActionCard.kt")
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:content-slot-reused"
        }
    }
}
