plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.metro)
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

android {
    namespace = "com.livefast.eattrash.raccoonforlemmy.android"
    compileSdk {
        version =
            release(project.findProperty("android.compileSdk").toString().toInt()) {
                minorApiLevel = project.findProperty("android.compileSdkMinor").toString().toInt()
            }
    }
    defaultConfig {
        applicationId = "com.livefast.eattrash.raccoonforlemmy.android"
        minSdk {
            version = release(project.findProperty("android.minSdk").toString().toInt())
        }
        targetSdk {
            release(project.findProperty("android.targetSdk").toString().toInt())
        }
        versionCode = (project.findProperty("buildNumber") as? String)?.toInt() ?: 1
        versionName = project.findProperty("versionName") as? String ?: "1.0.0"
    }
    base.archivesName = "RaccoonForLemmy"
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        create("release") {
            storeFile = File(projectDir, "keystore.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD").orEmpty()
            keyAlias = System.getenv("KEYSTORE_ALIAS").orEmpty()
            keyPassword = System.getenv("KEY_PASSWORD").orEmpty()
        }
    }

    val isCiBuild = project.findProperty("ciBuild")?.toString()?.toBoolean() == true
    val releaseKeystoreFile = File(projectDir, "keystore.jks")
    buildTypes {
        getByName("debug") {
            resValue("string", "app_name", "Raccoon (dev)")
            applicationIdSuffix = ".dev"
        }
        getByName("release") {
            resValue("string", "app_name", "Raccoon")
            isMinifyEnabled = true
            isShrinkResources = !isCiBuild
            setProguardFiles(
                listOf(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro",
                ),
            )
            if (releaseKeystoreFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    splits {
        abi {
            isEnable = isCiBuild
            reset()
            include("arm64-v8a", "x86_64")
            isUniversalApk = true
        }
    }
    dependenciesInfo {
        includeInApk = false
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.metrox.android)
    implementation(libs.metrox.viewmodel.compose)

    implementation(projects.shared)
    implementation(projects.core.appearance)
    implementation(projects.core.utils)
    implementation(projects.core.navigation)
    implementation(projects.core.persistence)
    implementation(projects.core.resources)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}
