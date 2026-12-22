package com.livefast.eattrash.raccoonforlemmy.unit.manageaccounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.DeleteAccountUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.LogoutUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.SwitchAccountUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class ManageAccountsViewModel(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val switchAccount: SwitchAccountUseCase,
    private val logout: LogoutUseCase,
    private val deleteAccount: DeleteAccountUseCase,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<ManageAccountsMvi.Intent, ManageAccountsMvi.UiState, ManageAccountsMvi.Effect>
    by DefaultMviDelegate(initialState = ManageAccountsMvi.UiState()),
    ManageAccountsMvi {
    init {
        if (uiState.value.accounts.isEmpty()) {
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

                accountRepository
                    .observeAll()
                    .onEach { accounts ->
                        val nonAnonymousAccounts = accounts.filter { !it.isAnonymous }
                        updateState { it.copy(accounts = nonAnonymousAccounts) }
                    }.launchIn(this)
            }
        }
    }

    override fun reduce(intent: ManageAccountsMvi.Intent) {
        when (intent) {
            is ManageAccountsMvi.Intent.SwitchAccount -> {
                uiState.value.accounts.getOrNull(intent.index)?.also { account ->
                    handleSwitchAccount(account)
                }
            }

            is ManageAccountsMvi.Intent.DeleteAccount -> {
                uiState.value.accounts.getOrNull(intent.index)?.also { account ->
                    if (account.active) {
                        viewModelScope.launch {
                            logout()
                            deleteAccount(account)
                            close()
                        }
                    } else {
                        viewModelScope.launch {
                            deleteAccount(account)
                            updateState {
                                it.copy(accounts = it.accounts.filter { a -> a.id != account.id })
                            }
                        }
                    }
                }
            }
        }
    }

    private fun handleSwitchAccount(account: AccountModel) {
        if (account.active) {
            return
        }
        viewModelScope.launch {
            switchAccount(account)
            notificationCenter.send(NotificationCenterEvent.ResetHome)
            notificationCenter.send(NotificationCenterEvent.ResetExplore)
            notificationCenter.send(NotificationCenterEvent.ResetInbox)

            close()
        }
    }

    private suspend fun close() {
        withContext(Dispatchers.Main) {
            emitEffect(ManageAccountsMvi.Effect.Close)
        }
    }
}
