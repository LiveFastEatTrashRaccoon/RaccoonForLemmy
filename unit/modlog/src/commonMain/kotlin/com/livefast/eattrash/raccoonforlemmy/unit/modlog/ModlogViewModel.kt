package com.livefast.eattrash.raccoonforlemmy.unit.modlog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.ModlogRepository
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
class ModlogViewModel(
    @Assisted private val communityId: Long,
    private val themeRepository: ThemeRepository,
    private val identityRepository: IdentityRepository,
    private val modlogRepository: ModlogRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel(),
    MviDelegate<ModlogMvi.Intent, ModlogMvi.UiState, ModlogMvi.Effect> by
    DefaultMviDelegate(initialState = ModlogMvi.UiState()),
    ModlogMvi {
    private var currentPage: Int = 1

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
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                        )
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: ModlogMvi.Intent) {
        when (intent) {
            ModlogMvi.Intent.Refresh -> handleRefresh()
            ModlogMvi.Intent.LoadNextPage -> handleLoadNextPage()
        }
    }

    private fun handleRefresh() {
        refresh()
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun refresh(initial: Boolean = false) {
        viewModelScope.launch {
            currentPage = 1
            updateState {
                it.copy(
                    canFetchMore = true,
                    refreshing = !initial,
                    initial = initial,
                    loading = false,
                )
            }
            loadNextPage()
        }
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
            val auth = identityRepository.authToken.value.orEmpty()
            val refreshing = currentState.refreshing
            val itemList =
                modlogRepository.getItems(
                    auth = auth,
                    communityId = communityId.takeIf { it != 0L },
                    page = currentPage,
                )
            val itemsToAdd = itemList.orEmpty()
            updateState {
                val modlogItems =
                    if (refreshing) {
                        itemsToAdd
                    } else {
                        it.items + itemsToAdd
                    }
                it.copy(
                    items = modlogItems,
                    loading = false,
                    canFetchMore = itemList?.isEmpty() != true,
                    refreshing = false,
                    initial = false,
                )
            }
            if (!itemList.isNullOrEmpty()) {
                currentPage++
            }
        }
    }

    companion object {
        fun getExtras(communityId: Long) = CreationExtras {
            this[KEY_COMMUNITY_ID] = communityId
        }
    }
}

private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(ModlogViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface ModlogViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): ModlogViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID] ?: error("communityId argument not found"),
    )

    fun create(@Assisted communityId: Long): ModlogViewModel
}
