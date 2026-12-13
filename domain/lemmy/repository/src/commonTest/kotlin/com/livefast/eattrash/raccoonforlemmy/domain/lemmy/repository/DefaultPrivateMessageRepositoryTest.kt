package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PrivateMessagesResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PrivateMessageServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DefaultPrivateMessageRepositoryTest {
    private val privateMessageServiceV3 = mock<PrivateMessageServiceV3>()
    private val v3Services =
        mock<V3> {
            every { privateMessages } returns privateMessageServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }

    private val sut =
        DefaultPrivateMessageRepository(
            services = serviceProvider,
        )

    @Test
    fun `given no results when get all then result and interactions are as expected`() = runTest {
        val creatorId = 1L
        everySuspend {
            privateMessageServiceV3.getAll(
                auth = any(),
                authHeader = any(),
                page = any(),
                creatorId = any(),
                limit = any(),
                unreadOnly = any(),
            )
        } returns PrivateMessagesResponse(privateMessages = emptyList())

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                creatorId = creatorId,
                page = 1,
                unreadOnly = true,
            )

        assertNotNull(res)
        assertTrue(res.isEmpty())
        verifySuspend {
            privateMessageServiceV3.getAll(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
                page = 1,
                creatorId = creatorId,
                limit = 50,
                unreadOnly = true,
            )
        }
    }

    @Test
    fun `given results when get all then result and interactions are as expected`() = runTest {
        val creatorId = 1L
        val messageId = 2L
        everySuspend {
            privateMessageServiceV3.getAll(
                auth = any(),
                authHeader = any(),
                page = any(),
                creatorId = any(),
                limit = any(),
                unreadOnly = any(),
            )
        } returns
            PrivateMessagesResponse(
                privateMessages = listOf(fakePrivateMessageView(id = messageId, creatorId = creatorId)),
            )

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                creatorId = creatorId,
                page = 1,
                unreadOnly = true,
            )

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(messageId, res.first().id)
        verifySuspend {
            privateMessageServiceV3.getAll(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
                page = 1,
                creatorId = creatorId,
                limit = 50,
                unreadOnly = true,
            )
        }
    }

    @Test
    fun `when create then result and interactions are as expected`() = runTest {
        val message = "fake-message"
        val recipientId = 1L
        everySuspend {
            privateMessageServiceV3.create(
                authHeader = any(),
                form = any(),
            )
        } returns fakePrivateMessageResponse(content = message)

        val res =
            sut.create(
                message = message,
                auth = AUTH_TOKEN,
                recipientId = recipientId,
            )

        assertNotNull(res)
        assertEquals(message, res.content)
        verifySuspend {
            privateMessageServiceV3.create(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.content == message &&
                        it.recipientId == recipientId &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when edit then result and interactions are as expected`() = runTest {
        val message = "fake-message"
        val messageId = 1L
        everySuspend {
            privateMessageServiceV3.edit(
                authHeader = any(),
                form = any(),
            )
        } returns fakePrivateMessageResponse(id = messageId, content = message)

        val res =
            sut.edit(
                message = message,
                auth = AUTH_TOKEN,
                messageId = messageId,
            )

        assertNotNull(res)
        assertEquals(message, res.content)
        verifySuspend {
            privateMessageServiceV3.edit(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.content == message &&
                        it.privateMessageId == messageId &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when mark as read then result and interactions are as expected`() = runTest {
        val message = "fake-message"
        val messageId = 1L
        everySuspend {
            privateMessageServiceV3.markAsRead(
                authHeader = any(),
                form = any(),
            )
        } returns fakePrivateMessageResponse(id = messageId, content = message)

        val res =
            sut.markAsRead(
                read = true,
                auth = AUTH_TOKEN,
                messageId = messageId,
            )

        assertNotNull(res)
        verifySuspend {
            privateMessageServiceV3.markAsRead(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.read &&
                        it.privateMessageId == messageId &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when delete then result and interactions are as expected`() = runTest {
        val message = "fake-message"
        val messageId = 1L
        everySuspend {
            privateMessageServiceV3.delete(
                authHeader = any(),
                form = any(),
            )
        } returns fakePrivateMessageResponse(id = messageId, content = message)

        val res =
            sut.delete(
                auth = AUTH_TOKEN,
                messageId = messageId,
            )

        assertNotNull(res)
        verifySuspend {
            privateMessageServiceV3.delete(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.privateMessageId == messageId &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
    }
}
