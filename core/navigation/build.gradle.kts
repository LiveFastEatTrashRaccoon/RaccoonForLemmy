plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.test")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
    id("com.livefast.eattrash.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.stately.common)

            implementation(projects.core.persistence)
            implementation(projects.core.preferences)
            implementation(projects.core.resources)
            implementation(projects.core.utils)
            implementation(projects.domain.lemmy.data)
        }
    }
}
