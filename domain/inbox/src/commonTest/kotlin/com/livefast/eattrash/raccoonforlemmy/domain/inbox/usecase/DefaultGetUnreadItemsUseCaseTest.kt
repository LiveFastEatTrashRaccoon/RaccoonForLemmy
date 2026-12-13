package com.livefast.eattrash.raccoonforlemmy.domain.inbox.usecase

import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PrivateMessageModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PrivateMessageRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultGetUnreadItemsUseCaseTest {
    private val identityRepository =
        mock<IdentityRepository>(MockMode.autoUnit) {
            every { authToken } returns MutableStateFlow("fake-token")
        }
    private val userRepository = mock<UserRepository>(MockMode.autoUnit)
    private val messageRepository = mock<PrivateMessageRepository>(MockMode.autoUnit)

    private val sut =
        DefaultGetUnreadItemsUseCase(
            identityRepository = identityRepository,
            userRepository = userRepository,
            messageRepository = messageRepository,
        )

    @Test
    fun `when get unread replies then result is as expected`() = runTest {
        everySuspend { userRepository.getReplies(any(), any(), any()) } returns
            listOf(
                PersonMentionModel(
                    post = PostModel(),
                    creator = UserModel(),
                    comment = CommentModel(),
                    community = CommunityModel(),
                ),
            )

        val res = sut.getUnreadReplies()

        assertEquals(1, res)
        verifySuspend {
            userRepository.getReplies(auth = "fake-token", page = 1, limit = any())
        }
    }

    @Test
    fun `when get unread mentions then result is as expected`() = runTest {
        everySuspend { userRepository.getMentions(any(), any(), any()) } returns
            listOf(
                PersonMentionModel(
                    post = PostModel(),
                    creator = UserModel(),
                    comment = CommentModel(),
                    community = CommunityModel(),
                ),
            )

        val res = sut.getUnreadMentions()

        assertEquals(1, res)
        verifySuspend {
            userRepository.getMentions(auth = "fake-token", page = 1, limit = any())
        }
    }

    @Test
    fun `when get unread messages then result is as expected`() = runTest {
        val fakeMessage =
            PrivateMessageModel(
                creator = UserModel(id = 1),
                recipient = UserModel(id = 2),
            )
        everySuspend { messageRepository.getAll(any(), any(), any()) } returns listOf(fakeMessage)

        val res = sut.getUnreadMessages()

        assertEquals(1, res)
        verifySuspend {
            messageRepository.getAll(auth = "fake-token", page = 1, limit = any())
        }
    }
}
