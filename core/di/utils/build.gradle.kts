plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.core.appearance)
                implementation(projects.core.navigation)
                implementation(projects.core.notifications)
                implementation(projects.core.persistence)
                implementation(projects.core.preferences)
                implementation(projects.core.resources)
                implementation(projects.core.utils)

                implementation(projects.domain.identity)
            }
        }
    }
}

spotless {
    kotlin {
        target("**/LocalUiDeps.kt", "**/ProvideAppCompositionLocals.kt")
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:compositionlocal-allowlist"
        }
    }
}
