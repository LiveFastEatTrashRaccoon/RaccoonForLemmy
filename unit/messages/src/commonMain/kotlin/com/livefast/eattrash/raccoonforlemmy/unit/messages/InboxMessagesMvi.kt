package com.livefast.eattrash.raccoonforlemmy.unit.messages

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PrivateMessageModel

interface InboxMessagesMvi : Mvi<InboxMessagesMvi.Intent, InboxMessagesMvi.UiState, InboxMessagesMvi.Effect> {
    sealed interface Intent {
        data object Refresh : Intent

        data object LoadNextPage : Intent
    }

    data class UiState(
        val initial: Boolean = true,
        val refreshing: Boolean = false,
        val loading: Boolean = false,
        val canFetchMore: Boolean = true,
        val unreadOnly: Boolean = true,
        val currentUserId: Long = 0,
        val chats: List<PrivateMessageModel> = emptyList(),
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
    ) {
        val canLoadMore: Boolean
            get() {
                val isBusy = initial || loading || refreshing
                return canFetchMore && !isBusy
            }
    }

    sealed interface Effect {
        data class UpdateUnreadItems(val value: Int) : Effect

        data object BackToTop : Effect
    }
}
