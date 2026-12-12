plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.stately.common)
            implementation(libs.androidx.navigation.compose)

            implementation(projects.core.persistence)
            implementation(projects.core.preferences)
            implementation(projects.core.resources)
            implementation(projects.domain.lemmy.data)
        }
    }
}
