package com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi

interface ProfileNotLoggedMvi :
    Mvi<ProfileNotLoggedMvi.Intent, ProfileNotLoggedMvi.State, ProfileNotLoggedMvi.Effect> {
    sealed interface Intent {
        data object Retry : Intent
    }

    data class State(val authError: Boolean = false)

    sealed interface Effect
}
