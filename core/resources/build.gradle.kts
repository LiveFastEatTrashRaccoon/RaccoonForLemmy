plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(libs.compose.components.resources)

                implementation(libs.kodein)

                implementation(projects.core.di)
            }
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.livefast.eattrash.raccoonforlemmy.core.resources"
    nameOfResClass = "CoreRes"
}
