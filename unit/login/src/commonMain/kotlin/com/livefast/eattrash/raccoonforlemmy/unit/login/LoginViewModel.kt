package com.livefast.eattrash.raccoonforlemmy.unit.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.LoginUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class LoginViewModel(
    apiConfigurationRepository: ApiConfigurationRepository,
    private val communityRepository: CommunityRepository,
    private val login: LoginUseCase,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<LoginMvi.Intent, LoginMvi.UiState, LoginMvi.Effect>
    by DefaultMviDelegate(initialState = LoginMvi.UiState()),
    LoginMvi {
    init {
        val instance = apiConfigurationRepository.instance.value
        viewModelScope.launch {
            updateState {
                it.copy(instanceName = instance)
            }
        }
    }

    override fun reduce(intent: LoginMvi.Intent) {
        when (intent) {
            LoginMvi.Intent.Confirm -> handleConfirm()
            is LoginMvi.Intent.SetInstanceName -> handleSetInstanceName(intent.value)
            is LoginMvi.Intent.SetPassword -> handleSetPassword(intent.value)
            is LoginMvi.Intent.SetTotp2faToken -> handleSetTotp2faToken(intent.value)
            is LoginMvi.Intent.SetUsername -> handleSetUsername(intent.value)
        }
    }

    private fun handleSetInstanceName(value: String) {
        viewModelScope.launch {
            updateState { it.copy(instanceName = value) }
        }
    }

    private fun handleSetUsername(value: String) {
        viewModelScope.launch {
            updateState { it.copy(username = value.trim()) }
        }
    }

    private fun handleSetPassword(value: String) {
        viewModelScope.launch {
            updateState { it.copy(password = value) }
        }
    }

    private fun handleSetTotp2faToken(value: String) {
        viewModelScope.launch {
            updateState { it.copy(totp2faToken = value) }
        }
    }

    private fun handleConfirm() {
        val currentState = uiState.value
        if (currentState.loading) {
            return
        }

        val instance = currentState.instanceName
        val username = currentState.username
        val password = currentState.password
        val totp2faToken = currentState.totp2faToken
        viewModelScope.launch {
            updateState {
                it.copy(
                    instanceNameError = null,
                    usernameError = null,
                    passwordError = null,
                )
            }
        }

        val valid =
            when {
                instance.isEmpty() -> {
                    viewModelScope.launch {
                        updateState {
                            it.copy(instanceNameError = ValidationError.MissingField)
                        }
                    }
                    false
                }

                username.isEmpty() -> {
                    viewModelScope.launch {
                        updateState {
                            it.copy(usernameError = ValidationError.MissingField)
                        }
                    }
                    false
                }

                password.isEmpty() -> {
                    viewModelScope.launch {
                        updateState {
                            it.copy(passwordError = ValidationError.MissingField)
                        }
                    }
                    false
                }

                else -> true
            }
        if (!valid) {
            return
        }

        viewModelScope.launch {
            updateState { it.copy(loading = true) }

            val res =
                communityRepository.getList(
                    instance = instance,
                    page = 1,
                    limit = 1,
                )
            if (res.isEmpty()) {
                updateState {
                    it.copy(
                        instanceNameError = ValidationError.InvalidField,
                        loading = false,
                    )
                }
                return@launch
            }

            val result =
                login(
                    instance = instance,
                    username = username,
                    password = password,
                    totp2faToken = totp2faToken,
                )
            updateState { it.copy(loading = false) }

            if (result.isFailure) {
                result.exceptionOrNull()?.also {
                    val message = it.message
                    emitEffect(LoginMvi.Effect.LoginError(message))
                }
                return@launch
            }

            notificationCenter.send(NotificationCenterEvent.ResetExplore)
            notificationCenter.send(NotificationCenterEvent.ResetHome)
            emitEffect(LoginMvi.Effect.LoginSuccess)
        }
    }
}
