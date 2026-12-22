package com.livefast.eattrash.raccoonforlemmy.feature.profile.menu

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi

interface ProfileSideMenuMvi : Mvi<ProfileSideMenuMvi.Intent, ProfileSideMenuMvi.State, ProfileSideMenuMvi.Effect> {
    sealed interface Intent

    data class State(
        val isModerator: Boolean = false,
        val canCreateCommunity: Boolean = false,
        val isBookmarksVisible: Boolean = true,
    )

    sealed interface Effect
}
