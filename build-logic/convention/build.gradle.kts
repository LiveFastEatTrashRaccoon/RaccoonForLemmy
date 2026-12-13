plugins {
    `kotlin-dsl`
}

group = "com.livefast.eattrash.raccoonforlemmy.buildlogic"

repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    compileOnly(libs.gradle)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("composeMultiplatform") {
            id = "com.livefast.eattrash.composeMultiplatform"
            implementationClass = "plugins.ComposeMultiplatformPlugin"
        }

        register("kotlinMultiplatform") {
            id = "com.livefast.eattrash.kotlinMultiplatform"
            implementationClass = "plugins.KotlinMultiplatformPlugin"
        }

        register("diPlugin") {
            id = "com.livefast.eattrash.di"
            implementationClass = "plugins.DiPlugin"
        }

        register("serializationPlugin") {
            id = "com.livefast.eattrash.serialization"
            implementationClass = "plugins.SerializationPlugin"
        }

        register("spotlessPlugin") {
            id = "com.livefast.eattrash.spotless"
            implementationClass = "plugins.SpotlessPlugin"
        }

        register("detektPlugin") {
            id = "com.livefast.eattrash.detekt"
            implementationClass = "plugins.DetektPlugin"
        }

        register("testPlugin") {
            id = "com.livefast.eattrash.test"
            implementationClass = "plugins.TestPlugin"
        }

        register("uiTestPlugin") {
            id = "com.livefast.eattrash.uiTest"
            implementationClass = "plugins.UiTestPlugin"
        }
    }
}
