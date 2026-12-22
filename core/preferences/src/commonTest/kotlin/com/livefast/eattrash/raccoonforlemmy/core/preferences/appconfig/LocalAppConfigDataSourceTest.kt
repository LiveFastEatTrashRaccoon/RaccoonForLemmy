package com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig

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

class LocalAppConfigDataSourceTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val sut = LocalAppConfigDataSource(
        keyStore = keyStore,
    )

    @Test
    fun `when get then result and interactions are as expected`() = runTest {
        everySuspend {
            keyStore.get(any(), any<Int>())
        } returns 1

        val res = sut.get()

        assertEquals(1, res.version)

        verifySuspend {
            keyStore.get("AppConfig.version", 0)
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        sut.update(AppConfig(version = 1))

        verifySuspend {
            keyStore.save("AppConfig.version", 1)
        }
    }
}
