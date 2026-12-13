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

class DefaultPostLastSeenDateRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val serializer =
        mock<LongToLongMapSerializer> {
            every { deserializeMap(any()) } calls { (list: List<String>) ->
                list
                    .associate { s ->
                        val tokens = s.split(":").map { it.trim() }
                        tokens[0].toLong() to tokens[1].toLong()
                    }.toMutableMap()
            }
            every { serializeMap(any()) } calls { (map: Map<Long, Long>) ->
                map
                    .map { entry ->
                        "${entry.key}:${entry.value}"
                    }.toList()
            }
        }

    private val sut =
        DefaultPostLastSeenDateRepository(
            keyStore = keyStore,
            serializer = serializer,
        )

    @Test
    fun `given empty initial state when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()
        sut.save(1L, 2L)

        verifySuspend {
            keyStore.save(KEY, listOf("1:2"))
        }
    }

    @Test
    fun `given entry already existing when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("1:2")

        sut.save(1, 3)

        verifySuspend {
            keyStore.save(KEY, listOf("1:3"))
        }
    }

    @Test
    fun `given other entry already existing when save then both values are stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("1:2")

        sut.save(3, 4)

        verifySuspend {
            keyStore.save(KEY, listOf("1:2", "3:4"))
        }
    }

    @Test
    fun `given empty initial state when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()

        val res = sut.get(1L)

        assertNull(res)
    }

    @Test
    fun `given community exists when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("1:2")

        val res = sut.get(1L)

        assertEquals(2, res)
    }

    @Test
    fun `given community does not exist when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("1:2")

        val res = sut.get(3L)

        assertNull(res)
    }

    companion object {
        private const val KEY = "postLastSeenDate"
    }
}
