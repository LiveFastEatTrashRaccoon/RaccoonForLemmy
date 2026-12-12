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

                implementation(projects.core.appearance)
                implementation(projects.core.di.utils)
                implementation(projects.core.resources)
                implementation(projects.core.utils)
            }
        }
    }
}
