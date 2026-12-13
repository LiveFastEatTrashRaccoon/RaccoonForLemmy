package com.livefast.eattrash.raccoonforlemmy.unit.drawer.cache

import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationSpecification
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultSubscriptionsCacheTest {
    private val identityRepository = mock<IdentityRepository>()
    private val communityPaginationManager = mock<CommunityPaginationManager>()

    private val sut =
        DefaultSubscriptionsCache(
            identityRepository = identityRepository,
            communityPaginationManager = communityPaginationManager,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `when initial then state is as expected`() = runTest {
        val state = sut.state.value

        assertEquals(SubscriptionsCacheState.Loading, state)
    }

    @Test
    fun `when initialized then state is as expected`() = runTest {
        val communityId = 1L
        every { identityRepository.isLogged } returns MutableStateFlow(true)
        everySuspend {
            communityPaginationManager.reset(any())
        } returns Unit
        everySuspend {
            communityPaginationManager.fetchAll()
        } returns listOf(CommunityModel(id = communityId))

        launch {
            delay(DELAY)
            sut.initialize()
        }

        sut.state.filterIsInstance<SubscriptionsCacheState.Loaded>().test {
            val item = awaitItem()
            assertEquals(1, item.communities.size)
            assertEquals(communityId, item.communities.first().id)
        }

        verifySuspend {
            communityPaginationManager.reset(
                matches { it is CommunityPaginationSpecification.Subscribed },
            )
            communityPaginationManager.fetchAll()
        }
    }

    companion object {
        private val DELAY = 250.milliseconds
    }
}
