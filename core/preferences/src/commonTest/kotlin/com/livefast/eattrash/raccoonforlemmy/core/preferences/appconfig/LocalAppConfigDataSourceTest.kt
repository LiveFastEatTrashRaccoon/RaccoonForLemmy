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
import kotlin.test.assertTrue

class LocalAppConfigDataSourceTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val sut =
        LocalAppConfigDataSource(
            keyStore = keyStore,
        )

    @Test
    fun `when get then result and interactions are as expected`() = runTest {
        everySuspend {
            keyStore.get(any<String>(), any<Boolean>())
        } returns true

        val res = sut.get()

        assertTrue(res.alternateMarkdownRenderingSettingsItemEnabled)

        verifySuspend {
            keyStore.get("AppConfig.alternateMarkdownRenderingSettingsItemEnabled", false)
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        sut.update(AppConfig(alternateMarkdownRenderingSettingsItemEnabled = true))

        verifySuspend {
            keyStore.save("AppConfig.alternateMarkdownRenderingSettingsItemEnabled", true)
        }
    }
}
