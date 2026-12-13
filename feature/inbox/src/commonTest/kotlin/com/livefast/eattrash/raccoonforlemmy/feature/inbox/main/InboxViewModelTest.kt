package com.livefast.eattrash.raccoonforlemmy.feature.inbox.main

import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModelTest {
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val userRepository = mock<UserRepository>(MockMode.autoUnit)
    private val inboxCoordinator =
        mock<InboxCoordinator>(MockMode.autoUnit) {
            every { unreadReplies } returns MutableStateFlow(0)
            every { unreadMentions } returns MutableStateFlow(0)
            every { unreadMessages } returns MutableStateFlow(0)
            every { totalUnread } returns MutableStateFlow(0)
        }
    private val settingsRepository =
        mock<SettingsRepository>(MockMode.autoUnit) {
            every { currentSettings } returns MutableStateFlow(SettingsModel())
        }
    private val notificationChannel = Channel<NotificationCenterEvent.ResetInbox>()
    private val notificationCenter =
        mock<NotificationCenter>(MockMode.autoUnit) {
            every { subscribe(NotificationCenterEvent.ResetInbox::class) } returns notificationChannel.receiveAsFlow()
        }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun createSut(
        isLogged: Boolean,
        defaultInboxType: Int = 0,
        unreadCounts: UnreadCounts = UnreadCounts(),
    ): InboxViewModel {
        every { identityRepository.isLogged } returns MutableStateFlow(isLogged)
        if (isLogged) {
            every { identityRepository.authToken } returns MutableStateFlow(AUTH_TOKEN)
        }
        every { settingsRepository.currentSettings } returns
            MutableStateFlow(
                SettingsModel(defaultInboxType = defaultInboxType),
            )
        every { inboxCoordinator.unreadReplies } returns MutableStateFlow(unreadCounts.replies)
        every { inboxCoordinator.unreadMentions } returns MutableStateFlow(unreadCounts.mentions)
        every { inboxCoordinator.unreadMessages } returns MutableStateFlow(unreadCounts.messages)
        every { inboxCoordinator.totalUnread } returns MutableStateFlow(unreadCounts.total)

        return InboxViewModel(
            identityRepository = identityRepository,
            userRepository = userRepository,
            coordinator = inboxCoordinator,
            settingsRepository = settingsRepository,
            notificationCenter = notificationCenter,
        )
    }

    @Test
    fun `given not logged when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = false)

        assertEquals(false, sut.uiState.value.isLogged)
    }

    @Test
    fun `given logged and default unread only when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = true, defaultInboxType = 0)

        assertTrue(sut.uiState.value.isLogged == true)
        assertTrue(sut.uiState.value.unreadOnly)
    }

    @Test
    fun `given logged and default not unread only when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = true, defaultInboxType = 1)

        assertTrue(sut.uiState.value.isLogged == true)
        assertFalse(sut.uiState.value.unreadOnly)
    }

    @Test
    fun `given logged with unreads when initialized then state is as expected`() = runTest {
        val sut =
            createSut(
                isLogged = true,
                defaultInboxType = 1,
                unreadCounts = UnreadCounts(replies = 1, mentions = 2, messages = 3),
            )

        assertTrue(sut.uiState.value.isLogged == true)
        assertEquals(1, sut.uiState.value.unreadReplies)
        assertEquals(2, sut.uiState.value.unreadMentions)
        assertEquals(3, sut.uiState.value.unreadMessages)
    }

    @Test
    fun `when change inbox read only intent received then interactions and state are as expected`() = runTest {
        val sut = createSut(isLogged = true, defaultInboxType = 0)

        sut.reduce(InboxMviModel.Intent.ChangeInboxType(unreadOnly = false))

        assertFalse(sut.uiState.value.unreadOnly)
        verify {
            inboxCoordinator.setUnreadOnly(false)
        }
    }

    @Test
    fun `when mark all as read intent received then interactions are as expected`() = runTest {
        val sut =
            createSut(
                isLogged = true,
                defaultInboxType = 1,
                unreadCounts = UnreadCounts(replies = 1, mentions = 2, messages = 3, total = 1),
            )

        sut.effects.test {
            sut.reduce(InboxMviModel.Intent.ReadAll)

            val item = awaitItem()
            assertEquals(InboxMviModel.Effect.Refresh, item)
            val item2 = awaitItem()
            assertEquals(InboxMviModel.Effect.ReadAllInboxSuccess, item2)
        }

        verifySuspend {
            userRepository.readAll(AUTH_TOKEN)
            inboxCoordinator.sendEvent(InboxCoordinator.Event.Refresh)
        }
    }

    @Test
    fun `when change section intent received then state is as expected`() = runTest {
        val sut = createSut(isLogged = true, defaultInboxType = 1)
        val section = InboxSection.Mentions

        sut.reduce(InboxMviModel.Intent.ChangeSection(section))

        assertEquals(section, sut.uiState.value.section)
    }

    private data class UnreadCounts(
        val replies: Int = 0,
        val mentions: Int = 0,
        val messages: Int = 0,
        val total: Int = 0,
    )

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
