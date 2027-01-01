package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunitySearchParams
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultCommunityPaginationManagerTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(AUTH_TOKEN)
        }
    private val communityRepository: CommunityRepository = mock(MockMode.autoUnit)

    private val sut =
        DefaultCommunityPaginationManager(
            identityRepository = identityRepository,
            communityRepository = communityRepository,
        )

    @Test
    fun `when reset then history is cleared and can fetch more`() = runTest {
        val specification = CommunityPaginationSpecification.Subscribed()
        sut.reset(specification)

        assertTrue(sut.canFetchMore)
        assertTrue(sut.history.isEmpty())
    }

    @Test
    fun `given subscribed spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        val specification = CommunityPaginationSpecification.Subscribed()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                params =
                CommunitySearchParams(
                    limit = 50,
                    resultType = SearchResultType.Communities,
                    sortType = specification.sortType,
                    listingType = ListingType.Subscribed,
                ),
            )
        }
    }

    @Test
    fun `given subscribed spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val specification = CommunityPaginationSpecification.Subscribed()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                params =
                CommunitySearchParams(
                    limit = 50,
                    resultType = SearchResultType.Communities,
                    sortType = specification.sortType,
                    listingType = ListingType.Subscribed,
                ),
            )
        }
    }

    @Test
    fun `given subscribed spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val specification = CommunityPaginationSpecification.Subscribed()
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            CommunitySearchParams(
                limit = 50,
                resultType = SearchResultType.Communities,
                sortType = specification.sortType,
                listingType = ListingType.Subscribed,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                params = expectedParams,
            )
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 2,
                params = expectedParams,
            )
        }
    }

    @Test
    fun `given subscribed spec when fetch all then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val specification = CommunityPaginationSpecification.Subscribed()
        sut.reset(specification)

        val items = sut.fetchAll()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            CommunitySearchParams(
                limit = 50,
                resultType = SearchResultType.Communities,
                sortType = specification.sortType,
                listingType = ListingType.Subscribed,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                params = expectedParams,
            )
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 2,
                params = expectedParams,
            )
        }
    }

    @Test
    fun `given instance spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        val otherInstance = "fake-instance"
        val specification =
            CommunityPaginationSpecification.Instance(otherInstance = otherInstance)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            communityRepository.search(
                page = 1,
                params =
                CommunitySearchParams(
                    limit = 50,
                    resultType = SearchResultType.Communities,
                    sortType = specification.sortType,
                    listingType = ListingType.Local,
                    instance = otherInstance,
                ),
            )
        }
    }

    @Test
    fun `given instance spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val otherInstance = "fake-instance"
        val specification =
            CommunityPaginationSpecification.Instance(otherInstance = otherInstance)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                page = 1,
                params =
                CommunitySearchParams(
                    instance = otherInstance,
                    limit = 50,
                    resultType = SearchResultType.Communities,
                    sortType = specification.sortType,
                    listingType = ListingType.Local,
                ),
            )
        }
    }

    @Test
    fun `given instance spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val otherInstance = "fake-instance"
        val specification =
            CommunityPaginationSpecification.Instance(otherInstance = otherInstance)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            CommunitySearchParams(
                instance = otherInstance,
                limit = 50,
                resultType = SearchResultType.Communities,
                sortType = specification.sortType,
                listingType = ListingType.Local,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                page = 1,
                params = expectedParams,
            )
            communityRepository.search(
                page = 2,
                params = expectedParams,
            )
        }
    }

    @Test
    fun `given instance spec when fetch all then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.Community(model = CommunityModel(id = idx.toLong()))
            }
        val otherInstance = "fake-instance"
        val specification =
            CommunityPaginationSpecification.Instance(otherInstance = otherInstance)
        sut.reset(specification)

        val items = sut.fetchAll()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            CommunitySearchParams(
                instance = otherInstance,
                limit = 50,
                resultType = SearchResultType.Communities,
                sortType = specification.sortType,
                listingType = ListingType.Local,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                page = 1,
                params = expectedParams,
            )
            communityRepository.search(
                page = 2,
                params = expectedParams,
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
