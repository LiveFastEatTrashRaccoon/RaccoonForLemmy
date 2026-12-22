package com.livefast.eattrash.raccoonforlemmy.unit.ban

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError

interface BanUserMvi : Mvi<BanUserMvi.Intent, BanUserMvi.UiState, BanUserMvi.Effect> {
    sealed interface Intent {
        data class SetText(val value: String) : Intent

        data class ChangePermanent(val value: Boolean) : Intent

        data class ChangeRemoveData(val value: Boolean) : Intent

        data object DecrementDays : Intent

        data object IncrementDays : Intent

        data object Submit : Intent
    }

    data class UiState(
        val permanent: Boolean = true,
        val days: Int = 1,
        val targetBanValue: Boolean = false,
        val removeData: Boolean = false,
        val text: String = "",
        val textError: ValidationError? = null,
        val loading: Boolean = false,
    )

    sealed interface Effect {
        data object Success : Effect

        data object Failure : Effect
    }
}
