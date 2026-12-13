package com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig

interface AppConfigDataSource {
    suspend fun get(): AppConfig

    suspend fun update(value: AppConfig)
}
