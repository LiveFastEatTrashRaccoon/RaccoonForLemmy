plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

kotlin {
    sourceSets {
        androidMain {
            dependencies {
                implementation(libs.coil.compose)
            }
        }
        commonMain {
            dependencies {
                implementation(libs.calf)

                implementation(projects.core.appearance)
                implementation(projects.core.di.utils)
                implementation(projects.core.commonui.components)
                implementation(projects.core.markdown)
                implementation(projects.core.navigation)
                implementation(projects.core.persistence)
                implementation(projects.core.resources)
                implementation(projects.core.utils)

                implementation(projects.domain.lemmy.data)
            }
        }
    }
}
