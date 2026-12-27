package com.livefast.eattrash.raccoonforlemmy.unit.editcommunity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityVisibilityType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.MediaRepository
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
import kotlinx.coroutines.launch

@AssistedInject
class EditCommunityViewModel(
    @Assisted private val communityId: Long?,
    private val identityRepository: IdentityRepository,
    private val communityRepository: CommunityRepository,
    private val mediaRepository: MediaRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    MviDelegate<EditCommunityMvi.Intent, EditCommunityMvi.UiState, EditCommunityMvi.Effect>
    by DefaultMviDelegate(initialState = EditCommunityMvi.UiState()),
    EditCommunityMvi {
    private var originalCommunity: CommunityModel? = null

    override fun reduce(intent: EditCommunityMvi.Intent) {
        when (intent) {
            EditCommunityMvi.Intent.Refresh -> handleRefresh()

            is EditCommunityMvi.Intent.IconSelected -> handleIconSelected(intent.value)

            is EditCommunityMvi.Intent.BannerSelected -> handleBannerSelected(intent.value)

            is EditCommunityMvi.Intent.ChangeDescription -> handleChangeDescription(intent.value)

            is EditCommunityMvi.Intent.ChangeTitle -> handleChangeTitle(intent.value)

            is EditCommunityMvi.Intent.ChangeName -> handleChangeName(intent.value)

            is EditCommunityMvi.Intent.ChangeNsfw -> handleChangeNsfw(intent.value)

            is EditCommunityMvi.Intent.ChangePostingRestrictedToMods ->
                handleChangePostingRestrictedToMods(intent.value)

            EditCommunityMvi.Intent.Submit -> handleSubmit()

            is EditCommunityMvi.Intent.ChangeVisibility -> handleChangeVisibility(intent.value)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleChangeDescription(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    description = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeTitle(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    title = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeName(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    name = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeNsfw(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    nsfw = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangePostingRestrictedToMods(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    postingRestrictedToMods = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private suspend fun refresh() {
        if (communityId == null) {
            return
        }
        updateState { it.copy(loading = true) }
        val auth = identityRepository.authToken.value.orEmpty()
        val community =
            communityRepository.get(
                auth = auth,
                id = communityId,
            )
        originalCommunity = community
        if (community != null) {
            updateState {
                it.copy(
                    name = community.name,
                    title = community.title,
                    icon = community.icon.orEmpty(),
                    banner = community.banner.orEmpty(),
                    description = community.description,
                    nsfw = community.nsfw,
                    postingRestrictedToMods = community.postingRestrictedToMods == true,
                    loading = false,
                    visibilityType = community.visibilityType,
                )
            }
        }
    }

    private fun handleIconSelected(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                updateState {
                    it.copy(
                        icon = url,
                        hasUnsavedChanges = true,
                        loading = false,
                    )
                }
            }
        }
    }

    private fun handleBannerSelected(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                updateState {
                    it.copy(
                        banner = url,
                        hasUnsavedChanges = true,
                        loading = false,
                    )
                }
            }
        }
    }

    private fun handleChangeVisibility(value: CommunityVisibilityType) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    visibilityType = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleSubmit() {
        val community = originalCommunity?.copy() ?: CommunityModel()
        val currentState = uiState.value

        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value.orEmpty()
                val newValue =
                    community.copy(
                        title = currentState.title,
                        description = currentState.description,
                        icon = currentState.icon,
                        banner = currentState.banner,
                        nsfw = currentState.nsfw,
                        postingRestrictedToMods = currentState.postingRestrictedToMods,
                        visibilityType = currentState.visibilityType,
                    )
                if (community.id == 0L) {
                    // creating a new community
                    val newCommunity =
                        communityRepository.create(
                            auth = auth,
                            community = newValue.copy(name = currentState.name),
                        )
                    originalCommunity = newCommunity
                } else {
                    // editing and existing community
                    communityRepository.update(
                        auth = auth,
                        community = newValue,
                    )
                }
                updateState {
                    it.copy(
                        loading = false,
                        hasUnsavedChanges = false,
                    )
                }
                emitEffect(
                    EditCommunityMvi.Effect.Success,
                )
            } ?: run {
                updateState { it.copy(loading = false) }
                emitEffect(
                    EditCommunityMvi.Effect.Failure,
                )
            }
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
@ViewModelAssistedFactoryKey(EditCommunityViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface EditCommunityViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): EditCommunityViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID],
    )

    fun create(@Assisted communityId: Long?): EditCommunityViewModel
}
