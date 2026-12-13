package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetModlogResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.ModlogServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ModlogItemType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DefaultModlogRepositoryTest {
    private val modLogServiceV3: ModlogServiceV3 = mock()
    private val v3Services =
        mock<V3> {
            every { modLog } returns modLogServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }
    private val sut =
        DefaultModlogRepository(
            services = serviceProvider,
        )

    @Test
    fun `given empty response when get items then result and interactions are as expected`() = runTest {
        everySuspend {
            modLogServiceV3.getItems(
                authHeader = any(),
                auth = any(),
                page = any(),
                communityId = any(),
                limit = any(),
                modId = any(),
                otherId = any(),
                type = any(),
            )
        } returns GetModlogResponse()

        val communityId = 1L
        val res =
            sut.getItems(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
                type = ModlogItemType.All,
            )

        assertNotNull(res)
        assertEquals(0, res.size)
        verifySuspend {
            modLogServiceV3.getItems(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                communityId = communityId,
                limit = 20,
                page = 1,
                type = ModlogItemType.All.toDto(),
            )
        }
    }

    @Test
    fun `given non empty response when get items then result and interactions are as expected`() = runTest {
        everySuspend {
            modLogServiceV3.getItems(
                authHeader = any(),
                auth = any(),
                page = any(),
                communityId = any(),
                limit = any(),
                modId = any(),
                otherId = any(),
                type = any(),
            )
        } returns
            GetModlogResponse(
                removedComments = listOf(fakeModRemoveCommentView()),
                removedPosts = listOf(fakeModRemovePostView()),
            )

        val communityId = 1L
        val res =
            sut.getItems(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
            )

        assertNotNull(res)
        assertEquals(2, res.size)
        verifySuspend {
            modLogServiceV3.getItems(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                communityId = communityId,
                limit = 20,
                page = 1,
                type = ModlogItemType.All.toDto(),
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
