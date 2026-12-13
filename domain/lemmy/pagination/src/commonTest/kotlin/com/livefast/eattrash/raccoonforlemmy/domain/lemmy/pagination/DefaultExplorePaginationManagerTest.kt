package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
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

class DefaultExplorePaginationManagerTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(AUTH_TOKEN)
            every { cachedUser } returns UserModel(id = 1)
        }
    private val commentRepository: CommentRepository =
        mock(MockMode.autoUnit) {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val communityRepository: CommunityRepository =
        mock(MockMode.autoUnit) {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val postRepository: PostRepository =
        mock(MockMode.autoUnit) {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val userRepository: UserRepository =
        mock(MockMode.autoUnit) {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val accountRepository: AccountRepository =
        mock(MockMode.autoUnit) {
            everySuspend { getActive() } returns null
        }
    private val domainBlocklistRepository: DomainBlocklistRepository =
        mock(MockMode.autoUnit) {
            everySuspend { get(accountId = any()) } returns emptyList()
        }
    private val stopWordRepository: StopWordRepository =
        mock(MockMode.autoUnit) {
            everySuspend { get(accountId = any()) } returns emptyList()
        }
    private val userTagHelper: UserTagHelper =
        mock {
            everySuspend { any<UserModel?>().withTags() } calls { args -> args.arg<UserModel?>(0) }
        }
    private val apiConfigurationRepository: ApiConfigurationRepository =
        mock {
            every { instance } returns MutableStateFlow("instance")
        }

    private val sut =
        DefaultExplorePaginationManager(
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            commentRepository = commentRepository,
            communityRepository = communityRepository,
            postRepository = postRepository,
            userRepository = userRepository,
            domainBlocklistRepository = domainBlocklistRepository,
            stopWordRepository = stopWordRepository,
            apiConfigurationRepository = apiConfigurationRepository,
            userTagHelper = userTagHelper,
        )

    @Test
    fun `when reset then can fetch more`() = runTest {
        val specification = ExplorePaginationSpecification()
        sut.reset(specification)

        assertTrue(sut.canFetchMore)
    }

    @Test
    fun `given no results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns emptyList()
        val specification = ExplorePaginationSpecification()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = "",
            )
        }
    }

    @Test
    fun `given results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns (0..<20).map { idx -> SearchResult.Post(PostModel(id = idx.toLong())) }
        val specification = ExplorePaginationSpecification()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = "",
            )
        }
    }

    @Test
    fun `given results when second load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns (0..<20).map { idx -> SearchResult.Post(PostModel(id = idx.toLong())) }
        val specification = ExplorePaginationSpecification()
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = "",
            )
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 2,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = "",
            )
        }
    }

    @Test
    fun `given results and search query when load next page then result is as expected`() = runTest {
        val query = "text"
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns (0..<20).map { idx -> SearchResult.Post(PostModel(id = idx.toLong())) }
        val specification =
            ExplorePaginationSpecification(
                query = query,
            )
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = query,
            )
            communityRepository.getResolved(query = query, auth = AUTH_TOKEN)
        }
    }

    @Test
    fun `given results and search query and all result type when load next page then result is as expected`() =
        runTest {
            val query = "text"
            everySuspend {
                communityRepository.search(
                    query = any(),
                    auth = any(),
                    page = any(),
                    limit = any(),
                    sortType = any(),
                    listingType = any(),
                    resultType = any(),
                    instance = any(),
                    communityId = any(),
                )
            } returns emptyList()
            everySuspend {
                communityRepository.search(
                    query = any(),
                    auth = any(),
                    page = 1,
                    limit = any(),
                    sortType = any(),
                    listingType = any(),
                    resultType = any(),
                    instance = any(),
                    communityId = any(),
                )
            } returns (0..<20).map { idx -> SearchResult.Post(PostModel(id = idx.toLong())) }
            val specification =
                ExplorePaginationSpecification(
                    resultType = SearchResultType.All,
                    query = query,
                )
            sut.reset(specification)

            val items = sut.loadNextPage()

            assertEquals(20, items.size)
            assertTrue(sut.canFetchMore)

            verifySuspend {
                communityRepository.search(
                    auth = AUTH_TOKEN,
                    page = 1,
                    limit = 20,
                    listingType = specification.listingType,
                    sortType = specification.sortType,
                    communityId = null,
                    instance = null,
                    resultType = specification.resultType,
                    query = query,
                )
                commentRepository.getResolved(query = query, auth = AUTH_TOKEN)
                communityRepository.getResolved(query = query, auth = AUTH_TOKEN)
                postRepository.getResolved(query = query, auth = AUTH_TOKEN)
                userRepository.getResolved(query = query, auth = AUTH_TOKEN)
            }
        }

    @Test
    fun `given results and search query and search post title only when load next page then result is as expected`() =
        runTest {
            val query = "text 10"
            everySuspend {
                communityRepository.search(
                    query = any(),
                    auth = any(),
                    page = any(),
                    limit = any(),
                    sortType = any(),
                    listingType = any(),
                    resultType = any(),
                    instance = any(),
                    communityId = any(),
                )
            } returns emptyList()
            everySuspend {
                communityRepository.search(
                    query = any(),
                    auth = any(),
                    page = 1,
                    limit = any(),
                    sortType = any(),
                    listingType = any(),
                    resultType = any(),
                    instance = any(),
                    communityId = any(),
                )
            } returns (0..<20).map { idx -> SearchResult.Post(PostModel(id = idx.toLong(), title = "text $idx")) }
            val specification =
                ExplorePaginationSpecification(
                    resultType = SearchResultType.Posts,
                    searchPostTitleOnly = true,
                    query = query,
                )
            sut.reset(specification)

            val items = sut.loadNextPage()

            assertEquals(1, items.size)
            assertTrue(sut.canFetchMore)

            verifySuspend {
                communityRepository.search(
                    auth = AUTH_TOKEN,
                    page = 1,
                    limit = 20,
                    listingType = specification.listingType,
                    sortType = specification.sortType,
                    communityId = null,
                    instance = null,
                    resultType = specification.resultType,
                    query = query,
                )
                postRepository.getResolved(query = query, auth = AUTH_TOKEN)
            }
        }

    @Test
    fun `given results and restrict local user search when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                query = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sortType = any(),
                listingType = any(),
                resultType = any(),
                instance = any(),
                communityId = any(),
            )
        } returns
            (0..<20).map { idx ->
                SearchResult.User(
                    UserModel(
                        id = idx.toLong(),
                        host =
                        if (idx == 0) {
                            "instance"
                        } else {
                            ""
                        },
                    ),
                )
            }
        val specification =
            ExplorePaginationSpecification(
                resultType = SearchResultType.Users,
                listingType = ListingType.Local,
                restrictLocalUserSearch = true,
            )
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(1, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                listingType = specification.listingType,
                sortType = specification.sortType,
                communityId = null,
                instance = null,
                resultType = specification.resultType,
                query = "",
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
