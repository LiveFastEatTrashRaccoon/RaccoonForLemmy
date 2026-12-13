package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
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
class DefaultCommentPaginationManagerTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(AUTH_TOKEN)
            every { cachedUser } returns UserModel(id = 1)
        }
    private val commentRepository: CommentRepository = mock(MockMode.autoUnit)
    private val userRepository: UserRepository = mock(MockMode.autoUnit)
    private val notificationCenter: NotificationCenter =
        mock(MockMode.autoUnit) {
            every { subscribe(any<KClass<NotificationCenterEvent>>()) } returns MutableSharedFlow()
        }
    private val userTagHelper: UserTagHelper =
        mock {
            everySuspend { any<UserModel?>().withTags() } calls { args -> args.arg<UserModel?>(0) }
        }

    private val sut =
        DefaultCommentPaginationManager(
            identityRepository = identityRepository,
            commentRepository = commentRepository,
            userRepository = userRepository,
            notificationCenter = notificationCenter,
            userTagHelper = userTagHelper,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `when reset then history is cleared and can fetch more`() = runTest {
        val specification = CommentPaginationSpecification.Replies()
        sut.reset(specification)

        assertTrue(sut.canFetchMore)
    }

    @Test
    fun `given replies spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            commentRepository.getAll(
                auth = any(),
                page = any(),
                postId = any(),
                limit = any(),
                type = any(),
                sort = any(),
                maxDepth = any(),
            )
        } returns emptyList()
        val postId = 1L
        val specification = CommentPaginationSpecification.Replies(postId = postId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            commentRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                postId = postId,
                limit = 20,
                type = specification.listingType ?: ListingType.All,
                sort = specification.sortType,
                maxDepth = 6,
            )
        }
    }

    @Test
    fun `given replies spec and results when load next page then result is as expected`() = runTest {
        val postId = 1L
        everySuspend {
            commentRepository.getAll(
                auth = any(),
                page = any(),
                postId = any(),
                limit = any(),
                type = any(),
                sort = any(),
                maxDepth = any(),
            )
        } returns emptyList()
        everySuspend {
            commentRepository.getAll(
                auth = any(),
                page = 1,
                postId = any(),
                limit = any(),
                type = any(),
                sort = any(),
                maxDepth = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "", postId = postId) }
        val specification = CommentPaginationSpecification.Replies(postId = postId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            commentRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                postId = postId,
                limit = 20,
                type = specification.listingType ?: ListingType.All,
                sort = specification.sortType,
                maxDepth = 6,
            )
        }
    }

    @Test
    fun `given replies spec and results when second load next page then result is as expected`() = runTest {
        val postId = 1L
        everySuspend {
            commentRepository.getAll(
                auth = any(),
                page = any(),
                postId = any(),
                limit = any(),
                type = any(),
                sort = any(),
                maxDepth = any(),
            )
        } returns emptyList()
        everySuspend {
            commentRepository.getAll(
                auth = any(),
                page = 1,
                postId = any(),
                limit = any(),
                type = any(),
                sort = any(),
                maxDepth = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "", postId = postId) }
        val specification = CommentPaginationSpecification.Replies(postId = postId)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            commentRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                postId = postId,
                limit = 20,
                type = specification.listingType ?: ListingType.All,
                sort = specification.sortType,
                maxDepth = 6,
            )
            commentRepository.getAll(
                auth = AUTH_TOKEN,
                page = 2,
                postId = postId,
                limit = 20,
                type = specification.listingType ?: ListingType.All,
                sort = specification.sortType,
                maxDepth = 6,
            )
        }
    }

    @Test
    fun `given users spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
                username = any(),
                otherInstance = any(),
            )
        } returns emptyList()
        val userId = 1L
        val specification = CommentPaginationSpecification.User(id = userId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given user spec and resultswhen load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
                username = any(),
                otherInstance = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getComments(
                auth = any(),
                page = 1,
                id = any(),
                limit = any(),
                sort = any(),
                username = any(),
                otherInstance = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.User(id = userId)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given user spec and results when second load next page then result is as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userRepository.getComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
                username = any(),
                otherInstance = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getComments(
                auth = any(),
                page = 1,
                id = any(),
                limit = any(),
                sort = any(),
                username = any(),
                otherInstance = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.User(id = userId)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
            userRepository.getComments(
                auth = AUTH_TOKEN,
                page = 2,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given votes spec and no results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedComments(
                auth = any(),
                page = any(),
                liked = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        val specification = CommentPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getLikedComments(
                auth = AUTH_TOKEN,
                page = 1,
                liked = specification.liked,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given votes spec and results when load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedComments(
                auth = any(),
                page = any(),
                liked = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getLikedComments(
                auth = any(),
                page = 1,
                liked = any(),
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getLikedComments(
                auth = AUTH_TOKEN,
                page = 1,
                liked = specification.liked,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given votes spec and results when second load next page then result is as expected`() = runTest {
        everySuspend {
            userRepository.getLikedComments(
                auth = any(),
                page = any(),
                liked = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getLikedComments(
                auth = any(),
                page = 1,
                liked = any(),
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.Votes(liked = true)
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getLikedComments(
                auth = AUTH_TOKEN,
                page = 1,
                liked = specification.liked,
                limit = 20,
                sort = specification.sortType,
            )
            userRepository.getLikedComments(
                auth = AUTH_TOKEN,
                page = 2,
                liked = specification.liked,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given saved spec and no results when load next page then result is as expected`() = runTest {
        val userId = 1L
        every { identityRepository.cachedUser } returns UserModel(id = userId)
        everySuspend {
            userRepository.getSavedComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        val specification = CommentPaginationSpecification.Saved()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertTrue(items.isEmpty())
        verifySuspend {
            userRepository.getSavedComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    @Test
    fun `given saved spec and results when load next page then result is as expected`() = runTest {
        val userId = 1L
        every { identityRepository.cachedUser } returns UserModel(id = userId)
        everySuspend {
            userRepository.getSavedComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getSavedComments(
                auth = any(),
                page = 1,
                id = any(),
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.Saved()
        sut.reset(specification)

        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            userRepository.getSavedComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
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
            userRepository.getSavedComments(
                auth = any(),
                page = any(),
                id = any(),
                limit = any(),
                sort = any(),
            )
        } returns emptyList()
        everySuspend {
            userRepository.getSavedComments(
                auth = any(),
                page = 1,
                id = any(),
                limit = any(),
                sort = any(),
            )
        } returns (0..<20).map { idx -> CommentModel(id = idx.toLong(), text = "") }
        val specification = CommentPaginationSpecification.Saved()
        sut.reset(specification)

        sut.loadNextPage()
        val items = sut.loadNextPage()

        assertEquals(20, items.size)
        assertFalse(sut.canFetchMore)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            userRepository.getSavedComments(
                auth = AUTH_TOKEN,
                page = 1,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
            userRepository.getSavedComments(
                auth = AUTH_TOKEN,
                page = 2,
                id = userId,
                limit = 20,
                sort = specification.sortType,
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
