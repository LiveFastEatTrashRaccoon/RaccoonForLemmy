package com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultImportSettingsUseCaseTest {
    private val accountRepository = mock<AccountRepository>()
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val sut = DefaultImportSettingsUseCase(settingsRepository, accountRepository)

    @Test
    fun `when invoked then interactions are as expected`() = runTest {
        everySuspend { accountRepository.getActive() } returns
            AccountModel(
                id = 1,
                username = "",
                instance = "",
                jwt = "",
            )
        val originalSettings = SettingsModel()
        val input = jsonSerializationStrategy.encodeToString(originalSettings.toData())

        sut.invoke(input)

        verifySuspend {
            accountRepository.getActive()
            settingsRepository.updateSettings(settings = originalSettings, accountId = 1)
            settingsRepository.changeCurrentSettings(originalSettings)
        }
    }
}
