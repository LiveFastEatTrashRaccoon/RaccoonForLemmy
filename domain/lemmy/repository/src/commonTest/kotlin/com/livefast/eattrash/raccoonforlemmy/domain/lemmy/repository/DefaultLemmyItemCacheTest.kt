package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultLemmyItemCacheTest {
    private val postCache = mock<LocalItemCache<PostModel>>(MockMode.autoUnit)
    private val communityCache = mock<LocalItemCache<CommunityModel>>(MockMode.autoUnit)
    private val commentCache = mock<LocalItemCache<CommentModel>>(MockMode.autoUnit)
    private val userCache = mock<LocalItemCache<UserModel>>(MockMode.autoUnit)

    private val sut =
        DefaultLemmyItemCache(
            postCache = postCache,
            commentCache = commentCache,
            communityCache = communityCache,
            userCache = userCache,
        )

    @Test
    fun `when put post then get post returns expected result`() = runTest {
        val id = 1L
        val model = PostModel(id = id)
        everySuspend {
            postCache.get(any())
        } returns model

        sut.putPost(model)
        val res = sut.getPost(id)

        assertEquals(res, model)
        verifySuspend {
            postCache.put(value = model, key = id)
            postCache.get(id)
        }
        verifyNoMoreCalls(commentCache, communityCache, userCache)
    }

    @Test
    fun `given empty cache when get post then result is as expected`() = runTest {
        val id = 1L
        everySuspend {
            postCache.get(any())
        } returns null

        val res = sut.getPost(id)

        assertNull(res)
        verifySuspend {
            postCache.get(id)
        }
        verifyNoMoreCalls(commentCache, communityCache, userCache)
    }

    @Test
    fun `when put comment then get comment returns expected result`() = runTest {
        val id = 1L
        val model = CommentModel(id = id, text = "")
        everySuspend {
            commentCache.get(any())
        } returns model

        sut.putComment(model)
        val res = sut.getComment(id)

        assertEquals(res, model)
        verifySuspend {
            commentCache.put(value = model, key = id)
            commentCache.get(id)
        }
        verifyNoMoreCalls(postCache, communityCache, userCache)
    }

    @Test
    fun `given empty cache when get comment then result is as expected`() = runTest {
        val id = 1L
        everySuspend {
            commentCache.get(any())
        } returns null

        val res = sut.getComment(id)

        assertNull(res)
        verifySuspend {
            commentCache.get(id)
        }
        verifyNoMoreCalls(postCache, communityCache, userCache)
    }

    @Test
    fun `when put community then get community returns expected result`() = runTest {
        val id = 1L
        val model = CommunityModel(id = id)
        everySuspend {
            communityCache.get(any())
        } returns model

        sut.putCommunity(model)
        val res = sut.getCommunity(id)

        assertEquals(res, model)
        verifySuspend {
            communityCache.put(value = model, key = id)
            communityCache.get(id)
        }
        verifyNoMoreCalls(postCache, commentCache, userCache)
    }

    @Test
    fun `given empty cache when get community then result is as expected`() = runTest {
        val id = 1L
        everySuspend {
            communityCache.get(any())
        } returns null

        val res = sut.getCommunity(id)

        assertNull(res)
        verifySuspend {
            communityCache.get(id)
        }
        verifyNoMoreCalls(postCache, commentCache, userCache)
    }

    @Test
    fun `when put user then get user returns expected result`() = runTest {
        val id = 1L
        val model = UserModel(id = id)
        everySuspend {
            userCache.get(any())
        } returns model

        sut.putUser(model)
        val res = sut.getUser(id)

        assertEquals(res, model)
        verifySuspend {
            userCache.put(value = model, key = id)
            userCache.get(id)
        }
        verifyNoMoreCalls(postCache, commentCache, communityCache)
    }

    @Test
    fun `given empty cache when get user then result is as expected`() = runTest {
        val id = 1L
        everySuspend {
            userCache.get(any())
        } returns null

        val res = sut.getUser(id)

        assertNull(res)
        verifySuspend {
            userCache.get(id)
        }
        verifyNoMoreCalls(postCache, commentCache, communityCache)
    }
}
