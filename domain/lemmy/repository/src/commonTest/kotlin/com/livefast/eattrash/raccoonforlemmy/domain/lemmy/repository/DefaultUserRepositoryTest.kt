package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockPersonResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentSortType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetCommentsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetPersonDetailsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetPersonMentionsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetPostsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetRepliesResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ResolveObjectResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommentServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3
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
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DefaultUserRepositoryTest {
    private val userServiceV3 = mock<UserServiceV3>()
    private val searchServiceV3 = mock<SearchServiceV3>()
    private val postServiceV3 = mock<PostServiceV3>()
    private val commentServiceV3 = mock<CommentServiceV3>()
    private val v3Services =
        mock<V3> {
            every { user } returns userServiceV3
            every { search } returns searchServiceV3
            every { post } returns postServiceV3
            every { comment } returns commentServiceV3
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
        DefaultUserRepository(
            services = serviceProvider,
            customServices = customServiceProvider,
        )

    @Test
    fun `when get resolved then result and interactions are as expected`() = runTest {
        val userId = 1L
        everySuspend {
            searchServiceV3.resolveObject(any(), any())
        } returns ResolveObjectResponse(user = fakePersonView(person = fakePerson(id = userId)))

        val query = "!user@feddit.it"
        val res = sut.getResolved(query = query, auth = AUTH_TOKEN)

        assertNotNull(res)
        assertEquals(userId, res.id)
        verifySuspend {
            searchServiceV3.resolveObject(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                q = query,
            )
        }
    }

    @Test
    fun `when get then result and interactions are as expected`() = runTest {
        val userId = 1L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(person = fakePerson(id = userId)),
                comments = emptyList(),
                posts = emptyList(),
                moderates = emptyList(),
            )

        val res = sut.get(id = userId, auth = AUTH_TOKEN)

        assertNotNull(res)
        assertEquals(userId, res.id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = userId,
            )
        }
    }

    @Test
    fun `when get posts then result and interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
                page = any(),
                limit = any(),
                sort = any(),
                username = any(),
                savedOnly = any(),
                communityId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(),
                comments = emptyList(),
                posts = listOf(fakePostView(post = fakePost(id = postId))),
                moderates = emptyList(),
            )

        val res = sut.getPosts(id = postId, auth = AUTH_TOKEN, page = 1)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(postId, res.first().id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = postId,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
            )
        }
    }

    @Test
    fun `when get saved posts then result and interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
                page = any(),
                limit = any(),
                sort = any(),
                username = any(),
                savedOnly = any(),
                communityId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(),
                comments = emptyList(),
                posts = listOf(fakePostView(post = fakePost(id = postId))),
                moderates = emptyList(),
            )

        val res = sut.getSavedPosts(id = postId, auth = AUTH_TOKEN, page = 1)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(postId, res.first().id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = postId,
                savedOnly = true,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
            )
        }
    }

    @Test
    fun `when get comments then result and interactions are as expected`() = runTest {
        val commentId = 1L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
                page = any(),
                limit = any(),
                sort = any(),
                username = any(),
                savedOnly = any(),
                communityId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(),
                comments = listOf(fakeCommentView(comment = fakeComment(id = commentId))),
                posts = emptyList(),
                moderates = emptyList(),
            )

        val res = sut.getComments(id = commentId, auth = AUTH_TOKEN, page = 1)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(commentId, res.first().id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = commentId,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
            )
        }
    }

    @Test
    fun `when get saved comments then result and interactions are as expected`() = runTest {
        val commentId = 1L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
                page = any(),
                limit = any(),
                sort = any(),
                username = any(),
                savedOnly = any(),
                communityId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(),
                comments = listOf(fakeCommentView(comment = fakeComment(id = commentId))),
                posts = emptyList(),
                moderates = emptyList(),
            )

        val res = sut.getSavedComments(id = commentId, auth = AUTH_TOKEN, page = 1)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(commentId, res.first().id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = commentId,
                savedOnly = true,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
            )
        }
    }

    @Test
    fun `when get mentions then result and interactions are as expected`() = runTest {
        val mentionId = 1L
        everySuspend {
            userServiceV3.getMentions(
                authHeader = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                unreadOnly = any(),
            )
        } returns GetPersonMentionsResponse(mentions = listOf(fakePersonMentionView(id = mentionId)))

        val res = sut.getMentions(auth = AUTH_TOKEN, page = 1, unreadOnly = true)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(mentionId, res.first().id)
        verifySuspend {
            userServiceV3.getMentions(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
                unreadOnly = true,
            )
        }
    }

    @Test
    fun `when get replies then result and interactions are as expected`() = runTest {
        val replyId = 1L
        everySuspend {
            userServiceV3.getReplies(
                authHeader = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                unreadOnly = any(),
            )
        } returns GetRepliesResponse(replies = listOf(fakeCommentReplyView(id = replyId)))

        val res = sut.getReplies(auth = AUTH_TOKEN, page = 1, unreadOnly = true)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(replyId, res.first().id)
        verifySuspend {
            userServiceV3.getReplies(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                sort = CommentSortType.New,
                unreadOnly = true,
            )
        }
    }

    @Test
    fun `when set mention read then interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.markPersonMentionAsRead(any(), any())
        } returns fakePersonMentionResponse()

        val mentionId = 1L
        sut.setMentionRead(
            read = true,
            mentionId = mentionId,
            auth = AUTH_TOKEN,
        )

        verifySuspend {
            userServiceV3.markPersonMentionAsRead(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.mentionId == mentionId &&
                        it.read &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when set reply read then interactions are as expected`() = runTest {
        everySuspend {
            commentServiceV3.markAsRead(any(), any())
        } returns fakeCommentReplyResponse()

        val mentionId = 1L
        sut.setReplyRead(
            read = true,
            replyId = mentionId,
            auth = AUTH_TOKEN,
        )

        verifySuspend {
            commentServiceV3.markAsRead(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.replyId == mentionId &&
                        it.read &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when block then interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.block(any(), any())
        } returns BlockPersonResponse(personView = fakePersonView(), blocked = true)

        val userId = 1L
        sut.block(
            id = userId,
            auth = AUTH_TOKEN,
            blocked = true,
        )

        verifySuspend {
            userServiceV3.block(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.personId == userId &&
                        it.block &&
                        it.auth == AUTH_TOKEN
                },
            )
        }
    }

    @Test
    fun `when get moderated communities then result and interactions are as expected`() = runTest {
        val userId = 1L
        val communityId = 2L
        everySuspend {
            userServiceV3.getDetails(
                authHeader = any(),
                auth = any(),
                personId = any(),
                page = any(),
                limit = any(),
                sort = any(),
                username = any(),
                savedOnly = any(),
                communityId = any(),
            )
        } returns
            GetPersonDetailsResponse(
                personView = fakePersonView(),
                comments = emptyList(),
                posts = emptyList(),
                moderates = listOf(fakeCommunityModeratorView(community = fakeCommunity(id = communityId))),
            )

        val res = sut.getModeratedCommunities(auth = AUTH_TOKEN, id = userId)

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(communityId, res.first().id)
        verifySuspend {
            userServiceV3.getDetails(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                personId = userId,
            )
        }
    }

    @Test
    fun `when get liked posts then result and interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            postServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                page = any(),
                limit = any(),
                pageCursor = any(),
                sort = any(),
                type = any(),
                likedOnly = any(),
                dislikedOnly = any(),
                showHidden = any(),
            )
        } returns
            GetPostsResponse(
                posts = listOf(fakePostView(post = fakePost(id = postId))),
                nextPage = PAGE_CURSOR,
            )

        val res =
            sut.getLikedPosts(
                auth = AUTH_TOKEN,
                page = 1,
                params = UserLikedPostsQueryParams(liked = true),
            )

        assertNotNull(res)
        val posts = res.first
        assertTrue(posts.isNotEmpty())
        assertEquals(postId, posts.first().id)
        assertEquals(PAGE_CURSOR, res.second)
        verifySuspend {
            postServiceV3.getAll(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                type = ListingType.All,
                pageCursor = null,
                sort = SortType.New,
                likedOnly = true,
                dislikedOnly = null,
                showHidden = any(),
            )
        }
    }

    @Test
    fun `when get liked comments then result and interactions are as expected`() = runTest {
        val commentId = 1L
        everySuspend {
            commentServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                page = any(),
                limit = any(),
                sort = any(),
                type = any(),
                likedOnly = any(),
                dislikedOnly = any(),
            )
        } returns GetCommentsResponse(comments = listOf(fakeCommentView(comment = fakeComment(id = commentId))))

        val res =
            sut.getLikedComments(
                auth = AUTH_TOKEN,
                page = 1,
                liked = true,
            )

        assertNotNull(res)
        assertTrue(res.isNotEmpty())
        assertEquals(commentId, res.first().id)
        verifySuspend {
            commentServiceV3.getAll(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                type = ListingType.All,
                sort = CommentSortType.New,
                likedOnly = true,
                dislikedOnly = null,
            )
        }
    }

    @Test
    fun `when purge then interactions are as expected`() = runTest {
        everySuspend {
            userServiceV3.purge(any(), any())
        } returns SuccessResponse(success = true)

        val userId = 1L
        val reason = "fake-reason"
        sut.purge(
            id = userId,
            auth = AUTH_TOKEN,
            reason = reason,
        )

        verifySuspend {
            userServiceV3.purge(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.personId == userId && it.reason == reason
                },
            )
        }
    }

    @Test
    fun `when get hidden posts then result and interactions are as expected`() = runTest {
        val postId = 1L
        everySuspend {
            postServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                page = any(),
                limit = any(),
                pageCursor = any(),
                sort = any(),
                type = any(),
                likedOnly = any(),
                dislikedOnly = any(),
                showHidden = any(),
            )
        } returns
            GetPostsResponse(
                posts = listOf(fakePostView(post = fakePost(id = postId))),
                nextPage = PAGE_CURSOR,
            )

        val res =
            sut.getHiddenPosts(
                auth = AUTH_TOKEN,
                page = 1,
            )

        assertNotNull(res)
        val posts = res.first
        assertTrue(posts.isNotEmpty())
        assertEquals(postId, posts.first().id)
        assertEquals(PAGE_CURSOR, res.second)
        verifySuspend {
            postServiceV3.getAll(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                auth = AUTH_TOKEN,
                page = 1,
                limit = 20,
                type = ListingType.All,
                pageCursor = null,
                sort = SortType.New,
                showHidden = true,
            )
        }
    }

    @Test
    fun `when delete account then result is as expected`() = runTest {
        everySuspend {
            userServiceV3.deleteAccount(any(), any())
        } returns true
        val password = "fake-password"
        val deleteContent = true

        val res =
            sut.deleteAccount(
                auth = AUTH_TOKEN,
                password = password,
                deleteContent = deleteContent,
            )

        assertTrue(res)
        verifySuspend {
            userServiceV3.deleteAccount(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.auth == AUTH_TOKEN &&
                        it.password == password &&
                        it.deleteContent == deleteContent
                },
            )
        }
    }

    @Test
    fun `given error when delete account then result is as expected`() = runTest {
        everySuspend {
            userServiceV3.deleteAccount(any(), any())
        } returns false
        val password = "fake-password"
        val deleteContent = true

        val res =
            sut.deleteAccount(
                auth = AUTH_TOKEN,
                password = password,
                deleteContent = deleteContent,
            )

        assertFalse(res)
        verifySuspend {
            userServiceV3.deleteAccount(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.auth == AUTH_TOKEN &&
                        it.password == password &&
                        it.deleteContent == deleteContent
                },
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
        private const val PAGE_CURSOR = "fake-page-cursor"
    }
}
