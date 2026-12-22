package com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@Named("local")
@ContributesBinding(AppScope::class)
@Inject
class LocalAppConfigDataSource(private val keyStore: TemporaryKeyStore) : AppConfigDataSource {
    override suspend fun get(): AppConfig = AppConfig(
        version = keyStore.get(key = getKey("version"), default = 0),
    )

    override suspend fun update(value: AppConfig) {
        keyStore.save(key = getKey("version"), value = value.version)
    }

    private fun getKey(segment: String) = "$PREFIX.$segment"

    companion object {
        private const val PREFIX = "AppConfig"
    }
}
