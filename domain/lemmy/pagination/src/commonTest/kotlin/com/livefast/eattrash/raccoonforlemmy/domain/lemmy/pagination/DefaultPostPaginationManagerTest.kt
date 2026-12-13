package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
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
import dev.mokkery.verify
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
class DefaultPostPaginationManagerTest {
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
    fun `when reset then history is cleared and can fetch more`() = runTest {
        val specification = PostPaginationSpecification.Listing()
        sut.reset(specification)

        assertTrue(sut.canFetchMore)
        assertTrue(sut.history.isEmpty())
    }

    @Test
    fun `given listing spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        val specification = PostPaginationSpecification.Listing()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = specification.listingType,
                sort = specification.sortType,
                communityId = null,
                communityName = null,
            )
        }
    }

    @Test
    fun `given listing spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val specification = PostPaginationSpecification.Listing()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = specification.listingType,
                sort = specification.sortType,
                communityId = null,
                communityName = null,
            )
        }
    }

    @Test
    fun `given listing spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val specification = PostPaginationSpecification.Listing()
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = specification.listingType,
                sort = specification.sortType,
                communityId = null,
                communityName = null,
            )
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 2,
                pageCursor = PAGE_CURSOR,
                limit = 20,
                type = specification.listingType,
                sort = specification.sortType,
                communityId = null,
                communityName = null,
            )
        }
    }

    @Test
    fun `given multi community spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            multiCommunityPaginator.loadNextPage(any(), any())
        } returns emptyList()
        every { multiCommunityPaginator.canFetchMore } returns false
        val communityIds = listOf(1L)
        val specification =
            PostPaginationSpecification.MultiCommunity(communityIds = communityIds)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verify {
            multiCommunityPaginator.setCommunities(communityIds)
        }
        verifySuspend {
            multiCommunityPaginator.loadNextPage(
                auth = AUTH_TOKEN,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given multi community spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            multiCommunityPaginator.loadNextPage(any(), any())
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        every { multiCommunityPaginator.canFetchMore } returns true
        val communityIds = listOf(1L)
        val specification =
            PostPaginationSpecification.MultiCommunity(communityIds = communityIds)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verify {
            multiCommunityPaginator.setCommunities(communityIds)
        }
        verifySuspend {
            multiCommunityPaginator.loadNextPage(
                auth = AUTH_TOKEN,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given multi community spec and results when second load next page then result is as expected`() = runTest {
        var invokeCount = 0
        everySuspend {
            multiCommunityPaginator.loadNextPage(any(), any())
        } calls {
            val res =
                if (invokeCount == 0) {
                    (0..<20).map { idx ->
                        PostModel(id = idx.toLong())
                    }
                } else {
                    emptyList()
                }
            invokeCount++
            res
        }
        every { multiCommunityPaginator.canFetchMore } calls {
            invokeCount == 0
        }
        val communityIds = listOf(1L)
        val specification =
            PostPaginationSpecification.MultiCommunity(communityIds = communityIds)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verify {
            multiCommunityPaginator.setCommunities(communityIds)
        }
        verifySuspend(VerifyMode.exactly(2)) {
            multiCommunityPaginator.loadNextPage(
                auth = AUTH_TOKEN,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given community spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        val communityId = 1L
        val specification = PostPaginationSpecification.Community(communityId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                sort = specification.sortType,
                communityId = communityId,
            )
        }
    }

    @Test
    fun `given community spec searching and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                auth = any(),
                communityId = any(),
                page = any(),
                sortType = any(),
                resultType = any(),
                query = any(),
            )
        } returns emptyList()
        val communityId = 1L
        val searchText = "query"
        val specification =
            PostPaginationSpecification.Community(id = communityId, query = searchText)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
                sortType = specification.sortType,
                resultType = SearchResultType.Posts,
                query = searchText,
            )
        }
    }

    @Test
    fun `given community spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val communityId = 1L
        val specification = PostPaginationSpecification.Community(communityId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                sort = specification.sortType,
                communityId = communityId,
            )
        }
    }

    @Test
    fun `given community spec searching and results when load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                auth = any(),
                communityId = any(),
                page = any(),
                sortType = any(),
                resultType = any(),
                query = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                auth = any(),
                communityId = any(),
                page = 1,
                sortType = any(),
                resultType = any(),
                query = any(),
            )
        } returns (0..<20).map { idx -> SearchResult.Post(model = PostModel(id = idx.toLong())) }
        val communityId = 1L
        val searchText = "query"
        val specification =
            PostPaginationSpecification.Community(id = communityId, query = searchText)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            communityRepository.search(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
                sortType = specification.sortType,
                resultType = SearchResultType.Posts,
                query = searchText,
            )
        }
    }

    @Test
    fun `given community spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val communityId = 1L
        val specification = PostPaginationSpecification.Community(communityId)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                sort = specification.sortType,
                communityId = communityId,
            )
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 2,
                pageCursor = PAGE_CURSOR,
                limit = 20,
                sort = specification.sortType,
                communityId = communityId,
            )
        }
    }

    @Test
    fun `given community spec searching and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            communityRepository.search(
                auth = any(),
                communityId = any(),
                page = any(),
                sortType = any(),
                resultType = any(),
                query = any(),
            )
        } returns emptyList()
        everySuspend {
            communityRepository.search(
                auth = any(),
                communityId = any(),
                page = 1,
                sortType = any(),
                resultType = any(),
                query = any(),
            )
        } returns (0..<20).map { idx -> SearchResult.Post(model = PostModel(id = idx.toLong())) }
        val communityId = 1L
        val searchText = "query"
        val specification =
            PostPaginationSpecification.Community(id = communityId, query = searchText)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            communityRepository.search(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
                sortType = specification.sortType,
                resultType = SearchResultType.Posts,
                query = searchText,
            )
            communityRepository.search(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 2,
                sortType = specification.sortType,
                resultType = SearchResultType.Posts,
                query = searchText,
            )
        }
    }

    @Test
    fun `given user spec and no results when load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                otherInstance = any(),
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
                limit = 20,
                sort = specification.sortType,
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
                limit = any(),
                sort = any(),
                otherInstance = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
                otherInstance = any(),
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
                limit = 20,
                sort = specification.sortType,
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
                limit = any(),
                sort = any(),
                otherInstance = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getPosts(
                id = userId,
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
                otherInstance = any(),
            )
        } returns (0..<20).map { idx -> PostModel(id = idx.toLong()) }
        val specification = PostPaginationSpecification.User(userId)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                sort = specification.sortType,
            )
            userRepository.getPosts(
                id = userId,
                auth = AUTH_TOKEN,
                page = 2,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given votes spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                liked = any(),
                pageCursor = any(),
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
                limit = 20,
                liked = specification.liked,
                sort = specification.sortType,
                pageCursor = null,
            )
        }
    }

    @Test
    fun `given votes spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                liked = any(),
                pageCursor = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
                liked = any(),
                pageCursor = any(),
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
                limit = 20,
                liked = specification.liked,
                sort = specification.sortType,
                pageCursor = null,
            )
        }
    }

    @Test
    fun `given votes spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                liked = any(),
                pageCursor = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            userRepository.getLikedPosts(
                auth = any(),
                page = 1,
                limit = any(),
                sort = any(),
                liked = any(),
                pageCursor = any(),
            )
        } returns ((0..<20).map { idx -> PostModel(id = idx.toLong()) } to PAGE_CURSOR)
        val specification = PostPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                liked = specification.liked,
                sort = specification.sortType,
                pageCursor = null,
            )
            userRepository.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 2,
                limit = 20,
                liked = specification.liked,
                sort = specification.sortType,
                pageCursor = PAGE_CURSOR,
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

    @Test
    fun `when extract and restore state then result is as expected`() {
        val state = sut.extractState()

        sut.restoreState(state)

        val res = sut.extractState()
        assertEquals(state, res)
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
        private const val PAGE_CURSOR = "fake-page-cursor"
    }
}
