package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CreateCommentLikeForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetCommentResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetCommentsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListCommentReportsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ResolveObjectResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommentServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toCommentDto
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DefaultCommentRepositoryTest {
    private val searchServiceV3 = mock<SearchServiceV3>()
    private val commentServiceV3 = mock<CommentServiceV3>()
    private val v3Services =
        mock<V3> {
            every { comment } returns commentServiceV3
            every { search } returns searchServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }
    private val customServiceProvider =
        mock<ServiceProvider>(MockMode.autoUnit) {
            every { v3 } returns v3Services
        }
    private val sut =
        DefaultCommentRepository(
            services = serviceProvider,
            customServices = customServiceProvider,
        )

    @Test
    fun `given success when get all then result is as expected`() = runTest {
        everySuspend {
            commentServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                limit = any(),
                sort = any(),
                postId = any(),
                parentId = any(),
                page = any(),
                maxDepth = any(),
                type = any(),
                communityId = any(),
                communityName = any(),
                savedOnly = any(),
                likedOnly = any(),
                dislikedOnly = any(),
            )
        } returns GetCommentsResponse(comments = listOf(fakeCommentView()))
        val token = FAKE_TOKEN
        val res =
            sut.getAll(
                auth = token,
                page = 1,
                params =
                CommentQueryParams(
                    postId = 1,
                    type = ListingType.All,
                    sort = SortType.New,
                    limit = 20,
                    maxDepth = 6,
                ),
            )

        assertNotNull(res)
        assertEquals(1, res.size)

        verifySuspend {
            commentServiceV3.getAll(
                authHeader = token.toAuthHeader(),
                auth = token,
                postId = 1,
                page = 1,
                type = ListingType.All.toDto(),
                sort = SortType.New.toCommentDto(),
                limit = 20,
                maxDepth = 6,
            )
        }
        verifyNoMoreCalls(customServiceProvider)
    }

    @Test
    fun `given success when get by then result is as expected`() = runTest {
        val token = FAKE_TOKEN
        val commentId = 1L
        everySuspend { commentServiceV3.getBy(any(), any(), any()) } returns
            GetCommentResponse(
                commentView = fakeCommentView(comment = fakeComment(id = commentId)),
            )

        val res = sut.getBy(id = commentId, auth = token)

        assertNotNull(res)
        assertEquals(1, res.id)
        verifySuspend {
            commentServiceV3.getBy(
                authHeader = token.toAuthHeader(),
                id = commentId,
                auth = token,
            )
        }
        verifyNoMoreCalls(customServiceProvider)
    }

    @Test
    fun `when get children then result is as expected`() = runTest {
        everySuspend {
            commentServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                limit = any(),
                sort = any(),
                postId = any(),
                parentId = any(),
                page = any(),
                maxDepth = any(),
                type = any(),
                communityId = any(),
                communityName = any(),
                savedOnly = any(),
                likedOnly = any(),
                dislikedOnly = any(),
            )
        } returns GetCommentsResponse(comments = listOf(fakeCommentView()))
        val token = FAKE_TOKEN
        val res =
            sut.getChildren(
                parentId = 2,
                auth = token,
                params =
                CommentChildrenParams(
                    type = ListingType.All,
                    sort = SortType.New,
                    limit = 20,
                    maxDepth = 6,
                ),
            )

        assertNotNull(res)
        assertEquals(1, res.size)

        verifySuspend {
            commentServiceV3.getAll(
                authHeader = token.toAuthHeader(),
                auth = token,
                parentId = 2,
                type = ListingType.All.toDto(),
                sort = SortType.New.toCommentDto(),
                limit = 20,
                maxDepth = 6,
            )
        }
        verifyNoMoreCalls(customServiceProvider)
    }

    @Test
    fun `when as up voted mention then result is as expected`() = runTest {
        val mention =
            PersonMentionModel(
                id = 1,
                post = PostModel(),
                comment = CommentModel(text = ""),
                community = CommunityModel(),
                creator = UserModel(),
            )

        val res = sut.asUpVoted(mention, true)

        assertEquals(1, res.myVote)
        assertEquals(1, res.score)
        assertEquals(1, res.upvotes)

        val afterRes = sut.asUpVoted(res, false)
        assertEquals(0, afterRes.myVote)
        assertEquals(0, afterRes.score)
        assertEquals(0, afterRes.upvotes)
    }

    @Test
    fun `when as up voted then result is as expected`() = runTest {
        val comment = CommentModel(text = "text")

        val res = sut.asUpVoted(comment, true)

        assertEquals(1, res.myVote)
        assertEquals(1, res.score)
        assertEquals(1, res.upvotes)

        val afterRes = sut.asUpVoted(res, false)
        assertEquals(0, afterRes.myVote)
        assertEquals(0, afterRes.score)
        assertEquals(0, afterRes.upvotes)
    }

    @Test
    fun `given success when up vote then result is as expected`() = runTest {
        val comment = CommentModel(id = 1, text = "text")
        val token = FAKE_TOKEN
        everySuspend {
            commentServiceV3.like(
                any(),
                any(),
            )
        } returns fakeCommentResponse()

        val res = sut.upVote(comment, token, true)

        assertTrue(res)
        verifySuspend {
            commentServiceV3.like(
                authHeader = token.toAuthHeader(),
                form =
                CreateCommentLikeForm(
                    commentId = 1,
                    score = 1,
                    auth = token,
                ),
            )
        }
    }

    @Test
    fun `when as down voted mention then result is as expected`() = runTest {
        val mention =
            PersonMentionModel(
                id = 1,
                post = PostModel(),
                comment = CommentModel(text = ""),
                community = CommunityModel(),
                creator = UserModel(),
            )

        val res = sut.asDownVoted(mention, true)

        assertEquals(-1, res.myVote)
        assertEquals(-1, res.score)
        assertEquals(1, res.downvotes)

        val afterRes = sut.asDownVoted(res, false)
        assertEquals(0, afterRes.myVote)
        assertEquals(0, afterRes.score)
        assertEquals(0, afterRes.upvotes)
    }

    @Test
    fun `when as down voted then result is as expected`() = runTest {
        val comment = CommentModel(text = "text")

        val res = sut.asDownVoted(comment, true)

        assertEquals(-1, res.myVote)
        assertEquals(-1, res.score)
        assertEquals(1, res.downvotes)

        val afterRes = sut.asDownVoted(res, false)
        assertEquals(0, afterRes.myVote)
        assertEquals(0, afterRes.score)
        assertEquals(0, afterRes.downvotes)
    }

    @Test
    fun `given success when down vote then result is as expected`() = runTest {
        val comment = CommentModel(id = 1, text = "text")
        val token = FAKE_TOKEN
        everySuspend {
            commentServiceV3.like(
                any(),
                any(),
            )
        } returns fakeCommentResponse()

        val res = sut.downVote(comment, token, true)

        assertTrue(res)
        verifySuspend {
            commentServiceV3.like(
                authHeader = token.toAuthHeader(),
                form =
                CreateCommentLikeForm(
                    commentId = 1,
                    score = -1,
                    auth = token,
                ),
            )
        }
    }

    @Test
    fun `when as saved then result is as expected`() = runTest {
        val comment = CommentModel(text = "text")

        val res = sut.asSaved(comment, true)
        assertTrue(res.saved)

        val afterRes = sut.asSaved(res, false)
        assertFalse(afterRes.saved)
    }

    @Test
    fun `when create then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.create(any(), any()) } returns fakeCommentResponse()
        val postId = 1L
        val parentId = 0L
        val text = "test"
        val token = FAKE_TOKEN
        sut.create(
            postId = postId,
            parentId = parentId,
            text = text,
            auth = token,
        )

        verifySuspend {
            commentServiceV3.create(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.auth == token &&
                        data.postId == postId &&
                        data.parentId == parentId &&
                        data.content == text
                },
            )
        }
    }

    @Test
    fun `when edit then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.edit(any(), any()) } returns fakeCommentResponse()
        val itemId = 1L
        val text = "test"
        val token = FAKE_TOKEN
        sut.edit(
            commentId = itemId,
            text = text,
            auth = token,
        )

        verifySuspend {
            commentServiceV3.edit(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.auth == token &&
                        data.commentId == itemId &&
                        data.content == text
                },
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.delete(any(), any()) } returns fakeCommentResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        sut.delete(
            commentId = itemId,
            auth = token,
        )

        verifySuspend {
            commentServiceV3.delete(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.commentId == itemId && data.deleted
                },
            )
        }
    }

    @Test
    fun `when restore then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.delete(any(), any()) } returns fakeCommentResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        sut.restore(
            commentId = itemId,
            auth = token,
        )

        verifySuspend {
            commentServiceV3.delete(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.commentId == itemId && !data.deleted
                },
            )
        }
    }

    @Test
    fun `when report then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.createReport(any(), any()) } returns fakeCommentReportResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        val reason = "reason"
        sut.report(
            commentId = itemId,
            auth = token,
            reason = reason,
        )

        verifySuspend {
            commentServiceV3.createReport(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.commentId == itemId &&
                        data.auth == token &&
                        data.reason == reason
                },
            )
        }
    }

    @Test
    fun `when remove then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.remove(any(), any()) } returns fakeCommentResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        val reason = "reason"
        sut.remove(
            commentId = itemId,
            auth = token,
            reason = reason,
            removed = true,
        )

        verifySuspend {
            commentServiceV3.remove(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.commentId == itemId &&
                        data.reason == reason &&
                        data.auth == token &&
                        data.removed
                },
            )
        }
    }

    @Test
    fun `when distinguish then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.distinguish(any(), any()) } returns fakeCommentResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        sut.distinguish(
            commentId = itemId,
            auth = token,
            distinguished = true,
        )

        verifySuspend {
            commentServiceV3.distinguish(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.commentId == itemId &&
                        data.auth == token &&
                        data.distinguished
                },
            )
        }
    }

    @Test
    fun `when get reports then interactions are as expected`() = runTest {
        everySuspend {
            commentServiceV3.listReports(
                authHeader = any(),
                auth = any(),
                limit = any(),
                page = any(),
                unresolvedOnly = any(),
                communityId = any(),
            )
        } returns ListCommentReportsResponse(commentReports = emptyList())
        val itemId = 1L
        val token = FAKE_TOKEN
        sut.getReports(
            communityId = itemId,
            auth = token,
            page = 1,
            unresolvedOnly = true,
        )

        verifySuspend {
            commentServiceV3.listReports(
                authHeader = token.toAuthHeader(),
                communityId = itemId,
                auth = token,
                page = 1,
                limit = any(),
                unresolvedOnly = true,
            )
        }
    }

    @Test
    fun `when resolve report then interactions are as expected`() = runTest {
        everySuspend { commentServiceV3.resolveReport(any(), any()) } returns fakeCommentReportResponse()
        val itemId = 1L
        val token = FAKE_TOKEN
        sut.resolveReport(
            reportId = itemId,
            auth = token,
            resolved = true,
        )

        verifySuspend {
            commentServiceV3.resolveReport(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.reportId == itemId &&
                        data.auth == token &&
                        data.resolved
                },
            )
        }
    }

    @Test
    fun `when get resolved then interactions are as expected`() = runTest {
        val commentId = 1L
        everySuspend {
            searchServiceV3.resolveObject(any(), any())
        } returns
            ResolveObjectResponse(
                comment = fakeCommentView(comment = fakeComment(id = commentId)),
            )
        val token = FAKE_TOKEN
        val res =
            sut.getResolved(
                query = "text",
                auth = token,
            )

        assertEquals(commentId, res?.id)
        verifySuspend {
            searchServiceV3.resolveObject(
                authHeader = token.toAuthHeader(),
                q = "text",
            )
        }
    }

    companion object {
        private const val FAKE_TOKEN = "fake-token"
    }
}
