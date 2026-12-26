package com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.MultiCommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions.ManageSubscriptionsMvi.Effect
import com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions.ManageSubscriptionsMvi.Intent
import com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions.ManageSubscriptionsMvi.UiState

interface ManageSubscriptionsMvi : Mvi<Intent, UiState, Effect> {
    sealed interface Intent {
        data object Refresh : Intent

        data object HapticIndication : Intent

        data class Unsubscribe(val id: Long) : Intent

        data class DeleteMultiCommunity(val id: Long) : Intent

        data class ToggleFavorite(val id: Long) : Intent

        data class SetSearch(val value: String) : Intent

        data object LoadNextPage : Intent
    }

    data class UiState(
        val initial: Boolean = true,
        val refreshing: Boolean = false,
        val multiCommunities: List<MultiCommunityModel> = emptyList(),
        val communities: List<CommunityModel> = emptyList(),
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val searchText: String = "",
        val canFetchMore: Boolean = true,
        val loading: Boolean = false,
    ) {
        val canLoadMore: Boolean
            get() {
                val isBusy = initial || loading || refreshing
                return canFetchMore && !isBusy
            }
    }

    sealed interface Effect {
        data object BackToTop : Effect

        data object Success : Effect
    }
}
