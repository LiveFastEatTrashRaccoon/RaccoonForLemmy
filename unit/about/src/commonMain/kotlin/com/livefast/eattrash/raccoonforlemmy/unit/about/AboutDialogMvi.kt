package com.livefast.eattrash.raccoonforlemmy.unit.about

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi

interface AboutDialogMvi : Mvi<AboutDialogMvi.Intent, AboutDialogMvi.UiState, AboutDialogMvi.Effect> {
    sealed interface Intent

    data class UiState(val version: String = "")

    sealed interface Effect
}
