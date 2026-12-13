package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultCommunityPreferredLanguageRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)

    private val sut = DefaultCommunityPreferredLanguageRepository(keyStore = keyStore)

    @Test
    fun `given empty initial state when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()

        sut.save("!raccoonforlemmy@lemmy.world", 1)

        verifySuspend {
            keyStore.save(KEY, listOf("!raccoonforlemmy@lemmy.world:1"))
        }
    }

    @Test
    fun `given community already existing when save then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!raccoonforlemmy@lemmy.world:0")

        sut.save("!raccoonforlemmy@lemmy.world", 1)

        verifySuspend {
            keyStore.save(KEY, listOf("!raccoonforlemmy@lemmy.world:1"))
        }
    }

    @Test
    fun `given community already existing when save null then value is removed`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!raccoonforlemmy@lemmy.world:0")

        sut.save("!raccoonforlemmy@lemmy.world", null)

        verifySuspend {
            keyStore.save(KEY, emptyList())
        }
    }

    @Test
    fun `given other community already existing when save then both values are stored`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!test@lemmy.world:1")

        sut.save("!raccoonforlemmy@lemmy.world", 1)

        verifySuspend {
            keyStore.save(KEY, listOf("!test@lemmy.world:1", "!raccoonforlemmy@lemmy.world:1"))
        }
    }

    @Test
    fun `given other community already existing when save null then value is removed but the other is not`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!test@lemmy.world:1")

        sut.save("!raccoonforlemmy@lemmy.world", null)

        verifySuspend {
            keyStore.save(KEY, listOf("!test@lemmy.world:1"))
        }
    }

    @Test
    fun `given empty initial state when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns emptyList()

        val res = sut.get("!raccoonforlemmy@lemmy.world")

        assertNull(res)
    }

    @Test
    fun `given community exists when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!raccoonforlemmy@lemmy.world:2")

        val res = sut.get("!raccoonforlemmy@lemmy.world")

        assertEquals(2, res)
    }

    @Test
    fun `given community does not exist when get then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY, emptyList()) } returns listOf("!test@lemmy.world:2")

        val res = sut.get("!raccoonforlemmy@lemmy.world")

        assertNull(res)
    }

    companion object {
        private const val KEY = "communityPreferredLanguage"
    }
}
