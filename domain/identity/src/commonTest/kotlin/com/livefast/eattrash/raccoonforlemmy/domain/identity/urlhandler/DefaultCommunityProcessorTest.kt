package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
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

class DefaultCommunityProcessorTest {
    private val identityRepository: IdentityRepository =
        mock {
            every { authToken } returns MutableStateFlow(FAKE_AUTH)
        }
    private val communityRepository: CommunityRepository =
        mock {
            everySuspend { getResolved(any(), any()) } returns null
        }
    private val mainRouter: MainRouter = mock(MockMode.autoUnit)
    private val urlDecoder: UrlDecoder =
        mock {
            every { getCommunity(any()) } returns null
        }
    private val sut =
        DefaultCommunityProcessor(
            identityRepository = identityRepository,
            communityRepository = communityRepository,
            mainRouter = mainRouter,
            urlDecoder = urlDecoder,
        )

    @Test
    fun `given resolve when process then result is as expected`() = runTest {
        val item = CommunityModel(id = 1)
        everySuspend { communityRepository.getResolved(any(), any()) } returns item

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            communityRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            identityRepository.authToken
            mainRouter.openCommunityDetail(item)
        }
        verifyNoMoreCalls(urlDecoder)
    }

    @Test
    fun `given not resolve and valid URL when process then result is as expected`() = runTest {
        val item = CommunityModel(id = 1)
        every { urlDecoder.getCommunity(any()) } returns item

        val res = sut.process(URL)

        assertTrue(res)
        verifySuspend {
            communityRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getCommunity(URL)
            identityRepository.authToken
            mainRouter.openCommunityDetail(item)
        }
    }

    @Test
    fun `given not resolve and invalid URL when process then result is as expected`() = runTest {
        val res = sut.process(URL)

        assertFalse(res)
        verifySuspend {
            communityRepository.getResolved(URL, FAKE_AUTH)
        }
        verify {
            urlDecoder.getCommunity(URL)
            identityRepository.authToken
        }
        verifyNoMoreCalls(mainRouter)
    }

    companion object {
        private const val URL = "https://example.com"
        private const val FAKE_AUTH = "auth-token"
    }
}
