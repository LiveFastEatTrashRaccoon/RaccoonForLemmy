package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultCommunitySortRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val serializer =
        mock<SortSerializer> {
            every { deserializeMap(any()) } calls { (list: List<String>) ->
                list
                    .associate { s ->
                        val tokens = s.split(":").map { it.trim() }
                        tokens[0] to tokens[1].toInt()
                    }.toMutableMap()
            }
            every { serializeMap(any()) } calls { (map: Map<String, Int>) ->
                map
                    .map { entry ->
                        "${entry.key}:${entry.value}"
                    }.toList()
            }
        }

    private val sut =
        DefaultCommunitySortRepository(
            keyStore = keyStore,
            serializer = serializer,
        )

    @Test
    fun `given empty initial state when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()
        sut.save(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given community already existing when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("$HANDLE:0")

        sut.save(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given other community already existing when save then both values are stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!test@lemmy.world:1")

        sut.save(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY, listOf("!test@lemmy.world:1", "$HANDLE:1"))
        }
    }

    @Test
    fun `given empty initial state when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()

        val res = sut.get(HANDLE)

        assertNull(res)
    }

    @Test
    fun `given community exists when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("$HANDLE:2")

        val res = sut.get(HANDLE)

        assertEquals(2, res)
    }

    @Test
    fun `given community does not exist when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!test@lemmy.world:2")

        val res = sut.get(HANDLE)

        assertNull(res)
    }

    companion object {
        private const val KEY = "communitySort"
        private const val HANDLE = "!raccoonforlemmy@lemmy.world"
    }
}
