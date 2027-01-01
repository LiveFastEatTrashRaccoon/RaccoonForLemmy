package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserContentQueryParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserLikedPostsQueryParams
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultPostPaginationManagerUserTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(AUTH_TOKEN)
            every { cachedUser } returns UserModel(id = 1)
        }
    private val postRepository: PostRepository = mock(MockMode.autoUnit)
    private val communityRepository: CommunityRepository = mock(MockMode.autoUnit)
    private val userRepository: UserRepository = mock(MockMode.autoUnit)
    private val multiCommunityPaginator: MultiCommunityPaginator = mock(MockMode.autoUnit)
    private val notificationCenter: NotificationCenter =
        mock(MockMode.autoUnit) {
            every { subscribe(any<KClass<NotificationCenterEvent>>()) } returns MutableSharedFlow()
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

    private val sut =
        DefaultPostPaginationManager(
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            postRepository = postRepository,
            communityRepository = communityRepository,
            userRepository = userRepository,
            multiCommunityPaginator = multiCommunityPaginator,
            notificationCenter = notificationCenter,
            dispatcher = UnconfinedTestDispatcher(),
            domainBlocklistRepository = domainBlocklistRepository,
            stopWordRepository = stopWordRepository,
            userTagHelper = userTagHelper,
        )

    @Test
    fun `given user spec and no results when load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        val specification = PostPaginationSpecification.User(userId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                params =
                UserContentQueryParams(
                    limit = 20,
                    sort = specification.sortType,
                ),
            )
        }
    }

    @Test
    fun `given user spec and results when load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        val specification = PostPaginationSpecification.User(userId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                params =
                UserContentQueryParams(
                    limit = 20,
                    sort = specification.sortType,
                ),
            )
        }
    }

    @Test
    fun `given user spec and results when second load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = any(),
                params = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = 1,
                params = any(),
            )
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        val specification = PostPaginationSpecification.User(userId)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            UserContentQueryParams(
                limit = 20,
                sort = specification.sortType,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                params = expectedParams,
            )
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 2,
                params = expectedParams,
            )
        }
    }

    @Test
    fun `given votes spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                pageCursor = any(),
                params = any(),
            )
        } returns (emptyList<PostModel>() to null)
        val specification = PostPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                params =
                UserLikedPostsQueryParams(
                    limit = 20,
                    liked = specification.liked,
                    sort = specification.sortType,
                ),
            )
        }
    }

    @Test
    fun `given votes spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                pageCursor = any(),
                params = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = 1,
                pageCursor = any(),
                params = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val specification = PostPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                params =
                UserLikedPostsQueryParams(
                    limit = 20,
                    liked = specification.liked,
                    sort = specification.sortType,
                ),
            )
        }
    }

    @Test
    fun `given votes spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                pageCursor = any(),
                params = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = 1,
                pageCursor = any(),
                params = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val specification = PostPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        val expectedParams =
            UserLikedPostsQueryParams(
                limit = 20,
                liked = specification.liked,
                sort = specification.sortType,
            )
        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                params = expectedParams,
            )
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 2,
                pageCursor = PAGE_CURSOR,
                params = expectedParams,
            )
        }
    }

    @Test
    fun `given saved spec and no results when load next page then result is as expected`() = runTest {
        val userId = 1L
        every { identityRepository.cachedUser } returns UserModel(id = userId)
        everySuspend {
            userRepository.getSavedPosts(
                id = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        val specification = PostPaginationSpecification.Saved()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getSavedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                id = userId,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given saved spec and results when load next page then result is as expected`() = runTest {
        val userId = 1L
        every { identityRepository.cachedUser } returns UserModel(id = userId)
        everySuspend {
            userRepository.getSavedPosts(
                id = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getSavedPosts(
                id = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        val specification = PostPaginationSpecification.Saved()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getSavedPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given saved spec and results when second load next page then result is as expected`() = runTest {
        val userId = 1L
        every { identityRepository.cachedUser } returns UserModel(id = userId)
        everySuspend {
            userRepository.getSavedPosts(
                id = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getSavedPosts(
                id = any(),
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        val specification = PostPaginationSpecification.Saved()
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getSavedPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                sort = specification.sortType,
            )
            userRepository.getSavedPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 2,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
        private const val PAGE_CURSOR = "fake-page-cursor"
    }
}
