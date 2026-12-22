package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.LogoutUseCase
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
class ProfileMainViewModel(private val identityRepository: IdentityRepository, private val logout: LogoutUseCase) :
    ViewModel(),
    MviDelegate<ProfileMainMvi.Intent, ProfileMainMvi.UiState, ProfileMainMvi.Effect>
    by DefaultMviDelegate(
        initialState = ProfileMainMvi.UiState(),
    ),
    ProfileMainMvi {
    init {
        viewModelScope.launch {
            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(logged = logged) }
                    if (logged == true) {
                        val userFromCache = identityRepository.cachedUser
                        updateState {
                            it.copy(user = userFromCache)
                        }
                    }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: ProfileMainMvi.Intent) {
        when (intent) {
            ProfileMainMvi.Intent.Logout -> handleLogout()
        }
    }

    private fun handleLogout() {
        viewModelScope.launch {
            logout()
        }
    }
}
