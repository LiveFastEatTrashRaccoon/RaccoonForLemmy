package com.livefast.eattrash.raccoonforlemmy.core.api.di

import com.livefast.eattrash.raccoonforlemmy.core.api.provider.DefaultServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceFactory
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.AppInfoRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.network.provideHttpClientEngine
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.logging.Logger
import kotlinx.serialization.json.Json

@BindingContainer
@ContributesTo(AppScope::class)
object ApiModule {
    @Provides
    @SingleIn(AppScope::class)
    fun httpClientEngine(): HttpClientEngine = provideHttpClientEngine()

    @Provides
    @SingleIn(AppScope::class)
    fun json(): Json = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    @Provides
    @Named("default")
    @SingleIn(AppScope::class)
    fun defaultServiceProvider(
        engine: HttpClientEngine,
        serviceFactory: ServiceFactory,
        appInfoRepository: AppInfoRepository,
        json: Json,
        logger: Logger,
    ): ServiceProvider = DefaultServiceProvider(
        factory = engine,
        serviceFactory = serviceFactory,
        appInfoRepository = appInfoRepository,
        json = json,
        logger = logger,
    )

    @Provides
    @Named("custom")
    @SingleIn(AppScope::class)
    fun customServiceProvider(
        engine: HttpClientEngine,
        serviceFactory: ServiceFactory,
        appInfoRepository: AppInfoRepository,
        json: Json,
        logger: Logger,
    ): ServiceProvider = DefaultServiceProvider(
        factory = engine,
        serviceFactory = serviceFactory,
        appInfoRepository = appInfoRepository,
        json = json,
        logger = logger,
    )
}
