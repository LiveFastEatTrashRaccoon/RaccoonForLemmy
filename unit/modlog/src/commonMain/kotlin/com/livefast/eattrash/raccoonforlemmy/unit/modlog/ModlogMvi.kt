package com.livefast.eattrash.raccoonforlemmy.unit.modlog

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ModlogItem

interface ModlogMvi : Mvi<ModlogMvi.Intent, ModlogMvi.UiState, ModlogMvi.Effect> {
    sealed interface Intent {
        data object Refresh : Intent

        data object LoadNextPage : Intent
    }

    data class UiState(
        val initial: Boolean = true,
        val refreshing: Boolean = false,
        val loading: Boolean = false,
        val canFetchMore: Boolean = true,
        val postLayout: PostLayout = PostLayout.Card,
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val items: List<ModlogItem> = emptyList(),
    )

    sealed interface Effect {
        data object BackToTop : Effect
    }
}
