package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListPostReportsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostFeatureType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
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

class DefaultPostRepositoryModerationTest {
    private val postServiceV3 = mock<PostServiceV3>()
    private val searchServiceV3 = mock<SearchServiceV3>()
    private val v3Services =
        mock<V3> {
            every { post } returns postServiceV3
            every { search } returns searchServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }
    private val customServiceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }

    private val sut =
        DefaultPostRepository(
            services = serviceProvider,
            customServices = customServiceProvider,
        )

    @Test
    fun `when create then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.create(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val communityId = 1L
        val title = "fake-title"
        val body = "fake-body"
        sut.create(
            communityId = communityId,
            auth = AUTH_TOKEN,
            content =
            PostContentParams(
                title = title,
                body = body,
                nsfw = false,
                languageId = null,
            ),
        )

        verifySuspend {
            postServiceV3.create(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.communityId == communityId &&
                        it.name == title &&
                        it.body == body &&
                        it.auth == AUTH_TOKEN &&
                        it.nsfw == false
                },
            )
        }
    }

    @Test
    fun `when edit then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.edit(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        val title = "fake-title-edit"
        val body = "fake-body-edit"
        sut.edit(
            postId = postId,
            auth = AUTH_TOKEN,
            content =
            PostContentParams(
                title = title,
                body = body,
                nsfw = false,
                languageId = null,
            ),
        )

        verifySuspend {
            postServiceV3.edit(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId &&
                        it.name == title &&
                        it.body == body &&
                        it.auth == AUTH_TOKEN &&
                        it.nsfw == false
                },
            )
        }
    }

    @Test
    fun `when set read then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.markAsRead(
                authHeader = any(),
                form = any(),
            )
        } returns SuccessResponse(true)

        val postId = 1L
        val res =
            sut.setRead(
                postId = postId,
                read = true,
                auth = AUTH_TOKEN,
            )

        assertTrue(res)

        verifySuspend {
            postServiceV3.markAsRead(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postIds == listOf(postId) && it.read
                },
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.delete(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        sut.delete(
            id = postId,
            auth = AUTH_TOKEN,
        )

        verifySuspend {
            postServiceV3.delete(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId && it.deleted
                },
            )
        }
    }

    @Test
    fun `when restore then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.delete(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        sut.restore(
            id = postId,
            auth = AUTH_TOKEN,
        )

        verifySuspend {
            postServiceV3.delete(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId && !it.deleted
                },
            )
        }
    }

    @Test
    fun `when hide then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.hide(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        val res =
            sut.hide(
                postId = postId,
                hidden = true,
                auth = AUTH_TOKEN,
            )

        assertTrue(res)

        verifySuspend {
            postServiceV3.hide(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postIds == listOf(postId) && it.hidden
                },
            )
        }
    }

    @Test
    fun `when report then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.createReport(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostReportResponse()

        val postId = 1L
        val reason = "fake-reason"
        sut.report(
            postId = postId,
            auth = AUTH_TOKEN,
            reason = reason,
        )

        verifySuspend {
            postServiceV3.createReport(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId && it.reason == reason
                },
            )
        }
    }

    @Test
    fun `when feature in community then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.feature(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        sut.featureInCommunity(
            postId = postId,
            auth = AUTH_TOKEN,
            featured = true,
        )

        verifySuspend {
            postServiceV3.feature(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId &&
                        it.featured &&
                        it.featureType == PostFeatureType.Community
                },
            )
        }
    }

    @Test
    fun `when feature in instance then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.feature(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        sut.featureInInstance(
            postId = postId,
            auth = AUTH_TOKEN,
            featured = true,
        )

        verifySuspend {
            postServiceV3.feature(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId &&
                        it.featured &&
                        it.featureType == PostFeatureType.Local
                },
            )
        }
    }

    @Test
    fun `when lock then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.lock(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        sut.lock(
            postId = postId,
            auth = AUTH_TOKEN,
            locked = true,
        )

        verifySuspend {
            postServiceV3.lock(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId && it.locked
                },
            )
        }
    }

    @Test
    fun `when remove then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.remove(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val postId = 1L
        val reason = "fake-reason"
        sut.remove(
            postId = postId,
            auth = AUTH_TOKEN,
            removed = true,
            reason = reason,
        )

        verifySuspend {
            postServiceV3.remove(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId &&
                        it.removed &&
                        it.reason == reason
                },
            )
        }
    }

    @Test
    fun `when get reports then result and interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.listReports(
                auth = any(),
                authHeader = any(),
                communityId = any(),
                page = any(),
                limit = any(),
                unresolvedOnly = any(),
            )
        } returns ListPostReportsResponse(postReports = listOf(fakePostReportView()))

        val communityId = 1L
        val res =
            sut.getReports(
                auth = AUTH_TOKEN,
                communityId = communityId,
                page = 1,
                limit = 20,
                unresolvedOnly = true,
            )

        assertNotNull(res)
        assertEquals(1, res.size)
        verifySuspend {
            postServiceV3.listReports(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
                communityId = communityId,
                page = 1,
                limit = 20,
                unresolvedOnly = true,
            )
        }
    }

    @Test
    fun `when resolve report then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.resolveReport(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostReportResponse()

        val reportId = 1L
        sut.resolveReport(
            reportId = reportId,
            auth = AUTH_TOKEN,
            resolved = true,
        )

        verifySuspend {
            postServiceV3.resolveReport(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.reportId == reportId && it.resolved
                },
            )
        }
    }

    @Test
    fun `when purge then interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.purge(
                authHeader = any(),
                form = any(),
            )
        } returns SuccessResponse(true)

        val postId = 1L
        val reason = "fake-reason"
        sut.purge(
            postId = postId,
            auth = AUTH_TOKEN,
            reason = reason,
        )

        verifySuspend {
            postServiceV3.purge(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == postId && it.reason == reason
                },
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
    }
}
