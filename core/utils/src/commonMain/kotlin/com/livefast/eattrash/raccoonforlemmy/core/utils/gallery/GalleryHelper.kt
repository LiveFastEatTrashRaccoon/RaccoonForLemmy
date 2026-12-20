package com.livefast.eattrash.raccoonforlemmy.core.utils.gallery

import androidx.compose.runtime.Composable

interface GalleryHelper {
    val supportsCustomPath: Boolean

    fun saveToGallery(
        bytes: ByteArray,
        name: String,
        additionalPathSegment: String? = null,
    ): Any?

    @Composable
    fun getImageFromGallery(result: (ByteArray) -> Unit)
}
