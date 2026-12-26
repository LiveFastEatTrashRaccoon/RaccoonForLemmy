package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

sealed interface InboxCardType {
    data object Mention : InboxCardType

    data object Reply : InboxCardType
}
