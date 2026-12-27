package com.livefast.eattrash.raccoonforlemmy.core.utils.texttoolbar

internal data class CustomTextToolbarActions(
    val shareActionLabel: String,
    val quoteActionLabel: String?,
    val cancelActionLabel: String?,
    val onShare: (() -> Unit)? = null,
    val onQuote: (() -> Unit)? = null,
    val onCancel: (() -> Unit)? = null,
)
