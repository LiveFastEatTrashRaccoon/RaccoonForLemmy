package com.livefast.eattrash.raccoonforlemmy.unit.multicommunity.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.MultiCommunityModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.MultiCommunityRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommunityPaginationSpecification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
@AssistedInject
class MultiCommunityEditorViewModel(
    @Assisted private val communityId: Long?,
    private val multiCommunityRepository: MultiCommunityRepository,
    private val communityPaginationManager: CommunityPaginationManager,
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<
        MultiCommunityEditorMvi.Intent,
        MultiCommunityEditorMvi.UiState,
        MultiCommunityEditorMvi.Effect,
        >
    by DefaultMviDelegate(initialState = MultiCommunityEditorMvi.UiState()),
    MultiCommunityEditorMvi {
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

            uiState
                .map { it.searchText }
                .distinctUntilChanged()
                .drop(1)
                .debounce(1_000)
                .onEach {
                    refresh()
                }.launchIn(this)

            if (uiState.value.communities.isEmpty()) {
                val editedCommunity =
                    communityId?.let {
                        multiCommunityRepository.getById(it)
                    }
                updateState {
                    it.copy(selectedCommunityIds = editedCommunity?.communityIds.orEmpty())
                }
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: MultiCommunityEditorMvi.Intent) {
        when (intent) {
            is MultiCommunityEditorMvi.Intent.SelectImage -> handleSelectImage(intent.index)
            is MultiCommunityEditorMvi.Intent.SetName -> handleSetName(intent.value)
            is MultiCommunityEditorMvi.Intent.ToggleCommunity -> handleToggleCommunity(intent.id)
            is MultiCommunityEditorMvi.Intent.SetSearch -> handleSetSearch(intent.value)
            MultiCommunityEditorMvi.Intent.LoadNextPage -> handleLoadNextPage()
            MultiCommunityEditorMvi.Intent.Submit -> handleSubmit()
        }
    }

    private fun handleSetName(value: String) {
        viewModelScope.launch {
            updateState { it.copy(name = value) }
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        val editedCommunity =
            communityId?.let {
                multiCommunityRepository.getById(it)
            }
        val searchText = uiState.value.searchText
        communityPaginationManager.reset(
            CommunityPaginationSpecification.Subscribed(
                searchText = searchText,
            ),
        )
        updateState {
            it.copy(
                name = editedCommunity?.name.orEmpty(),
                icon = editedCommunity?.icon,
                refreshing = !initial,
                loading = false,
                canFetchMore = true,
            )
        }
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            return
        }

        val itemsToAdd = communityPaginationManager.loadNextPage()
        updateState {
            it.copy(
                communities = itemsToAdd,
                canFetchMore = communityPaginationManager.canFetchMore,
                loading = false,
                refreshing = false,
            )
        }
    }

    private fun handleSetSearch(value: String) {
        viewModelScope.launch {
            updateState { it.copy(searchText = value) }
        }
    }

    private fun handleSelectImage(index: Int?) {
        viewModelScope.launch {
            val image =
                if (index == null) {
                    null
                } else {
                    uiState.value.availableIcons[index]
                }
            updateState { it.copy(icon = image) }
        }
    }

    private fun handleToggleCommunity(communityId: Long) {
        viewModelScope.launch {
            val currentCommunityIds = uiState.value.selectedCommunityIds
            val shouldBeRemoved = currentCommunityIds.contains(communityId)
            val iconUrl =
                uiState.value.communities
                    .firstOrNull { c -> c.id == communityId }
                    ?.icon
            if (shouldBeRemoved) {
                updateState {
                    it.copy(
                        selectedCommunityIds = currentCommunityIds.removeMatching { id -> id == communityId },
                        availableIcons = it.availableIcons.removeMatching { url -> url == iconUrl },
                    )
                }
            } else {
                updateState {
                    it.copy(
                        selectedCommunityIds = currentCommunityIds + communityId,
                        availableIcons =
                        if (iconUrl != null) {
                            it.availableIcons + iconUrl
                        } else {
                            it.availableIcons
                        },
                    )
                }
            }
        }
    }

    private fun handleSubmit() {
        viewModelScope.launch {
            updateState { it.copy(nameError = null) }
        }
        val currentState = uiState.value
        var valid = true
        val name = currentState.name
        if (name.isEmpty()) {
            viewModelScope.launch {
                updateState { it.copy(nameError = ValidationError.MissingField) }
            }
            valid = false
        }
        if (!valid) {
            return
        }

        viewModelScope.launch {
            val icon = currentState.icon
            val communityIds = currentState.selectedCommunityIds
            val editedCommunity =
                communityId?.let {
                    multiCommunityRepository.getById(it)
                }
            val multiCommunity =
                editedCommunity?.copy(
                    name = name,
                    icon = icon,
                    communityIds = communityIds,
                ) ?: MultiCommunityModel(
                    name = name,
                    icon = icon,
                    communityIds = communityIds,
                )
            val accountId = accountRepository.getActive()?.id ?: return@launch
            if (multiCommunity.id == null) {
                val id = multiCommunityRepository.create(multiCommunity, accountId)
                notificationCenter.send(
                    NotificationCenterEvent.MultiCommunityCreated(multiCommunity.copy(id = id)),
                )
            } else {
                multiCommunityRepository.update(multiCommunity)
                notificationCenter.send(NotificationCenterEvent.MultiCommunityCreated(multiCommunity))
            }
            emitEffect(MultiCommunityEditorMvi.Effect.Close)
        }
    }

    companion object {
        fun getExtras(communityId: Long?) = CreationExtras {
            communityId?.let { this[KEY_COMMUNITY_ID] = it }
        }
    }
}

private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(MultiCommunityEditorViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface MultiCommunityEditorViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): MultiCommunityEditorViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID],
    )

    fun create(@Assisted communityId: Long?): MultiCommunityEditorViewModel
}
