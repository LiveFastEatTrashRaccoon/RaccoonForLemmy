package com.livefast.eattrash.raccoonforlemmy.unit.instanceinfo

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType

interface InstanceInfoMvi : Mvi<InstanceInfoMvi.Intent, InstanceInfoMvi.UiState, InstanceInfoMvi.Effect> {
    sealed interface Intent {
        data object Refresh : Intent

        data object LoadNextPage : Intent

        data class ChangeSortType(val value: SortType) : Intent
    }

    data class UiState(
        val title: String = "",
        val description: String = "",
        val canFetchMore: Boolean = true,
        val refreshing: Boolean = false,
        val initial: Boolean = true,
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val loading: Boolean = false,
        val sortType: SortType = SortType.Active,
        val communities: List<CommunityModel> = emptyList(),
        val availableSortTypes: List<SortType> = emptyList(),
    ) {
        val canLoadMore: Boolean
            get() {
                val isBusy = initial || loading || refreshing
                return canFetchMore && !isBusy
            }
    }

    sealed interface Effect {
        data object BackToTop : Effect
    }
}
