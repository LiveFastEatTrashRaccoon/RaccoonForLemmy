package com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

interface ExportSettingsUseCase {
    suspend operator fun invoke(): String
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultExportSettingsUseCase(private val settingsRepository: SettingsRepository) : ExportSettingsUseCase {
    override suspend fun invoke(): String {
        val settings = settingsRepository.currentSettings.value
        val data = settings.toData()
        return jsonSerializationStrategy.encodeToString(data)
    }
}
