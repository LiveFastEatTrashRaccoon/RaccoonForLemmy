package com.livefast.eattrash.raccoonforlemmy.core.appearance.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor

data class ContentFontScales(
    val title: Float = FontScale.Normal.scaleFactor,
    val body: Float = FontScale.Normal.scaleFactor,
    val comment: Float = FontScale.Normal.scaleFactor,
    val ancillary: Float = FontScale.Normal.scaleFactor,
)

sealed interface ContentFontClass {
    data object Title : ContentFontClass

    data object Body : ContentFontClass

    data object Comment : ContentFontClass

    data object AncillaryText : ContentFontClass
}
