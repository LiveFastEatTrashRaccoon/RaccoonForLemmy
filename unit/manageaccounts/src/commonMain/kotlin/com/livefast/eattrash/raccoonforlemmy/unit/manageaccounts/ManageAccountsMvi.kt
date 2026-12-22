package com.livefast.eattrash.raccoonforlemmy.unit.manageaccounts

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel

interface ManageAccountsMvi : Mvi<ManageAccountsMvi.Intent, ManageAccountsMvi.UiState, ManageAccountsMvi.Effect> {
    sealed interface Intent {
        data class SwitchAccount(val index: Int) : Intent

        data class DeleteAccount(val index: Int) : Intent
    }

    data class UiState(
        val accounts: List<AccountModel> = emptyList(),
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
    )

    sealed interface Effect {
        data object Close : Effect
    }
}
