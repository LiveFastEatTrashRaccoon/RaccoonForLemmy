package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListMediaResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PictrsImage
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PictrsImages
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MediaModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultMediaRepositoryTest {
    private val userServiceV3 = mock<UserServiceV3>()
    private val postServiceV3 = mock<PostServiceV3>(MockMode.autoUnit)
    private val v3Services =
        mock<V3> {
            every { user } returns userServiceV3
            every { post } returns postServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
            every { currentInstance } returns INSTANCE
        }
    private val sut =
        DefaultMediaRepository(
            services = serviceProvider,
        )

    @Test
    fun `when upload image then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.uploadImage(
                authHeader = any(),
                url = any(),
                token = any(),
                content = any(),
            )
        } returns PictrsImages(msg = "ok", files = listOf(PictrsImage(file = "img.jpg", deleteToken = "tok")))

        val res =
            sut.uploadImage(
                auth = AUTH_TOKEN,
                bytes = byteArrayOf(),
            )

        assertNotNull(res)
        verifySuspend {
            postServiceV3.uploadImage(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                url = "https://$INSTANCE/pictrs/image",
                token = "jwt=$AUTH_TOKEN",
                content = any(),
            )
        }
    }

    @Test
    fun `given error when upload image then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.uploadImage(
                authHeader = any(),
                url = any(),
                token = any(),
                content = any(),
            )
        } throws IllegalStateException("Network error")

        val res =
            sut.uploadImage(
                auth = AUTH_TOKEN,
                bytes = byteArrayOf(),
            )

        assertNull(res)
        verifySuspend {
            postServiceV3.uploadImage(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                url = "https://$INSTANCE/pictrs/image",
                token = "jwt=$AUTH_TOKEN",
                content = any(),
            )
        }
    }

    @Test
    fun `given no results when get all then result and interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.listMedia(
                authHeader = any(),
                page = any(),
                limit = any(),
            )
        } returns ListMediaResponse(images = emptyList())

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                page = 1,
            )

        assertTrue(res.isEmpty())
        verifySuspend {
            userServiceV3.listMedia(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                page = 1,
                limit = 20,
            )
        }
    }

    @Test
    fun `given error when get all then result and interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.listMedia(
                authHeader = any(),
                page = any(),
                limit = any(),
            )
        } throws IllegalStateException("Network error")

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                page = 1,
            )

        assertTrue(res.isEmpty())
        verifySuspend {
            userServiceV3.listMedia(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                page = 1,
                limit = 20,
            )
        }
    }

    @Test
    fun `given results when get all then result and interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.listMedia(
                authHeader = any(),
                page = any(),
                limit = any(),
            )
        } returns ListMediaResponse(images = listOf(fakeLocalImageView(alias = "fake-alias")))

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                page = 1,
            )

        assertEquals(1, res.size)
        assertEquals("fake-alias", res.first().alias)
        verifySuspend {
            userServiceV3.listMedia(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                page = 1,
                limit = 20,
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.deleteImage(any(), any(), any())
        } returns true

        val media = MediaModel(alias = "fake-alias", deleteToken = "fake-delete-token")
        sut.delete(
            auth = AUTH_TOKEN,
            media = media,
        )

        verifySuspend {
            postServiceV3.deleteImage(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                url = "https://$INSTANCE/pictrs/image/delete/fake-delete-token/fake-alias",
                token = "jwt=$AUTH_TOKEN",
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
        private const val INSTANCE = "fake-instance"
    }
}
