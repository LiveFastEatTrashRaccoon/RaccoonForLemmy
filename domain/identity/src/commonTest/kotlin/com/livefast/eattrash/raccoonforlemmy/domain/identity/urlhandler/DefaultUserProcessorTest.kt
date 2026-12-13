package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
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

class DefaultUserProcessorTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(FAKE_AUTH)
        }
    private val userRepository: UserRepository =
        mock {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val mainRouter: MainRouter = mock(MockMode.autoUnit)
    private val urlDecoder: UrlDecoder =
        mock {
            every { getUser(any()) } returns null
        }
    private val sut =
        DefaultUserProcessor(
            identityRepository = identityRepository,
            userRepository = userRepository,
            mainRouter = mainRouter,
            urlDecoder = urlDecoder,
        )

    @Test
    fun `given resolve when process then result is as expected`() = runTest {
        val item = UserModel(id = 1)
        everySuspend { userRepository.getResolved(any(), any()) } returns item

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            userRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            identityRepository.authToken
            mainRouter.openUserDetail(item)
        }
        verifyNoMoreCalls(urlDecoder)
    }

    @Test
    fun `given not resolve and valid URL when process then result is as expected`() = runTest {
        val item = UserModel(id = 1)
        every { urlDecoder.getUser(any()) } returns item

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            userRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getUser(URL)
            identityRepository.authToken
            mainRouter.openUserDetail(item)
        }
    }

    @Test
    fun `given not resolve and invalid URL when process then result is as expected`() = runTest {
        val res = sut.process(URL)

        assertFalse(res)
        verifySuspend {
            userRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getUser(URL)
            identityRepository.authToken
        }
        verifyNoMoreCalls(mainRouter)
    }

    companion object {
        private const val URL = "https://example.com"
        private const val FAKE_AUTH = "auth-token"
    }
}
