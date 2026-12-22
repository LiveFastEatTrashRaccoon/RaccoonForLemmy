package com.livefast.eattrash.raccoonforlemmy.main

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel

interface RootMvi : Mvi<RootMvi.Intent, RootMvi.UiState, RootMvi.Effect> {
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
