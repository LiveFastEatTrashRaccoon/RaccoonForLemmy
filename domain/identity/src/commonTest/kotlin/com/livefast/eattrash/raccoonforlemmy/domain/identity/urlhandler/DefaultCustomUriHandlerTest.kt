package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import androidx.compose.ui.platform.UriHandler
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.CustomTabsHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultCustomUriHandlerTest {
    private val fallbackHandler: UriHandler = mock(MockMode.autoUnit)
    private val settingsRepository: SettingsRepository =
        mock {
            every { currentSettings } returns MutableStateFlow(SettingsModel())
        }
    private val communityProcessor: CommunityProcessor =
        mock {
            everySuspend { process(any()) } returns false
        }
    private val userProcessor: UserProcessor =
        mock {
            everySuspend { process(any()) } returns false
        }
    private val postProcessor: PostProcessor =
        mock {
            everySuspend { process(any()) } returns false
        }
    private val commentProcessor: CommentProcessor =
        mock {
            everySuspend { process(any()) } returns false
        }
    private val mainRouter: MainRouter = mock(MockMode.autoUnit)
    private val customTabsHelper: CustomTabsHelper = mock(MockMode.autoUnit)
    private val sut =
        DefaultCustomUriHandler(
            fallbackHandler = fallbackHandler,
            settingsRepository = settingsRepository,
            communityProcessor = communityProcessor,
            userProcessor = userProcessor,
            postProcessor = postProcessor,
            commentProcessor = commentProcessor,
            mainRouter = mainRouter,
            customTabsHelper = customTabsHelper,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `given community recognized when process then interactions are expected`() {
        everySuspend { communityProcessor.process(any()) } returns true

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
        }
        verifyNoMoreCalls(
            userProcessor,
            postProcessor,
            commentProcessor,
            fallbackHandler,
            mainRouter,
            customTabsHelper,
        )
    }

    @Test
    fun `given user recognized when process then interactions are expected`() {
        everySuspend { userProcessor.process(any()) } returns true

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
        }
        verifyNoMoreCalls(
            postProcessor,
            commentProcessor,
            fallbackHandler,
            mainRouter,
            customTabsHelper,
        )
    }

    @Test
    fun `given post recognized when process then interactions are expected`() {
        everySuspend { postProcessor.process(any()) } returns true

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
            postProcessor.process(URL)
        }
        verifyNoMoreCalls(
            commentProcessor,
            fallbackHandler,
            mainRouter,
            customTabsHelper,
        )
    }

    @Test
    fun `given comment recognized when process then interactions are expected`() {
        everySuspend { commentProcessor.process(any()) } returns true

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
            postProcessor.process(URL)
            commentProcessor.process(URL)
        }
        verifyNoMoreCalls(
            fallbackHandler,
            mainRouter,
            customTabsHelper,
        )
    }

    @Test
    fun `given not recognized and open external browser when process then interactions are expected`() {
        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
            postProcessor.process(URL)
            commentProcessor.process(URL)
        }
        verify {
            fallbackHandler.openUri(URL)
        }
        verifyNoMoreCalls(mainRouter, customTabsHelper)
    }

    @Test
    fun `given not recognized and open internal WebView when process then interactions are expected`() {
        every { settingsRepository.currentSettings } returns
            MutableStateFlow(SettingsModel(urlOpeningMode = 0))

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
            postProcessor.process(URL)
            commentProcessor.process(URL)
        }
        verify {
            mainRouter.openWebInternal(URL)
        }
        verifyNoMoreCalls(fallbackHandler, customTabsHelper)
    }

    @Test
    fun `given not recognized and open custom tabs when process then interactions are expected`() {
        every { settingsRepository.currentSettings } returns
            MutableStateFlow(SettingsModel(urlOpeningMode = 2))

        sut.openUri(URL)

        verifySuspend {
            communityProcessor.process(URL)
            userProcessor.process(URL)
            postProcessor.process(URL)
            commentProcessor.process(URL)
        }
        verify {
            customTabsHelper.handle(URL)
        }
        verifyNoMoreCalls(fallbackHandler, mainRouter)
    }

    companion object {
        private const val URL = "https://example.com"
    }
}
