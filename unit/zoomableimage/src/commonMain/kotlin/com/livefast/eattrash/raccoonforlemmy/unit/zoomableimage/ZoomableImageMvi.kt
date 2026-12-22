package com.livefast.eattrash.raccoonforlemmy.unit.zoomableimage

import androidx.compose.ui.layout.ContentScale
import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi

interface ZoomableImageMvi : Mvi<ZoomableImageMvi.Intent, ZoomableImageMvi.UiState, ZoomableImageMvi.Effect> {
    sealed interface Intent {
        data class SaveToGallery(val source: String) : Intent

        sealed interface ShareImageModeSelected : Intent {
            data class ModeUrl(val url: String) : ShareImageModeSelected

            data class ModeFile(val url: String, val source: String) : ShareImageModeSelected
        }

        data class ChangeContentScale(val contentScale: ContentScale) : Intent
    }

    data class UiState(
        val loading: Boolean = false,
        val autoLoadImages: Boolean = true,
        val contentScale: ContentScale = ContentScale.FillWidth,
    )

    sealed interface Effect {
        data object ShareSuccess : Effect

        data object ShareFailure : Effect
    }
}
