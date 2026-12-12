plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
    id("com.livefast.eattrash.detekt")
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.livefast.eattrash.raccoonforlemmy.core.resources"
    nameOfResClass = "CoreRes"
}
