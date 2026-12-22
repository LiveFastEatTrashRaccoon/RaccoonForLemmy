package com.livefast.eattrash.raccoonforlemmy.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toTabNavigationSections
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.notification.InboxNotificationChecker
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class MainViewModel(
    private val inboxCoordinator: InboxCoordinator,
    private val identityRepository: IdentityRepository,
    private val settingRepository: SettingsRepository,
    private val userRepository: UserRepository,
    private val notificationChecker: InboxNotificationChecker,
) : ViewModel(),
    MviDelegate<MainMvi.Intent, MainMvi.UiState, MainMvi.Effect>
    by DefaultMviDelegate(
        MainMvi.UiState(
            bottomBarSections = settingRepository.currentBottomBarSections.value.toTabNavigationSections(),
        ),
    ),
    MainMvi {
    init {
        viewModelScope.launch {
            inboxCoordinator.totalUnread
                .onEach { unreadCount ->
                    emitEffect(MainMvi.Effect.UnreadItemsDetected(unreadCount))
                }.launchIn(this)

            settingRepository.currentSettings
                .map {
                    it.inboxBackgroundCheckPeriod
                }.distinctUntilChanged()
                .onEach {
                    val minutes = it?.inWholeMinutes
                    if (minutes != null) {
                        notificationChecker.setPeriod(minutes)
                        notificationChecker.start()
                    } else {
                        notificationChecker.stop()
                    }
                }.launchIn(this)
            settingRepository.currentSettings
                .onEach {
                    updateCustomProfileIcon()
                }.launchIn(this)
            settingRepository.currentBottomBarSections
                .onEach { sectionIds ->
                    val sections = sectionIds.toTabNavigationSections()
                    updateState { it.copy(bottomBarSections = sections) }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { isLogged ->
                    updateState { it.copy(isLogged = isLogged ?: false) }
                    updateCustomProfileIcon()
                }.launchIn(this)
        }
    }

    override fun reduce(intent: MainMvi.Intent) {
        when (intent) {
            is MainMvi.Intent.SetBottomBarOffsetHeightPx -> handleSetBottomBarOffsetHeightPx(intent.value)
            MainMvi.Intent.ReadAllInbox -> handleReadAllInbox()
        }
    }

    private fun handleSetBottomBarOffsetHeightPx(value: Float) {
        viewModelScope.launch {
            updateState { it.copy(bottomBarOffsetHeightPx = value) }
        }
    }

    private suspend fun updateCustomProfileIcon() {
        val settings = settingRepository.currentSettings.value
        updateState {
            it.copy(
                customProfileUrl =
                    if (settings.useAvatarAsProfileNavigationIcon) {
                        identityRepository.cachedUser?.avatar
                    } else {
                        null
                    },
            )
        }
    }

    private fun handleReadAllInbox() {
        if (inboxCoordinator.totalUnread.value == 0) {
            return
        }

        viewModelScope.launch {
            val auth = identityRepository.authToken.value
            userRepository.readAll(auth)
            inboxCoordinator.sendEvent(InboxCoordinator.Event.Refresh)
            emitEffect(MainMvi.Effect.ReadAllInboxSuccess)
        }
    }
}
