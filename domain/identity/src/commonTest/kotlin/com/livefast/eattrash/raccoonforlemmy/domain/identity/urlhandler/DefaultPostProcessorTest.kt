package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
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

class DefaultPostProcessorTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(FAKE_AUTH)
        }
    private val postRepository: PostRepository =
        mock {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val mainRouter: MainRouter = mock(MockMode.autoUnit)
    private val urlDecoder: UrlDecoder =
        mock {
            every { getPost(any()) } returns (null to null)
        }
    private val sut =
        DefaultPostProcessor(
            identityRepository = identityRepository,
            postRepository = postRepository,
            mainRouter = mainRouter,
            urlDecoder = urlDecoder,
        )

    @Test
    fun `given resolve when process then result is as expected`() = runTest {
        val item = PostModel(id = 1)
        everySuspend { postRepository.getResolved(any(), any()) } returns item

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            postRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            identityRepository.authToken
            mainRouter.openPostDetail(item)
        }
        verifyNoMoreCalls(urlDecoder)
    }

    @Test
    fun `given not resolve and valid URL when process then result is as expected`() = runTest {
        val item = PostModel(id = 1)
        every { urlDecoder.getPost(any()) } returns (item to "")

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            postRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getPost(URL)
            identityRepository.authToken
            mainRouter.openPostDetail(item)
        }
    }

    @Test
    fun `given not resolve and invalid URL when process then result is as expected`() = runTest {
        val res = sut.process(URL)

        assertFalse(res)
        verifySuspend {
            postRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getPost(URL)
            identityRepository.authToken
        }
        verifyNoMoreCalls(mainRouter)
    }

    companion object {
        private const val URL = "https://example.com"
        private const val FAKE_AUTH = "auth-token"
    }
}
