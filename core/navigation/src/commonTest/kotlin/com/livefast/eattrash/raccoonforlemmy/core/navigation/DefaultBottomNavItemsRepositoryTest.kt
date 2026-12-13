package com.livefast.eattrash.raccoonforlemmy.core.navigation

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

class DefaultBottomNavItemsRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val sut =
        DefaultBottomNavItemsRepository(
            keyStore = keyStore,
        )

    @Test
    fun `given no data when get for anonymous user then result and interactions is as expected`() = runTest {
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns emptyList()

        val res = sut.get(null)

        assertEquals(BottomNavItemsRepository.DEFAULT_ITEMS, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.items", emptyList())
        }
    }

    @Test
    fun `given data when get for anonymous user then result and interactions is as expected`() = runTest {
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns ITEMS_IDS

        val res = sut.get(null)

        assertEquals(ITEMS, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.items", emptyList())
        }
    }

    @Test
    fun `given no data when get for logged user then result and interactions is as expected`() = runTest {
        val accountId = 1L
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns emptyList()

        val res = sut.get(accountId)

        assertEquals(BottomNavItemsRepository.DEFAULT_ITEMS, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
        }
    }

    @Test
    fun `given data when get for logged user then result and interactions is as expected`() = runTest {
        val accountId = 1L
        everySuspend { keyStore.get(any(), any<List<String>>()) } returns ITEMS_IDS

        val res = sut.get(accountId)

        assertEquals(ITEMS, res)
        verifySuspend {
            keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
        }
    }

    @Test
    fun `given data for other user when get for logged account then result and interactions is as expected`() =
        runTest {
            val otherAccountId = 1L
            val accountId = 2L
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$otherAccountId.items",
                    any<List<String>>(),
                )
            } returns ITEMS_IDS
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$accountId.items",
                    any<List<String>>(),
                )
            } returns emptyList()

            val res = sut.get(accountId)

            assertEquals(BottomNavItemsRepository.DEFAULT_ITEMS, res)
            verifySuspend {
                keyStore.get("$KEY_PREFIX.$accountId.items", emptyList())
            }
        }

    @Test
    fun `given data for other user when get for anonymous account then result and interactions is as expected`() =
        runTest {
            val otherAccountId = 1
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.$otherAccountId.items",
                    any<List<String>>(),
                )
            } returns ITEMS_IDS
            everySuspend {
                keyStore.get(
                    "$KEY_PREFIX.items",
                    any<List<String>>(),
                )
            } returns emptyList()

            val res = sut.get(null)

            assertEquals(BottomNavItemsRepository.DEFAULT_ITEMS, res)
            verifySuspend {
                keyStore.get("$KEY_PREFIX.items", emptyList())
            }
        }

    @Test
    fun `when update anonymous user then interactions are as expected`() = runTest {
        sut.update(accountId = null, items = ITEMS)

        verifySuspend {
            keyStore.save("$KEY_PREFIX.items", ITEMS_IDS)
        }
    }

    @Test
    fun `when update logged user then interactions are as expected`() = runTest {
        val accountId = 1L

        sut.update(accountId = accountId, items = ITEMS)

        verifySuspend {
            keyStore.save("$KEY_PREFIX.$accountId.items", ITEMS_IDS)
        }
    }

    companion object {
        private val ITEMS_IDS = listOf("0", "1", "3", "2", "4")
        private val ITEMS =
            listOf(
                TabNavigationSection.Home,
                TabNavigationSection.Explore,
                TabNavigationSection.Profile,
                TabNavigationSection.Inbox,
                TabNavigationSection.Settings,
            )
        private const val KEY_PREFIX = "BottomNavItemsRepository"
    }
}
