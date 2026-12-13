package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.FavoriteCommunityEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.FavoriteCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FavoriteCommunityModel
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

class DefaultFavoriteCommunityRepositoryTest {
    private val query = FakeQuery<FavoriteCommunityEntity>()
    private val dao =
        mock<FavoriteCommunityDao>(MockMode.autoUnit) {
            every { getAll(any()) } returns query
            every { getBy(communityId = any(), accountId = any()) } returns query
        }

    private val sut = DefaultFavoriteCommunityRepository(dao)

    @Test
    fun `given empty when get all then results are as expected`() = runTest {
        query.setItems(emptyList())

        val res = sut.getAll(1)

        assertTrue(res.isEmpty())
        verify {
            dao.getAll(1)
        }
    }

    @Test
    fun `given not empty when get all then results are as expected`() = runTest {
        query.setItems(
            listOf(
                createFakeFavoriteCommunityEntity(
                    id = 1,
                    accountId = 1,
                ),
            ),
        )

        val res = sut.getAll(1)

        assertTrue(res.isNotEmpty())
        assertEquals(1, res.first().id)
        verify {
            dao.getAll(1)
        }
    }

    @Test
    fun `given empty when get by then results are as expected`() = runTest {
        query.setItem(null)

        val res = sut.getBy(accountId = 1, communityId = 2)

        assertNull(res)
        verify {
            dao.getBy(communityId = 2, accountId = 1)
        }
    }

    @Test
    fun `given not empty when get by then results are as expected`() = runTest {
        query.setItem(
            createFakeFavoriteCommunityEntity(
                id = 2,
                accountId = 1,
            ),
        )

        val res = sut.getBy(accountId = 1, communityId = 3)

        assertNotNull(res)
        assertEquals(2, res.id)
        verify {
            dao.getBy(communityId = 3, accountId = 1)
        }
    }

    @Test
    fun `when create then interactions are as expected`() = runTest {
        query.setItem(
            createFakeFavoriteCommunityEntity(
                id = 2,
                accountId = 1,
            ),
        )

        val model = FavoriteCommunityModel(communityId = 3)
        val res = sut.create(model = model, accountId = 1)

        assertEquals(2, res)
        verify {
            dao.create(communityId = 3, accountId = 1)
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        query.setItem(
            createFakeFavoriteCommunityEntity(
                id = 2,
                accountId = 1,
            ),
        )

        val model = FavoriteCommunityModel(communityId = 3)
        sut.delete(accountId = 1, model = model)

        verify {
            dao.delete(2)
        }
    }

    private fun createFakeFavoriteCommunityEntity(id: Long = 0, communityId: Long = 0, accountId: Long = 0) =
        FavoriteCommunityEntity(
            id = id,
            communityId = communityId,
            account_id = accountId,
        )
}
