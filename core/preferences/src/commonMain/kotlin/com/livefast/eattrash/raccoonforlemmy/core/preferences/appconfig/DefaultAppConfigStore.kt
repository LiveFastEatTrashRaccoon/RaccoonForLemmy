package com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAppConfigStore(
    @Named("local") private val localDataSource: AppConfigDataSource,
    @Named("remote") private val remoteDataSource: AppConfigDataSource,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppConfigStore {
    override val appConfig = MutableStateFlow(AppConfig())
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    override fun initialize() {
        scope.launch {
            val localValue = localDataSource.get()
            appConfig.update { localValue }

            val remoteValue = remoteDataSource.get()
            localDataSource.update(remoteValue)
            appConfig.update { remoteValue }
        }
    }
}
