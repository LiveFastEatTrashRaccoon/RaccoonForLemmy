package com.livefast.eattrash.raccoonforlemmy.core.preferences.di

import com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig.AppConfigDataSource
import com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig.LocalAppConfigDataSource
import com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig.RemoteAppConfigDataSource
import com.livefast.eattrash.raccoonforlemmy.core.preferences.provider.SettingsProvider
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

@BindingContainer
@ContributesTo(AppScope::class)
object PreferencesModule {
    @Provides
    @SingleIn(AppScope::class)
    fun provideSettings(settingsProvider: SettingsProvider): Settings = settingsProvider.provide()

    @Provides
    @Named("local")
    @SingleIn(AppScope::class)
    fun provideLocalAppConfigDataSource(keyStore: TemporaryKeyStore): AppConfigDataSource =
        LocalAppConfigDataSource(keyStore = keyStore)

    @Provides
    @Named("remote")
    @SingleIn(AppScope::class)
    fun provideRemoteAppConfigDataSource(engine: HttpClientEngine, json: Json): AppConfigDataSource =
        RemoteAppConfigDataSource(engine = engine, json = json)
}
