package com.livefast.eattrash.raccoonforlemmy.core.commonui.modals

internal sealed interface SortBottomSheetLevel {
    data object Main : SortBottomSheetLevel

    data object Top : SortBottomSheetLevel
}
