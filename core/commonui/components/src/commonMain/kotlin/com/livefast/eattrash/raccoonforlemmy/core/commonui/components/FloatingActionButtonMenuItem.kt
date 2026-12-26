package com.livefast.eattrash.raccoonforlemmy.core.commonui.components

import androidx.compose.ui.graphics.vector.ImageVector

data class FloatingActionButtonMenuItem(
    val icon: ImageVector,
    val text: String,
    val onSelected: (() -> Unit)? = null,
)
