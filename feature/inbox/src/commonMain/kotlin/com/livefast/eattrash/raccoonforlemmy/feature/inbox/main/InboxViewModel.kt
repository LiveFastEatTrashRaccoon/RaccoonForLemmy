package com.livefast.eattrash.raccoonforlemmy.feature.inbox.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.toInboxUnreadOnly
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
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
class InboxViewModel(
    private val identityRepository: IdentityRepository,
    private val userRepository: UserRepository,
    private val coordinator: InboxCoordinator,
    private val settingsRepository: SettingsRepository,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<InboxMvi.Intent, InboxMvi.UiState, InboxMvi.Effect>
    by DefaultMviDelegate(initialState = InboxMvi.UiState()),
    InboxMvi {
    init {
        viewModelScope.launch {
            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(isLogged = logged) }
                }.launchIn(this)

            coordinator.unreadMentions
                .onEach { value ->
                    updateState { it.copy(unreadMentions = value) }
                }.launchIn(this)
            coordinator.unreadReplies
                .onEach { value ->
                    updateState { it.copy(unreadReplies = value) }
                }.launchIn(this)
            coordinator.unreadMessages
                .onEach { value ->
                    updateState { it.copy(unreadMessages = value) }
                }.launchIn(this)

            notificationCenter
                .subscribe(NotificationCenterEvent.ResetInbox::class)
                .onEach {
                    onFirstLoad()
                }.launchIn(this)
        }
        onFirstLoad()
    }

    private fun onFirstLoad() {
        val settingsUnreadOnly =
            settingsRepository.currentSettings.value.defaultInboxType
                .toInboxUnreadOnly()
        if (uiState.value.unreadOnly != settingsUnreadOnly) {
            handleChangeInboxType(settingsUnreadOnly)
        }
    }

    override fun reduce(intent: InboxMvi.Intent) {
        when (intent) {
            is InboxMvi.Intent.ChangeSection -> handleChangeSection(intent.value)
            InboxMvi.Intent.ReadAll -> handleReadAll()
            is InboxMvi.Intent.ChangeInboxType -> handleChangeInboxType(unreadOnly = intent.unreadOnly)
        }
    }

    private fun handleChangeSection(section: InboxSection) {
        viewModelScope.launch {
            updateState {
                it.copy(section = section)
            }
        }
    }

    private fun handleChangeInboxType(unreadOnly: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(unreadOnly = unreadOnly)
            }
            coordinator.setUnreadOnly(unreadOnly)
        }
    }

    private fun handleReadAll() {
        if (coordinator.totalUnread.value == 0) {
            return
        }

        viewModelScope.launch {
            val auth = identityRepository.authToken.value
            userRepository.readAll(auth)
            emitEffect(InboxMvi.Effect.Refresh)
            coordinator.sendEvent(InboxCoordinator.Event.Refresh)
            emitEffect(InboxMvi.Effect.ReadAllInboxSuccess)
        }
    }
}
