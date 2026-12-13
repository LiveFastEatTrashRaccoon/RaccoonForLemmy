package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetPostResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetPostsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListPostReportsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostFeatureType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ResolveObjectResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultPostRepositoryTest {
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
    fun `given no results when get all then result and interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                limit = any(),
                sort = any(),
                page = any(),
                pageCursor = any(),
                type = any(),
                communityId = any(),
                communityName = any(),
            )
        } returns
            GetPostsResponse(
                posts = emptyList(),
                nextPage = null,
            )

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                type = ListingType.All,
                sort = SortType.Active,
            )

        assertNotNull(res)
        val posts = res.first
        assertTrue(posts.isEmpty())
        assertNull(res.second)
        verifySuspend {
            postServiceV3.getAll(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
                limit = 20,
                sort = SortType.Active.toDto(),
                page = 1,
                pageCursor = null,
                type = ListingType.All.toDto(),
            )
        }
    }

    @Test
    fun `given results when get all then result and interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                limit = any(),
                sort = any(),
                page = any(),
                pageCursor = any(),
                type = any(),
                communityId = any(),
                communityName = any(),
            )
        } returns
            GetPostsResponse(
                posts = listOf(fakePostView(post = fakePost(id = 1L))),
                nextPage = PAGE_CURSOR,
            )

        val res =
            sut.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                type = ListingType.All,
                sort = SortType.Active,
            )

        assertNotNull(res)
        val posts = res.first
        assertTrue(posts.isNotEmpty())
        assertEquals(1L, posts.first().id)

        assertEquals(PAGE_CURSOR, res.second)
        verifySuspend {
            postServiceV3.getAll(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
                limit = 20,
                sort = SortType.Active.toDto(),
                page = 1,
                pageCursor = null,
                type = ListingType.All.toDto(),
            )
        }
    }

    @Test
    fun `given results when get then result and interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            postServiceV3.get(
                authHeader = any(),
                auth = any(),
                id = any(),
                commentId = any(),
            )
        } returns
            GetPostResponse(
                postView = fakePostView(post = fakePost(id = postId)),
                moderators = emptyList(),
                communityView = fakeCommunityView(),
                crossPosts = emptyList(),
            )

        val res =
            sut.get(
                id = postId,
                auth = AUTH_TOKEN,
            )

        assertNotNull(res)
        assertEquals(postId, res.id)
    }

    @Test
    fun `given non up voted post when as up voted then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 0, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asUpVoted(post, true)

        assertEquals(1, res.myVote)
        assertEquals(2, res.upvotes)
        assertEquals(1, res.downvotes)
        assertEquals(1, res.score)
    }

    @Test
    fun `given down voted post when as up voted then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = -1, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asUpVoted(post, true)

        assertEquals(1, res.myVote)
        assertEquals(2, res.upvotes)
        assertEquals(0, res.downvotes)
        assertEquals(2, res.score)
    }

    @Test
    fun `given up voted post when as up voted undo then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asUpVoted(post, false)

        assertEquals(0, res.myVote)
        assertEquals(0, res.upvotes)
        assertEquals(1, res.downvotes)
        assertEquals(-1, res.score)
    }

    @Test
    fun `when up vote then result and interactions are as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        everySuspend {
            postServiceV3.like(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val res =
            sut.upVote(
                auth = AUTH_TOKEN,
                post = post,
                voted = true,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.like(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        it.score == 1 &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when up vote undo then result and interactions are as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        everySuspend {
            postServiceV3.like(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val res =
            sut.upVote(
                auth = AUTH_TOKEN,
                post = post,
                voted = false,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.like(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        it.score == 0 &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `given non down voted post when as down voted then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 0, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asDownVoted(post, true)

        assertEquals(-1, res.myVote)
        assertEquals(1, res.upvotes)
        assertEquals(2, res.downvotes)
        assertEquals(-1, res.score)
    }

    @Test
    fun `given up voted post when as down voted then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asDownVoted(post, true)

        assertEquals(-1, res.myVote)
        assertEquals(0, res.upvotes)
        assertEquals(2, res.downvotes)
        assertEquals(-2, res.score)
    }

    @Test
    fun `given down voted post when as down voted undo then result is as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = -1, upvotes = 1, score = 0, downvotes = 1)
        val res = sut.asDownVoted(post, false)

        assertEquals(0, res.myVote)
        assertEquals(1, res.upvotes)
        assertEquals(0, res.downvotes)
        assertEquals(1, res.score)
    }

    @Test
    fun `when down vote then result and interactions are as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        everySuspend {
            postServiceV3.like(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val res =
            sut.downVote(
                auth = AUTH_TOKEN,
                post = post,
                downVoted = true,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.like(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        it.score == -1 &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when down vote undo then result and interactions are as expected`() = runTest {
        val post = PostModel(id = 1L, myVote = 1, upvotes = 1, score = 0, downvotes = 1)
        everySuspend {
            postServiceV3.like(
                authHeader = any(),
                form = any(),
            )
        } returns fakePostResponse()

        val res =
            sut.downVote(
                auth = AUTH_TOKEN,
                post = post,
                downVoted = false,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.like(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        it.score == 0 &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `given non saved post when as saved then result is as expected`() = runTest {
        val post = PostModel(id = 1L, saved = false)
        val res = sut.asSaved(post, true)

        assertEquals(true, res.saved)
    }

    @Test
    fun `given saved post when as saved undo then result is as expected`() = runTest {
        val post = PostModel(id = 1L, saved = true)
        val res = sut.asSaved(post, false)

        assertEquals(false, res.saved)
    }

    @Test
    fun `when save then result and interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.save(any(), any())
        } returns fakePostResponse()

        val post = PostModel(id = 1L, saved = false)
        val res =
            sut.save(
                post = post,
                auth = AUTH_TOKEN,
                saved = true,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.save(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        it.save &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when save undo then result and interactions are as expected`() = runTest {
        everySuspend {
            postServiceV3.save(any(), any())
        } returns fakePostResponse()

        val post = PostModel(id = 1L, saved = true)
        val res =
            sut.save(
                post = post,
                auth = AUTH_TOKEN,
                saved = false,
            )

        assertTrue(res)
        verifySuspend {
            postServiceV3.save(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.postId == 1L &&
                        !it.save &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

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
            title = title,
            body = body,
            auth = AUTH_TOKEN,
            nsfw = false,
            languageId = null,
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
            title = title,
            body = body,
            auth = AUTH_TOKEN,
            nsfw = false,
            languageId = null,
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
        } returns fakePostResponse()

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
                    it.postId == postId &&
                        it.auth == AUTH_TOKEN &&
                        it.read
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

    @Test
    fun `when get resolved then interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            searchServiceV3.resolveObject(any(), any())
        } returns ResolveObjectResponse(post = fakePostView(post = fakePost(id = postId)))
        val res =
            sut.getResolved(
                query = "text",
                auth = AUTH_TOKEN,
            )

        assertEquals(postId, res?.id)
        verifySuspend {
            searchServiceV3.resolveObject(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                q = "text",
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
        private const val PAGE_CURSOR = "page-cursor"
    }
}
