package com.livefast.eattrash.raccoonforlemmy.unit.drawer.cache

import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationSpecification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSubscriptionsCache(
    private val identityRepository: IdentityRepository,
    private val communityPaginationManager: CommunityPaginationManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SubscriptionsCache {
    override val state = MutableStateFlow<SubscriptionsCacheState>(SubscriptionsCacheState.Loading)

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    override suspend fun initialize() {
        identityRepository.isLogged
            .onEach {
                refresh()
            }.launchIn(scope)
    }

    private suspend fun refresh() {
        communityPaginationManager.reset(CommunityPaginationSpecification.Subscribed())
        val res = communityPaginationManager.fetchAll()
        state.update {
            SubscriptionsCacheState.Loaded(
                communities = res,
            )
        }
    }
}
