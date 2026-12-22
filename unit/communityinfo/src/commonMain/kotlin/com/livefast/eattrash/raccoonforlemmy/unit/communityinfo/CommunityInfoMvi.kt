package com.livefast.eattrash.raccoonforlemmy.unit.communityinfo

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel

interface CommunityInfoMvi : Mvi<CommunityInfoMvi.Intent, CommunityInfoMvi.UiState, CommunityInfoMvi.Effect> {
    sealed interface Intent

    data class UiState(
        val community: CommunityModel = CommunityModel(),
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val moderators: List<UserModel> = emptyList(),
    )

    sealed interface Effect
}
