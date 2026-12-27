package com.livefast.eattrash.raccoonforlemmy.unit.zoomableimage

import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.epochMillis
import com.livefast.eattrash.raccoonforlemmy.core.utils.gallery.GalleryHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.gallery.download
import com.livefast.eattrash.raccoonforlemmy.core.utils.imageload.ImagePreloadManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCall
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AssistedInject
class ZoomableImageViewModel(
    @Assisted private val url: String,
    private val settingsRepository: SettingsRepository,
    private val shareHelper: ShareHelper,
    private val galleryHelper: GalleryHelper,
    private val imagePreloadManager: ImagePreloadManager,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    MviDelegate<ZoomableImageMvi.Intent, ZoomableImageMvi.UiState, ZoomableImageMvi.Effect>
    by DefaultMviDelegate(initialState = ZoomableImageMvi.UiState()),
    ZoomableImageMvi {
    init {
        viewModelScope.launch {
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState { it.copy(autoLoadImages = settings.autoLoadImages) }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: ZoomableImageMvi.Intent) {
        when (intent) {
            is ZoomableImageMvi.Intent.SaveToGallery -> handleSaveToGallery(intent.source)

            is ZoomableImageMvi.Intent.ChangeContentScale -> handleChangeContentScale(intent.contentScale)

            is ZoomableImageMvi.Intent.ShareImageModeSelected.ModeFile ->
                handleShareImageFile(
                    url = intent.url,
                    folder = intent.source,
                )

            is ZoomableImageMvi.Intent.ShareImageModeSelected.ModeUrl -> handleShareImageUrl(intent.url)
        }
    }

    private fun handleSaveToGallery(folder: String) {
        if (uiState.value.loading) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val imageSourcePath = settingsRepository.currentSettings.value.imageSourcePath
            safeCallSuspend {
                val bytes = galleryHelper.download(url)
                val extension = url.extractExtension()
                withContext(dispatcher) {
                    galleryHelper.saveToGallery(
                        bytes = bytes,
                        name = "${epochMillis()}$extension",
                        additionalPathSegment = folder.takeIf { imageSourcePath },
                    )
                }
                updateState { it.copy(loading = false) }
                emitEffect(ZoomableImageMvi.Effect.ShareSuccess)
            } ?: run {
                updateState { it.copy(loading = false) }
                emitEffect(ZoomableImageMvi.Effect.ShareFailure)
            }
        }
    }

    private fun handleShareImageUrl(url: String) {
        safeCall {
            shareHelper.share(url)
        }
    }

    private fun handleShareImageFile(url: String, folder: String) {
        if (uiState.value.loading) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val imageSourcePath = settingsRepository.currentSettings.value.imageSourcePath
            safeCallSuspend {
                val bytes = galleryHelper.download(url)
                val extension = url.extractExtension()
                val path =
                    withContext(dispatcher) {
                        galleryHelper.saveToGallery(
                            bytes = bytes,
                            name = "${epochMillis()}$extension",
                            additionalPathSegment = folder.takeIf { imageSourcePath },
                        )
                    }
                updateState { it.copy(loading = false) }
                if (path != null) {
                    shareHelper.shareImage(path)
                } else {
                    emitEffect(ZoomableImageMvi.Effect.ShareFailure)
                }
            } ?: run {
                updateState { it.copy(loading = false) }
                emitEffect(ZoomableImageMvi.Effect.ShareFailure)
            }
        }
    }

    private fun handleChangeContentScale(contentScale: ContentScale) {
        imagePreloadManager.remove(url)
        viewModelScope.launch {
            updateState {
                it.copy(contentScale = contentScale)
            }
        }
    }

    companion object {
        fun getExtras(url: String) = CreationExtras {
            this[KEY_URL] = url
        }
    }
}

private val KEY_URL = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(ZoomableImageViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface ZoomableImageViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): ZoomableImageViewModel = create(
        url = extras[KEY_URL] ?: error("url argument not found"),
    )

    fun create(@Assisted url: String): ZoomableImageViewModel
}

private fun String.extractExtension(): String = let { s ->
    val idx = s.lastIndexOf(".").takeIf { it >= 0 } ?: s.length
    s.substring(idx).takeIf { it.isNotEmpty() } ?: ".jpeg"
}
