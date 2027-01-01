package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.DraftEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DraftCreateParams
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DraftDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DraftUpdateParams
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftType
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultDraftRepositoryTest {
    private val query = FakeQuery<DraftEntity>()
    private val dao =
        mock<DraftDao>(MockMode.autoUnit) {
            every { getBy(any()) } returns query
            every { getAllBy(type = any(), accountId = any()) } returns query
        }

    private val sut = DefaultDraftRepository(dao)

    @Test
    fun `given not existing when get by then result is as expected`() = runTest {
        query.setItem(null)

        val res = sut.getBy(1)

        assertNull(res)
        verify {
            dao.getBy(1)
        }
    }

    @Test
    fun `given existing when get by then result is as expected`() = runTest {
        query.setItem(createFakeDraftEntity(1))

        val res = sut.getBy(1)

        assertNotNull(res)
        assertEquals(1, res.id)
        verify {
            dao.getBy(1)
        }
    }

    @Test
    fun `given empty when get all by posts then result is as expected`() = runTest {
        query.setItems(emptyList())

        val res = sut.getAll(type = DraftType.Post, accountId = 1)

        assertTrue(res.isEmpty())
        verify {
            dao.getAllBy(0, 1)
        }
    }

    @Test
    fun `given empty when get all by comments then result is as expected`() = runTest {
        query.setItems(emptyList())

        val res = sut.getAll(type = DraftType.Comment, accountId = 1)

        assertTrue(res.isEmpty())
        verify {
            dao.getAllBy(1, 1)
        }
    }

    @Test
    fun `given not empty when get all by posts then result is as expected`() = runTest {
        query.setItems(listOf(createFakeDraftEntity(id = 2)))

        val res = sut.getAll(type = DraftType.Post, accountId = 1)

        assertTrue(res.isNotEmpty())
        assertEquals(2, res.first().id)
        verify {
            dao.getAllBy(0, 1)
        }
    }

    @Test
    fun `when create then interactions are as expected`() = runTest {
        val text = "text"
        val model =
            DraftModel(
                body = text,
                type = DraftType.Post,
                communityId = 3,
            )

        sut.create(model, 1)

        verify {
            dao.create(
                DraftCreateParams(
                    type = 0,
                    body = text,
                    title = null,
                    url = null,
                    postId = null,
                    parentId = null,
                    communityId = 3,
                    languageId = null,
                    nsfw = null,
                    date = null,
                    info = null,
                    accountId = 1,
                ),
            )
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        val text = "text"
        val model =
            DraftModel(
                id = 1,
                body = text,
                type = DraftType.Post,
                communityId = 3,
            )

        sut.update(model)

        verify {
            dao.update(
                DraftUpdateParams(
                    id = 1,
                    body = text,
                    title = null,
                    url = null,
                    communityId = 3,
                    languageId = null,
                    nsfw = null,
                    date = null,
                    info = null,
                ),
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        sut.delete(1)

        verify {
            dao.delete(1)
        }
    }

    private fun createFakeDraftEntity(id: Long = 0) = DraftEntity(
        id = id,
        title = null,
        body = "",
        type = 0,
        postId = null,
        parentId = null,
        account_id = 0,
        communityId = null,
        languageId = null,
        url = null,
        nsfw = 0,
        info = null,
        date = null,
    )
}
