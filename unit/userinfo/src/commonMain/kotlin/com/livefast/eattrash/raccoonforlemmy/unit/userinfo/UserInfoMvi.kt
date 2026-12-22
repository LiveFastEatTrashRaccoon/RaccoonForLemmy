package com.livefast.eattrash.raccoonforlemmy.unit.userinfo

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel

interface UserInfoMvi : Mvi<UserInfoMvi.Intent, UserInfoMvi.UiState, UserInfoMvi.Effect> {
    sealed interface Intent

    data class UiState(
        val user: UserModel = UserModel(),
        val isAdmin: Boolean = false,
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val moderatedCommunities: List<CommunityModel> = emptyList(),
    )

    sealed interface Effect
}
