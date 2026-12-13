package com.livefast.eattrash.raccoonforlemmy.unit.userinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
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
class UserInfoViewModel(
    @Assisted private val userId: Long,
    @Assisted private val username: String,
    @Assisted private val otherInstance: String,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val itemCache: LemmyItemCache,
    private val siteRepository: SiteRepository,
) : ViewModel(),
    MviModelDelegate<UserInfoMviModel.Intent, UserInfoMviModel.UiState, UserInfoMviModel.Effect>
    by DefaultMviModelDelegate(initialState = UserInfoMviModel.UiState()),
    UserInfoMviModel {
    init {
        viewModelScope.launch {
            val user = itemCache.getUser(userId) ?: UserModel()
            updateState {
                it.copy(user = user)
            }
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState { it.copy(autoLoadImages = settings.autoLoadImages) }
                }.launchIn(this)

            if (uiState.value.moderatedCommunities.isEmpty()) {
                val updatedUser =
                    userRepository.get(
                        id = user.id,
                        username = username,
                        otherInstance = otherInstance,
                    )
                if (updatedUser != null) {
                    updateState {
                        it.copy(user = updatedUser)
                    }
                }
                val communities = userRepository.getModeratedCommunities(id = user.id)
                val admins = siteRepository.getAdmins(otherInstance = otherInstance)
                updateState {
                    it.copy(
                        moderatedCommunities = communities,
                        isAdmin = admins.any { a -> a.id == user.id },
                    )
                }
            }
        }
    }

    companion object {
        fun getExtras(userId: Long, username: String, otherInstance: String) = CreationExtras {
            this[KEY_USER_ID] = userId
            this[KEY_USERNAME] = username
            this[KEY_OTHER_INSTANCE] = otherInstance
        }
    }
}

private val KEY_USER_ID = CreationExtras.Key<Long>()
private val KEY_USERNAME = CreationExtras.Key<String>()
private val KEY_OTHER_INSTANCE = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(UserInfoViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface UserInfoViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): UserInfoViewModel = create(
        userId = extras[KEY_USER_ID] ?: error("userId argument not found"),
        username = extras[KEY_USERNAME] ?: error("username argument not found"),
        otherInstance = extras[KEY_OTHER_INSTANCE] ?: error("otherInstance argument not found"),
    )

    fun create(@Assisted userId: Long, @Assisted username: String, @Assisted otherInstance: String): UserInfoViewModel
}
