package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultDomainBlocklistRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val sut =
        DefaultDomainBlocklistRepository(
            keyStore = keyStore,
        )

    @Test
    fun `given no data when get for anonymous user then result and interactions is as expected`() = runTest {
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns emptyList()

        val res = sut.get(null)

        assertEquals(emptyList(), res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.items", emptyList())
        }
    }

    @Test
    fun `given data when get for anonymous user then result and interactions is as expected`() = runTest {
        val fakeList = listOf("example.org")
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns fakeList

        val res = sut.get(null)

        assertEquals(fakeList, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.items", emptyList())
        }
    }

    @Test
    fun `given no data when get for logged user then result and interactions is as expected`() = runTest {
        val accountId = 1L
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns emptyList()

        val res = sut.get(accountId)

        assertEquals(emptyList(), res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
        }
    }

    @Test
    fun `given data when get for logged user then result and interactions is as expected`() = runTest {
        val accountId = 1L
        val fakeList = listOf("example.org")
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns fakeList

        val res = sut.get(accountId)

        assertEquals(fakeList, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
        }
    }

    @Test
    fun `given data for other user when get for logged account then result and interactions is as expected`() =
        runTest {
            val otherAccountId = 1L
            val accountId = 2L
            val fakeList = listOf("example.org")
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$otherAccountId.items",
                    any<List<String>>(),
                )
            } returns fakeList
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$accountId.items",
                    any<List<String>>(),
                )
            } returns emptyList()

            val res = sut.get(accountId)

            assertEquals(emptyList(), res)
            verifySuspend {
                keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
            }
        }

    @Test
    fun `given data for other user when get for anonymous account then result and interactions is as expected`() =
        runTest {
            val otherAccountId = 1
            val fakeList = listOf("example.org")
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$otherAccountId.items",
                    any<List<String>>(),
                )
            } returns fakeList
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.items",
                    any<List<String>>(),
                )
            } returns emptyList()

            val res = sut.get(null)

            assertEquals(emptyList(), res)
            verifySuspend {
                keyStore.get("$KEY_PREFIX.items", emptyList())
            }
        }

    @Test
    fun `when update anonymous user then interactions are as expected`() = runTest {
        val fakeList = listOf("example.org")
        sut.update(accountId = null, items = fakeList)

        verifySuspend {
            keyStore.save("$KEY_PREFIX.items", fakeList)
        }
    }

    @Test
    fun `when update logged user then interactions are as expected`() = runTest {
        val accountId = 1L
        val fakeList = listOf("example.org")

        sut.update(accountId = accountId, items = fakeList)

        verifySuspend {
            keyStore.save("$KEY_PREFIX.$accountId.items", fakeList)
        }
    }

    companion object {
        private const val KEY_PREFIX = "DomainBlocklistRepository"
    }
}
