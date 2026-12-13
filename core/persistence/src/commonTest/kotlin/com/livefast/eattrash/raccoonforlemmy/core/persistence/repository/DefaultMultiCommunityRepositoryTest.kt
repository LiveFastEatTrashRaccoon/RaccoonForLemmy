package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.MultiCommunityEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.MultiCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.MultiCommunityModel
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

class DefaultMultiCommunityRepositoryTest {
    private val query = FakeQuery<MultiCommunityEntity>()
    private val dao =
        mock<MultiCommunityDao>(MockMode.autoUnit) {
            every { getAll(any()) } returns query
            every { getBy(name = any(), accountId = any()) } returns query
            every { getById(any()) } returns query
        }

    private val sut = DefaultMultiCommunityRepository(dao)

    @Test
    fun `given empty when get all then result is as expected`() = runTest {
        query.setItems(emptyList())

        val res = sut.getAll(1)

        assertTrue(res.isEmpty())
        verify {
            dao.getAll(1)
        }
    }

    @Test
    fun `given not empty when get all then result is as expected`() = runTest {
        query.setItems(listOf(createFakeMultiCommunityEntity(id = 2)))

        val res = sut.getAll(1)

        assertTrue(res.isNotEmpty())
        assertEquals(2, res.first().id)
        verify {
            dao.getAll(1)
        }
    }

    @Test
    fun `given empty when get by id then result is as expected`() = runTest {
        query.setItem(null)

        val res = sut.getById(1)

        assertNull(res)
        verify {
            dao.getById(1)
        }
    }

    @Test
    fun `given not empty when get by id then result is as expected`() = runTest {
        query.setItem(createFakeMultiCommunityEntity(id = 2))

        val res = sut.getById(2)

        assertNotNull(res)
        assertEquals(2, res.id)
        verify {
            dao.getById(2)
        }
    }

    @Test
    fun `when create then interactions are as expected`() = runTest {
        val model = MultiCommunityModel(name = "test", communityIds = listOf(1, 2, 3))
        query.setItem(createFakeMultiCommunityEntity(id = 2))

        val res = sut.create(model = model, accountId = 1)

        assertEquals(2, res)
        verify {
            dao.create(
                name = "test",
                icon = null,
                communityIds = "1,2,3",
                accountId = 1,
            )
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        val model =
            MultiCommunityModel(
                name = "test",
                id = 2,
                icon = "fake-icon",
                communityIds = listOf(1, 2, 3),
            )
        query.setItem(createFakeMultiCommunityEntity(id = 2))

        sut.update(model = model)

        verify {
            dao.update(
                id = 2,
                name = "test",
                icon = "fake-icon",
                communityIds = "1,2,3",
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        val model = MultiCommunityModel(name = "test", id = 2)
        query.setItem(createFakeMultiCommunityEntity(id = 2))

        sut.delete(model)

        verify {
            dao.delete(id = 2)
        }
    }

    private fun createFakeMultiCommunityEntity(
        id: Long,
        name: String = "",
        icon: String? = null,
        communityIds: String = "",
        accountId: Long? = null,
    ) = MultiCommunityEntity(
        id = id,
        name = name,
        icon = icon,
        communityIds = communityIds,
        account_id = accountId,
    )
}
