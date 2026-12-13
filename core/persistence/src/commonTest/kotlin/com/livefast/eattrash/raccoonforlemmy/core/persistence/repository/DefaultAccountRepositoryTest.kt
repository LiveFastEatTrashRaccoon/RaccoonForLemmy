package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.core.persistence.AccountEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.AccountDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultAccountRepositoryTest {
    private val query = FakeQuery<AccountEntity>()
    private val dao =
        mock<AccountDao>(MockMode.autoUnit) {
            every { getActive() } returns query
            every { getAll() } returns query
            every { getBy(any(), any()) } returns query
        }

    private val sut = DefaultAccountRepository(dao)

    @Test
    fun `given no accounts when get all then result is as expected`() = runTest {
        query.setItems(emptyList())

        val res = sut.getAll()

        assertTrue(res.isEmpty())
    }

    @Test
    fun `given existing accounts when get all then result is as expected`() = runTest {
        val accounts = listOf(createFakeEntity())
        query.setItems(accounts)

        val res = sut.getAll()

        assertTrue(res.size == 1)
    }

    @Test
    fun `given existing accounts when observe all then result is as expected`() = runTest {
        val accounts = listOf(createFakeEntity())
        every { dao.observeAll() } returns flowOf(accounts)

        sut.observeAll().test {
            val res = awaitItem()
            assertTrue(res.size == 1)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given active account when observe active then result is as expected`() = runTest {
        val account = createFakeEntity(id = 1, active = true, username = "user", instance = "inst", jwt = "jwt")
        every { dao.observeActive() } returns flowOf(account)

        sut.observeActive().test {
            val res = awaitItem()
            assertNotNull(res)
            assertEquals(1, res.id)
            assertEquals("jwt", res.jwt)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `given no active account when get active then result is as expected`() = runTest {
        query.setItem(null)

        val res = sut.getActive()

        assertNull(res)
    }

    @Test
    fun `given active account when get active then result is as expected`() = runTest {
        val account = createFakeEntity(active = true)
        query.setItem(account)

        val res = sut.getActive()

        assertNotNull(res)
    }

    @Test
    fun `given no account when get by then result is as expected`() = runTest {
        val username = "username"
        val instance = "instance"
        query.setItem(null)

        val res = sut.getBy(username, instance)

        assertNull(res)
    }

    @Test
    fun `given account when get by then result is as expected`() = runTest {
        val username = "username"
        val instance = "instance"
        val account = createFakeEntity(active = true, username = username, instance = instance)
        query.setItem(account)

        val res = sut.getBy(username, instance)

        assertNotNull(res)
    }

    @Test
    fun `when create then id is returned`() = runTest {
        val username = "username"
        val instance = "instance"
        val jwt = "jwt"
        val account = AccountModel(username = username, instance = instance, jwt = jwt)
        query.setItems(listOf(createFakeEntity(id = 1, jwt = jwt)))

        val id = sut.createAccount(account)

        assertEquals(1, id)
        verify {
            dao.create(
                username = username,
                instance = instance,
                jwt = jwt,
                avatar = null,
            )
        }
    }

    @Test
    fun `when create anonymous account then id is returned`() = runTest {
        val account = AccountModel(username = "", instance = "", jwt = "")
        query.setItems(listOf(createFakeEntity(id = 1, jwt = "")))

        val id = sut.createAccount(account)

        assertEquals(1, id)
        assertTrue(account.isAnonymous)
        verify {
            dao.create(
                username = "",
                instance = "",
                jwt = "",
                avatar = null,
            )
        }
    }

    @Test
    fun `when set active then result is as expected`() = runTest {
        sut.setActive(id = 1, active = true)

        verify {
            dao.setActive(1)
        }
    }

    @Test
    fun `when set inactive then interactions are as expected`() = runTest {
        sut.setActive(id = 1, active = false)

        verify {
            dao.setInactive(1)
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        val jwt = "jwt"
        val avatar = "avatar"
        sut.update(1, avatar = avatar, jwt = jwt)

        verify {
            dao.update(
                jwt = jwt,
                avatar = avatar,
                id = 1,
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

    private fun createFakeEntity(
        id: Long = 0,
        active: Boolean = false,
        username: String = "",
        instance: String = "",
        jwt: String? = null,
        avatar: String? = null,
    ) = AccountEntity(
        id = id,
        active = if (active) 1 else 0,
        username = username,
        instance = instance,
        jwt = jwt,
        avatar = avatar,
    )
}
