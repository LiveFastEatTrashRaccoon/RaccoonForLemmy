package com.livefast.eattrash.raccoonforlemmy.main

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel

interface RootMviModel : MviModel<RootMviModel.Intent, RootMviModel.UiState, RootMviModel.Effect> {
    sealed interface Intent

    data class UiState(
        val currentSettings: SettingsModel = SettingsModel(),
        val lang: String = "en",
        val useDynamicColors: Boolean = false,
        val uiFontScale: Float = FontScale.Normal.scaleFactor,
        val isInitialized: Boolean = false,
    )

    sealed interface Effect {
        data object InitializationFinished : Effect
    }
}
