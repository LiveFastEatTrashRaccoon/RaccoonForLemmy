package com.livefast.eattrash.raccoonforlemmy.core.commonui.modals

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle

data class CustomModalBottomSheetItem(
    val leadingContent: @Composable (() -> Unit)? = null,
    val label: String,
    val subtitle: String? = null,
    val customLabelStyle: TextStyle? = null,
    val trailingContent: @Composable (() -> Unit)? = null,
)
