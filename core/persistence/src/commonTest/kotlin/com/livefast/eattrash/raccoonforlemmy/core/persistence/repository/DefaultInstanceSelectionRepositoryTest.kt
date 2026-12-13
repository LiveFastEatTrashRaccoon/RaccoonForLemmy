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
import kotlin.test.assertTrue

class DefaultInstanceSelectionRepositoryTest {
    private val keyStore =
        mock<TemporaryKeyStore>(MockMode.autoUnit) {
            everySuspend { containsKey("customInstances") } returns true
        }

    private val sut = DefaultInstanceSelectionRepository(keyStore)

    @Test
    fun `given empty when get all then result is as expected`() = runTest {
        everySuspend { keyStore.get("customInstances", any<List<String>>()) } returns emptyList()

        val res = sut.getAll()

        assertTrue(res.isEmpty())
    }

    @Test
    fun `given not empty when get all then result is as expected`() = runTest {
        everySuspend { keyStore.get("customInstances", any<List<String>>()) } returns listOf("lemmy.world")

        val res = sut.getAll()

        assertTrue(res.isNotEmpty())
        assertEquals("lemmy.world", res.first())
    }

    @Test
    fun `when update all then result is as expected`() = runTest {
        val values = listOf("lemmy.world", "lemmy.ml")
        sut.updateAll(values)

        verifySuspend {
            keyStore.save("customInstances", values)
        }
    }

    @Test
    fun `given not already present when add then result is as expected`() = runTest {
        everySuspend { keyStore.get("customInstances", any<List<String>>()) } returns listOf("lemmy.world")

        sut.add("lemmy.ml")

        verifySuspend {
            keyStore.save("customInstances", listOf("lemmy.ml", "lemmy.world"))
        }
    }

    @Test
    fun `given already present when add then result is as expected`() = runTest {
        everySuspend { keyStore.get("customInstances", any<List<String>>()) } returns listOf("lemmy.world")

        sut.add("lemmy.world")

        verifySuspend {
            keyStore.save("customInstances", listOf("lemmy.world"))
        }
    }

    @Test
    fun `when remove then result is as expected`() = runTest {
        everySuspend { keyStore.get("customInstances", any<List<String>>()) } returns listOf("lemmy.world", "lemmy.ml")

        sut.remove("lemmy.ml")

        verifySuspend {
            keyStore.save("customInstances", listOf("lemmy.world"))
        }
    }
}
