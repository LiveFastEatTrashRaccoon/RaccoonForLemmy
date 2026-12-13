package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultCommentProcessorTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(FAKE_AUTH)
        }
    private val commentRepository: CommentRepository =
        mock {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val postRepository: PostRepository =
        mock {
            everySuspend { get(any(), any(), any()) } returns null
        }
    private val mainRouter: MainRouter = mock(MockMode.autoUnit)
    private val sut =
        DefaultCommentProcessor(
            identityRepository = identityRepository,
            commentRepository = commentRepository,
            postRepository = postRepository,
            mainRouter = mainRouter,
        )

    @Test
    fun `given resolve when process then result is as expected`() = runTest {
        val item =
            CommentModel(
                id = 1,
                postId = 2,
            )
        everySuspend { commentRepository.getResolved(any(), any()) } returns item
        val postItem = PostModel(id = 2)
        everySuspend { postRepository.get(id = any(), auth = any(), instance = any()) } returns postItem

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            commentRepository.getResolved(URL, FAKE_AUTH)
            postRepository.get(id = 2, auth = FAKE_AUTH)
        }
        verify {
            identityRepository.authToken
            mainRouter.openPostDetail(
                post = postItem,
                highlightCommentId = item.id,
            )
        }
    }

    @Test
    fun `given resolve and invalid parent when process then result is as expected`() = runTest {
        val item =
            CommentModel(
                id = 1,
                postId = 2,
            )
        everySuspend { commentRepository.getResolved(any(), any()) } returns item

        val res = sut.process(URL)

        assertFalse(res)
        verifySuspend {
            commentRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            identityRepository.authToken
        }
        verifyNoMoreCalls(mainRouter)
    }

    companion object {
        private const val URL = "https://example.com"
        private const val FAKE_AUTH = "auth-token"
    }
}
