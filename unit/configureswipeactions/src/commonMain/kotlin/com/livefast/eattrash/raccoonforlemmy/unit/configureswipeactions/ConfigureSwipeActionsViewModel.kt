package com.livefast.eattrash.raccoonforlemmy.unit.configureswipeactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipeDirection
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipeTarget
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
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
class ConfigureSwipeActionsViewModel(
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<
        ConfigureSwipeActionsMvi.Intent,
        ConfigureSwipeActionsMvi.UiState,
        ConfigureSwipeActionsMvi.Effect,
        >
    by DefaultMviDelegate(initialState = ConfigureSwipeActionsMvi.UiState()),
    ConfigureSwipeActionsMvi {
    init {
        viewModelScope.launch {
            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(downVoteEnabled = value)
                    }
                }.launchIn(this)

            refresh()
        }
    }

    override fun reduce(intent: ConfigureSwipeActionsMvi.Intent) {
        when (intent) {
            is ConfigureSwipeActionsMvi.Intent.DeleteActionComments ->
                handleDeleteActionComments(
                    action = intent.value,
                    direction = intent.direction,
                )

            is ConfigureSwipeActionsMvi.Intent.DeleteActionInbox ->
                handleDeleteActionInbox(
                    action = intent.value,
                    direction = intent.direction,
                )

            is ConfigureSwipeActionsMvi.Intent.DeleteActionPosts ->
                handleDeleteActionPosts(
                    action = intent.value,
                    direction = intent.direction,
                )

            ConfigureSwipeActionsMvi.Intent.ResetActionsComments -> handleResetActionsComments()

            ConfigureSwipeActionsMvi.Intent.ResetActionsInbox -> handleResetActionsInbox()

            ConfigureSwipeActionsMvi.Intent.ResetActionsPosts -> handleResetActionsPosts()

            is ConfigureSwipeActionsMvi.Intent.ActionSelected ->
                handleActionSelected(
                    action = intent.value,
                    direction = intent.direction,
                    target = intent.target,
                )
        }
    }

    private fun handleActionSelected(
        action: ActionOnSwipe,
        direction: ActionOnSwipeDirection,
        target: ActionOnSwipeTarget,
    ) {
        when (target) {
            ActionOnSwipeTarget.Posts ->
                addActionPosts(
                    action = action,
                    direction = direction,
                )

            ActionOnSwipeTarget.Comments ->
                addActionComments(
                    action = action,
                    direction = direction,
                )

            ActionOnSwipeTarget.Inbox ->
                addActionInbox(
                    action = action,
                    direction = direction,
                )
        }
    }

    private suspend fun refresh() {
        val settings = settingsRepository.currentSettings.value
        updateState {
            it.copy(
                actionsOnSwipeToStartPosts = settings.actionsOnSwipeToStartPosts,
                actionsOnSwipeToEndPosts = settings.actionsOnSwipeToEndPosts,
                actionsOnSwipeToStartComments = settings.actionsOnSwipeToStartComments,
                actionsOnSwipeToEndComments = settings.actionsOnSwipeToEndComments,
                actionsOnSwipeToStartInbox = settings.actionsOnSwipeToStartInbox,
                actionsOnSwipeToEndInbox = settings.actionsOnSwipeToEndInbox,
            )
        }
        updateAvailableOptions()
    }

    private fun addActionPosts(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartPosts + action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndPosts + action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartPosts = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndPosts = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartPosts = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndPosts = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun handleDeleteActionPosts(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartPosts - action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndPosts - action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartPosts = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndPosts = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartPosts = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndPosts = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun addActionComments(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartComments + action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndComments + action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartComments = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndComments = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartComments = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndComments = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun handleDeleteActionComments(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartComments - action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndComments - action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartComments = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndComments = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartComments = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndComments = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun addActionInbox(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartInbox + action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndInbox + action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartInbox = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndInbox = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartInbox = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndInbox = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun handleDeleteActionInbox(action: ActionOnSwipe, direction: ActionOnSwipeDirection) {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val newActions =
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        (settings.actionsOnSwipeToStartInbox - action).toSet().toList()
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        (settings.actionsOnSwipeToEndInbox - action).toSet().toList()
                    }
                }
            val newSettings =
                when (direction) {
                    ActionOnSwipeDirection.ToStart ->
                        settings.copy(
                            actionsOnSwipeToStartInbox = newActions,
                        )

                    ActionOnSwipeDirection.ToEnd ->
                        settings.copy(
                            actionsOnSwipeToEndInbox = newActions,
                        )
                }
            settingsRepository.updateSettings(settings = newSettings, accountId = accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            updateState {
                when (direction) {
                    ActionOnSwipeDirection.ToStart -> {
                        it.copy(
                            actionsOnSwipeToStartInbox = newActions,
                        )
                    }

                    ActionOnSwipeDirection.ToEnd -> {
                        it.copy(
                            actionsOnSwipeToEndInbox = newActions,
                        )
                    }
                }
            }
        }
    }

    private fun handleResetActionsPosts() {
        val settings = settingsRepository.currentSettings.value
        val newSettings =
            settings.copy(
                actionsOnSwipeToStartPosts =
                ActionOnSwipe.DEFAULT_SWIPE_TO_START_POSTS.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
                actionsOnSwipeToEndPosts =
                ActionOnSwipe.DEFAULT_SWIPE_TO_END_POSTS.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
            )
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            settingsRepository.updateSettings(newSettings, accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            refresh()
        }
    }

    private fun handleResetActionsComments() {
        val settings = settingsRepository.currentSettings.value
        val newSettings =
            settings.copy(
                actionsOnSwipeToStartComments =
                ActionOnSwipe.DEFAULT_SWIPE_TO_START_COMMENTS.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
                actionsOnSwipeToEndComments =
                ActionOnSwipe.DEFAULT_SWIPE_TO_END_COMMENTS.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
            )
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            settingsRepository.updateSettings(newSettings, accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            refresh()
        }
    }

    private fun handleResetActionsInbox() {
        val settings = settingsRepository.currentSettings.value
        val newSettings =
            settings.copy(
                actionsOnSwipeToStartInbox =
                ActionOnSwipe.DEFAULT_SWIPE_TO_START_INBOX.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
                actionsOnSwipeToEndInbox =
                ActionOnSwipe.DEFAULT_SWIPE_TO_END_INBOX.filter {
                    if (uiState.value.downVoteEnabled) {
                        true
                    } else {
                        it != ActionOnSwipe.DownVote
                    }
                },
            )
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            settingsRepository.updateSettings(newSettings, accountId)
            settingsRepository.changeCurrentSettings(newSettings)

            refresh()
        }
    }

    private fun updateAvailableOptions(preventActionsOnBothSides: Boolean = false) {
        val currentState = uiState.value
        val actionsPosts: Set<ActionOnSwipe> =
            buildSet {
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_START_POSTS
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_END_POSTS
                this += ActionOnSwipe.Edit
                if (preventActionsOnBothSides) {
                    this -= currentState.actionsOnSwipeToStartPosts.toSet()
                    this -= currentState.actionsOnSwipeToEndPosts.toSet()
                }
            }
        val actionsComments: Set<ActionOnSwipe> =
            buildSet {
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_START_COMMENTS
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_END_COMMENTS
                this += ActionOnSwipe.Edit
                if (preventActionsOnBothSides) {
                    this -= currentState.actionsOnSwipeToStartComments.toSet()
                    this -= currentState.actionsOnSwipeToEndComments.toSet()
                }
            }
        val actionsInbox: Set<ActionOnSwipe> =
            buildSet {
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_START_INBOX
                this += ActionOnSwipe.DEFAULT_SWIPE_TO_END_INBOX
                if (preventActionsOnBothSides) {
                    this -= currentState.actionsOnSwipeToStartInbox.toSet()
                    this -= currentState.actionsOnSwipeToEndInbox.toSet()
                }
            }
        viewModelScope.launch {
            updateState {
                it.copy(
                    availableOptionsPosts = actionsPosts.toList(),
                    availableOptionsComments = actionsComments.toList(),
                    availableOptionsInbox = actionsInbox.toList(),
                )
            }
        }
    }
}
