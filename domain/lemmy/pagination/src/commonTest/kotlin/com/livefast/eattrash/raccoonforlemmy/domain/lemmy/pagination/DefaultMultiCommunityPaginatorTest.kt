package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultMultiCommunityPaginatorTest {
    private val postRepository: PostRepository = mock()

    private val sut =
        DefaultMultiCommunityPaginator(
            postRepository = postRepository,
        )

    @Test
    fun `when load next page then result and interactions are as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (
            (0..<20).map { idx ->
                PostModel(id = idx.toLong())
            } to PAGE_CURSOR
            )
        val communityIds = listOf(1L, 2L)
        sut.setCommunities(communityIds)

        val sort = SortType.Active
        val items =
            sut.loadNextPage(
                auth = AUTH_TOKEN,
                sort = sort,
            )

        assertEquals(40, items.size)
        assertTrue(sut.canFetchMore)

        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = ListingType.All,
                sort = sort,
                communityId = 1L,
                communityName = null,
            )
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = ListingType.All,
                sort = sort,
                communityId = 2L,
                communityName = null,
            )
        }
    }

    @Test
    fun `when load next page and no more results then result and interactions are as expected`() = runTest {
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = any(),
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (emptyList<PostModel>() to null)
        everySuspend {
            postRepository.getAll(
                auth = any(),
                page = 1,
                pageCursor = any(),
                limit = any(),
                type = any(),
                sort = any(),
                communityId = any(),
                communityName = any(),
                otherInstance = any(),
            )
        } returns (
            (0..<20).map { idx ->
                PostModel(id = idx.toLong())
            } to PAGE_CURSOR
            )
        val communityIds = listOf(1L, 2L)
        sut.setCommunities(communityIds)

        val sort = SortType.Active
        sut.loadNextPage(
            auth = AUTH_TOKEN,
            sort = sort,
        )
        val items =
            sut.loadNextPage(
                auth = AUTH_TOKEN,
                sort = sort,
            )

        assertTrue(items.isEmpty())
        assertFalse(sut.canFetchMore)

        verifySuspend {
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = ListingType.All,
                sort = sort,
                communityId = 1L,
                communityName = null,
            )
            postRepository.getAll(
                auth = AUTH_TOKEN,
                page = 1,
                pageCursor = null,
                limit = 20,
                type = ListingType.All,
                sort = sort,
                communityId = 2L,
                communityName = null,
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
        private const val PAGE_CURSOR = "fake-page-cursor"
    }
}
