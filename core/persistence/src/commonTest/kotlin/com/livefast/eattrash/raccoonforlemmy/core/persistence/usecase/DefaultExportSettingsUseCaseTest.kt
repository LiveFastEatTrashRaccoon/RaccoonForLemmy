package com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultExportSettingsUseCaseTest {
    private val settingsRepository = mock<SettingsRepository>()
    private val sut = DefaultExportSettingsUseCase(settingsRepository)

    @Test
    fun `when invoked then result is as expected`() = runTest {
        val originalSettings = SettingsModel()
        every { settingsRepository.currentSettings } returns MutableStateFlow(originalSettings)

        val res = sut()

        val expected = jsonSerializationStrategy.encodeToString(originalSettings.toData())
        assertEquals(expected, res)
        verify { settingsRepository.currentSettings }
    }
}
