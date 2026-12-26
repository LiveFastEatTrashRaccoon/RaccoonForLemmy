package com.livefast.eattrash.raccoonforlemmy.unit.medialist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MediaModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.MediaRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class MediaListViewModel(
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val identityRepository: IdentityRepository,
    private val mediaRepository: MediaRepository,
    private val settingsRepository: SettingsRepository,
    private val themeRepository: ThemeRepository,
) : ViewModel(),
    MviDelegate<MediaListMvi.Intent, MediaListMvi.State, MediaListMvi.Effect>
    by DefaultMviDelegate(initialState = MediaListMvi.State()),
    MediaListMvi {
    private var currentPage = 1

    init {
        viewModelScope.launch {
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)

            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            autoloadImages = settings.autoLoadImages,
                            fullHeightImages = settings.fullHeightImages,
                            fullWidthImages = settings.fullWidthImages,
                        )
                    }
                }.launchIn(this)

            apiConfigurationRepository.instance
                .onEach { instance ->
                    updateState { it.copy(currentInstance = instance) }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: MediaListMvi.Intent) {
        when (intent) {
            MediaListMvi.Intent.Refresh -> handleRefresh()
            MediaListMvi.Intent.LoadNextPage -> handleLoadNextPage()
            is MediaListMvi.Intent.Delete -> handleDelete(intent.media)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        currentPage = 1
        updateState {
            it.copy(
                initial = initial,
                canFetchMore = true,
                refreshing = !initial,
                loading = false,
            )
        }
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        val refreshing = currentState.refreshing
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }
        updateState { it.copy(loading = true) }

        val auth = identityRepository.authToken.value
        val itemsToAdd =
            mediaRepository.getAll(
                auth = auth,
                page = currentPage,
            )
        if (itemsToAdd.isNotEmpty()) {
            currentPage++
        }
        updateState {
            val newItems =
                if (refreshing) {
                    itemsToAdd
                } else {
                    it.media + itemsToAdd
                }
            it.copy(
                media = newItems,
                loading = false,
                canFetchMore = itemsToAdd.isNotEmpty(),
                refreshing = false,
                initial = false,
            )
        }
    }

    private fun handleDelete(media: MediaModel) {
        viewModelScope.launch {
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                mediaRepository.delete(
                    auth = auth,
                    media = media,
                )
                updateState { it.copy(media = it.media.removeMatching { m -> m.alias == media.alias }) }
                emitEffect(MediaListMvi.Effect.Success)
            } ?: emitEffect(MediaListMvi.Effect.Failure)
        }
    }
}
