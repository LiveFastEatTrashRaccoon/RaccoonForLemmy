package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel

interface ProfileMainMvi : Mvi<ProfileMainMvi.Intent, ProfileMainMvi.UiState, ProfileMainMvi.Effect> {
    sealed interface Intent {
        data object Logout : Intent
    }

    data class UiState(val logged: Boolean? = null, val user: UserModel? = null)

    sealed interface Effect
}
