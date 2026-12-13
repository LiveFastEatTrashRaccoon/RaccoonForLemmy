package com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

interface ImportSettingsUseCase {
    suspend operator fun invoke(content: String)
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultImportSettingsUseCase(
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
) : ImportSettingsUseCase {
    override suspend fun invoke(content: String) {
        val data: SerializableSettings = jsonSerializationStrategy.decodeFromString(content)
        val settings = data.toModel()
        val accountId = accountRepository.getActive()?.id ?: return
        settingsRepository.updateSettings(settings, accountId)
        settingsRepository.changeCurrentSettings(settings)
    }
}
