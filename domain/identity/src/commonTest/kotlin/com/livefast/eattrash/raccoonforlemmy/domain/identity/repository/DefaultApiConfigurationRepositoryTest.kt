package com.livefast.eattrash.raccoonforlemmy.domain.identity.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultApiConfigurationRepositoryTest {
    private val initialInstance = "lemmy.world"
    private val newInstance = "feddit.it"
    private val serviceProvider =
        mock<ServiceProvider>(MockMode.autoUnit) {
            every { defaultInstance } returns initialInstance
        }
    private val keyStore =
        mock<TemporaryKeyStore>(MockMode.autoUnit) {
            everySuspend { get(any(), any<String>()) } returns ""
        }
    private val sut =
        DefaultApiConfigurationRepository(
            serviceProvider = serviceProvider,
            keyStore = keyStore,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `when change instance then value is updated`() {
        val resBefore = sut.instance.value
        assertEquals(initialInstance, resBefore)

        sut.changeInstance(newInstance)

        verify {
            serviceProvider.changeInstance(newInstance)
        }
        verifySuspend {
            keyStore.save(any(), newInstance)
        }
    }
}
