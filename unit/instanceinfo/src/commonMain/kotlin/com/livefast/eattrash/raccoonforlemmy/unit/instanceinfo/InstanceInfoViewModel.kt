package com.livefast.eattrash.raccoonforlemmy.unit.instanceinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AssistedInject
class InstanceInfoViewModel(
    @Assisted private val url: String,
    private val siteRepository: SiteRepository,
    private val settingsRepository: SettingsRepository,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val communityPaginationManager: CommunityPaginationManager,
) : ViewModel(),
    MviDelegate<InstanceInfoMvi.Intent, InstanceInfoMvi.UiState, InstanceInfoMvi.Effect>
    by DefaultMviDelegate(initialState = InstanceInfoMvi.UiState()),
    InstanceInfoMvi {
    init {
        viewModelScope.launch {
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                        )
                    }
                }.launchIn(this)

            val metadata = siteRepository.getMetadata(url)
            val sortTypes = getSortTypesUseCase.getTypesForCommunities()
            if (metadata != null) {
                metadata.title
                updateState {
                    it.copy(
                        title = metadata.title,
                        description = metadata.description,
                        availableSortTypes = sortTypes,
                    )
                }
            }
            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: InstanceInfoMvi.Intent) {
        when (intent) {
            InstanceInfoMvi.Intent.LoadNextPage -> handleLoadNextPage()
            InstanceInfoMvi.Intent.Refresh -> handleRefresh()
            is InstanceInfoMvi.Intent.ChangeSortType -> handleChangeSortType(intent.value)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleLoadNextPage() {
        loadNextPage()
    }

    private suspend fun refresh(initial: Boolean = false) {
        val instance = url.replace("https://", "")
        communityPaginationManager.reset(
            CommunityPaginationSpecification.Instance(
                otherInstance = instance,
                sortType = uiState.value.sortType,
            ),
        )
        updateState {
            it.copy(
                canFetchMore = true,
                refreshing = !initial,
                loading = false,
                initial = initial,
            )
        }
        loadNextPage()
    }

    private fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            viewModelScope.launch {
                updateState { it.copy(refreshing = false) }
            }
            return
        }

        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val itemsToAdd = communityPaginationManager.loadNextPage()
            updateState {
                it.copy(
                    communities = itemsToAdd,
                    loading = false,
                    canFetchMore = communityPaginationManager.canFetchMore,
                    refreshing = false,
                )
            }
        }
    }

    private fun handleChangeSortType(value: SortType) {
        viewModelScope.launch {
            updateState { it.copy(sortType = value) }
            emitEffect(InstanceInfoMvi.Effect.BackToTop)
            refresh()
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
@ViewModelAssistedFactoryKey(InstanceInfoViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface InstanceInfoViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): InstanceInfoViewModel = create(
        url = extras[KEY_URL] ?: error("url argument not found"),
    )

    fun create(@Assisted url: String): InstanceInfoViewModel
}
