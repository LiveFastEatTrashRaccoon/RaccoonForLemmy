package com.livefast.eattrash.raccoonforlemmy.unit.communityinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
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
class CommunityInfoViewModel(
    @Assisted private val communityId: Long,
    @Assisted private val communityName: String,
    @Assisted private val otherInstance: String,
    private val communityRepository: CommunityRepository,
    private val settingsRepository: SettingsRepository,
    private val itemCache: LemmyItemCache,
) : ViewModel(),
    MviModelDelegate<CommunityInfoMviModel.Intent, CommunityInfoMviModel.UiState, CommunityInfoMviModel.Effect>
    by DefaultMviModelDelegate(initialState = CommunityInfoMviModel.UiState()),
    CommunityInfoMviModel {
    init {
        viewModelScope.launch {
            if (uiState.value.community.id == 0L) {
                val community = itemCache.getCommunity(communityId) ?: CommunityModel()
                updateState { it.copy(community = community) }
            }
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState { it.copy(autoLoadImages = settings.autoLoadImages) }
                }.launchIn(this)

            if (uiState.value.moderators.isEmpty()) {
                val community =
                    communityRepository.get(
                        id = communityId,
                        name = communityName,
                        instance = otherInstance,
                    )
                if (community != null) {
                    updateState { it.copy(community = community) }
                }
                val moderators =
                    communityRepository.getModerators(
                        id = communityId,
                    )
                updateState { it.copy(moderators = moderators) }
            }
        }
    }

    companion object {
        fun getExtras(communityId: Long, communityName: String, otherInstance: String) = CreationExtras {
            this[KEY_COMMUNITY_ID] = communityId
            this[KEY_COMMUNITY_NAME] = communityName
            this[KEY_OTHER_INSTANCE] = otherInstance
        }
    }
}

private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()
private val KEY_COMMUNITY_NAME = CreationExtras.Key<String>()
private val KEY_OTHER_INSTANCE = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(CommunityInfoViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface CommunityInfoViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): CommunityInfoViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID] ?: error("communityId argument not found"),
        communityName = extras[KEY_COMMUNITY_NAME] ?: error("communityName argument not found"),
        otherInstance = extras[KEY_OTHER_INSTANCE] ?: error("otherInstance argument not found"),
    )

    fun create(
        @Assisted communityId: Long,
        @Assisted communityName: String,
        @Assisted otherInstance: String,
    ): CommunityInfoViewModel
}
