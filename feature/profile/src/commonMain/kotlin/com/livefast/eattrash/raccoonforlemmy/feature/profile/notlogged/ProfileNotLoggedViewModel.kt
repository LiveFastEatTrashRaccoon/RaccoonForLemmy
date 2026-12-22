package com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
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
class ProfileNotLoggedViewModel(private val identityRepository: IdentityRepository) :
    ViewModel(),
    MviDelegate<ProfileNotLoggedMvi.Intent, ProfileNotLoggedMvi.State, ProfileNotLoggedMvi.Effect>
    by DefaultMviDelegate(initialState = ProfileNotLoggedMvi.State()),
    ProfileNotLoggedMvi {
    init {
        viewModelScope.launch {
            identityRepository.isLogged
                .onEach { logged ->
                    val auth = identityRepository.authToken.value
                    updateState { it.copy(authError = !auth.isNullOrEmpty() && logged == false) }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: ProfileNotLoggedMvi.Intent) {
        when (intent) {
            ProfileNotLoggedMvi.Intent.Retry -> handleRetry()
        }
    }

    private fun handleRetry() {
        viewModelScope.launch {
            identityRepository.refreshLoggedState()
        }
    }
}
