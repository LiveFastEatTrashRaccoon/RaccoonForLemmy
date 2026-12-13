package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultPostNavigationManagerTest {
    private val postPaginationManager: PostPaginationManager = mock(MockMode.autoUnit)

    private val sut =
        DefaultPostNavigationManager(
            postPaginationManager = postPaginationManager,
        )

    @Test
    fun `when initial then can not navigate`() = runTest {
        val res = sut.canNavigate.value
        assertFalse(res)
    }

    @Test
    fun `when push then can navigate`() = runTest {
        val mockState = mock<PostPaginationManagerState>()
        sut.push(mockState)

        val res = sut.canNavigate.value
        assertTrue(res)

        verify {
            postPaginationManager.restoreState(mockState)
        }
    }

    @Test
    fun `given empty when pop then can not navigate`() {
        sut.pop()

        val res = sut.canNavigate.value

        assertFalse(res)
    }

    @Test
    fun `when pop with more than one state then can navigate`() = runTest {
        val mockState1 = mock<PostPaginationManagerState>()
        sut.push(mockState1)
        val mockState2 = mock<PostPaginationManagerState>()
        sut.push(mockState2)

        sut.pop()
        val res = sut.canNavigate.value
        assertTrue(res)

        verify(VerifyMode.exhaustiveOrder) {
            postPaginationManager.restoreState(mockState1)
            postPaginationManager.restoreState(mockState2)
            postPaginationManager.restoreState(mockState1)
        }
    }

    @Test
    fun `when pop with one state then can not navigate`() = runTest {
        val mockState = mock<PostPaginationManagerState>()
        sut.push(mockState)

        sut.pop()
        val res = sut.canNavigate.value
        assertFalse(res)

        verify(VerifyMode.exhaustiveOrder) {
            postPaginationManager.restoreState(mockState)
            postPaginationManager.reset()
        }
    }

    @Test
    fun `given empty history when get previous then result is as expected`() = runTest {
        every { postPaginationManager.history } returns emptyList()

        val res = sut.getPrevious(1)

        assertNull(res)
    }

    @Test
    fun `given history when get previous with first id then result is as expected`() = runTest {
        val postId = 1L
        every { postPaginationManager.history } returns listOf(PostModel(id = postId))

        val res = sut.getPrevious(postId)

        assertNull(res)
    }

    @Test
    fun `given history when get previous with not first id then result is as expected`() = runTest {
        val otherPostId = 1L
        val postId = 2L
        every { postPaginationManager.history } returns
            listOf(
                PostModel(id = otherPostId),
                PostModel(id = postId),
            )

        val res = sut.getPrevious(postId)

        assertNotNull(res)
        assertEquals(otherPostId, res.id)
    }

    @Test
    fun `given empty history when get next then result is as expected`() = runTest {
        every { postPaginationManager.history } returns emptyList()

        val res = sut.getNext(1)

        assertNull(res)
    }

    @Test
    fun `given history and can not fetch more when get next with last id then result is as expected`() = runTest {
        val postId = 1L
        every { postPaginationManager.history } returns listOf(PostModel(id = postId))
        every { postPaginationManager.canFetchMore } returns false

        val res = sut.getNext(postId)

        assertNull(res)
        verifySuspend(VerifyMode.not) {
            postPaginationManager.loadNextPage()
        }
    }

    @Test
    fun `given history and can fetch more when get next with last id then result is as expected`() = runTest {
        val postId = 1L
        val otherPostId = 2L
        every { postPaginationManager.history } returns listOf(PostModel(id = postId))
        every { postPaginationManager.canFetchMore } returns true
        everySuspend { postPaginationManager.loadNextPage() } returns listOf(PostModel(id = otherPostId))

        val res = sut.getNext(postId)

        assertNotNull(res)
        assertEquals(otherPostId, res.id)

        verifySuspend {
            postPaginationManager.loadNextPage()
        }
    }

    @Test
    fun `given history when get previous with not last id then result is as expected`() = runTest {
        val otherPostId = 1L
        val postId = 2L
        every { postPaginationManager.history } returns
            listOf(
                PostModel(id = postId),
                PostModel(id = otherPostId),
            )

        val res = sut.getNext(postId)

        assertNotNull(res)
        assertEquals(otherPostId, res.id)
    }
}
