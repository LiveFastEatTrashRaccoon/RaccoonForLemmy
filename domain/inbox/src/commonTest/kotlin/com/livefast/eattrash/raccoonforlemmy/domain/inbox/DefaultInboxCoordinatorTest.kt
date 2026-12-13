package com.livefast.eattrash.raccoonforlemmy.domain.inbox

import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.DefaultInboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.usecase.GetUnreadItemsUseCase
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultInboxCoordinatorTest {
    private val identityRepository =
        mock<IdentityRepository>(MockMode.autoUnit) {
            every { isLogged } returns MutableStateFlow(true)
            every { authToken } returns MutableStateFlow("fake-token")
        }
    private val getUnreadItemsUseCase =
        mock<GetUnreadItemsUseCase>(MockMode.autoUnit) {
            everySuspend { getUnreadReplies() } returns 0
            everySuspend { getUnreadMentions() } returns 0
            everySuspend { getUnreadMessages() } returns 0
        }

    private val sut =
        DefaultInboxCoordinator(
            identityRepository = identityRepository,
            getUnreadItemsUseCase = getUnreadItemsUseCase,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `when set unread only then value is updated`() = runTest {
        val resBefore = sut.unreadOnly.value
        sut.setUnreadOnly(!resBefore)

        val resAfter = sut.unreadOnly.value
        assertNotEquals(resBefore, resAfter)
    }

    @Test
    fun `when send event then value is updated`() = runTest {
        val evt = InboxCoordinator.Event.Refresh
        launch {
            sut.sendEvent(evt)
        }

        sut.events.test {
            val item = awaitItem()
            assertEquals(evt, item)
        }
    }
}
