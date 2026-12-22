package com.livefast.eattrash.raccoonforlemmy.unit.mentions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticEffect
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.coordinator.InboxCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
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
class InboxMentionsViewModel(
    private val identityRepository: IdentityRepository,
    private val userRepository: UserRepository,
    private val commentRepository: CommentRepository,
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val hapticFeedback: HapticFeedback,
    private val coordinator: InboxCoordinator,
    private val notificationCenter: NotificationCenter,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<InboxMentionsMvi.Intent, InboxMentionsMvi.UiState, InboxMentionsMvi.Effect>
    by DefaultMviDelegate(initialState = InboxMentionsMvi.UiState()),
    InboxMentionsMvi {
    private var currentPage: Int = 1

    init {
        viewModelScope.launch {
            coordinator.events
                .onEach {
                    when (it) {
                        InboxCoordinator.Event.Refresh -> {
                            refresh()
                            emitEffect(InboxMentionsMvi.Effect.BackToTop)
                        }
                    }
                }.launchIn(this)
            coordinator.unreadOnly
                .onEach {
                    if (it != uiState.value.unreadOnly) {
                        changeUnreadOnly(it)
                    }
                }.launchIn(this)
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            swipeActionsEnabled = settings.enableSwipeActions,
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            voteFormat = settings.voteFormat,
                            actionsOnSwipeToStartInbox = settings.actionsOnSwipeToStartInbox,
                            actionsOnSwipeToEndInbox = settings.actionsOnSwipeToEndInbox,
                            showScores = settings.showScores,
                            previewMaxLines = settings.inboxPreviewMaxLines,
                        )
                    }
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.Logout::class)
                .onEach {
                    handleLogout()
                }.launchIn(this)
            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(downVoteEnabled = value)
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: InboxMentionsMvi.Intent) {
        when (intent) {
            InboxMentionsMvi.Intent.LoadNextPage -> handleLoadNextPage()

            InboxMentionsMvi.Intent.Refresh -> handleRefresh()

            is InboxMentionsMvi.Intent.MarkAsRead -> handleMarkAsRead(id = intent.id, read = intent.read)

            InboxMentionsMvi.Intent.HapticIndication -> handleHapticIndication()

            is InboxMentionsMvi.Intent.DownVoteComment -> handleDownVoteComment(intent.id)

            is InboxMentionsMvi.Intent.UpVoteComment -> handleUpVoteComment(intent.id)

            is InboxMentionsMvi.Intent.WillOpenDetail ->
                handleWillOpenDetail(
                    id = intent.id,
                    post = intent.post,
                    commentId = intent.commentId,
                )
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
            emitEffect(InboxMentionsMvi.Effect.BackToTop)
        }
    }

    private fun handleMarkAsRead(id: Long, read: Boolean) {
        viewModelScope.launch {
            val mention = uiState.value.mentions.first { it.id == id }
            markAsRead(
                read = read,
                mention = mention,
            )
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleWillOpenDetail(id: Long, post: PostModel, commentId: Long) {
        viewModelScope.launch {
            uiState.value.mentions.firstOrNull { it.id == id }?.also { mention ->
                if (!mention.read) {
                    markAsRead(
                        mention = mention,
                        read = true,
                    )
                }
                emitEffect(
                    InboxMentionsMvi.Effect.OpenDetail(
                        post = post,
                        commentId = commentId,
                    ),
                )
            }
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        currentPage = 1
        updateState {
            it.copy(
                initial = initial,
                canFetchMore = true,
                refreshing = !initial,
                loading = false,
            )
        }
        loadNextPage()
        updateUnreadItems()
    }

    private fun changeUnreadOnly(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(unreadOnly = value) }
            refresh(initial = true)
            emitEffect(InboxMentionsMvi.Effect.BackToTop)
        }
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }

        updateState { it.copy(loading = true) }
        val auth = identityRepository.authToken.value
        val refreshing = currentState.refreshing
        val unreadOnly = currentState.unreadOnly
        val itemList =
            userRepository
                .getMentions(
                    auth = auth,
                    page = currentPage,
                    unreadOnly = unreadOnly,
                    sort = SortType.New,
                )?.map {
                    it.copy(isCommentReply = it.comment.depth > 0)
                }
        if (!itemList.isNullOrEmpty()) {
            currentPage++
        }
        updateState {
            val newItems =
                if (refreshing) {
                    itemList.orEmpty()
                } else {
                    it.mentions + itemList.orEmpty()
                }.distinctBy { mention -> mention.id }
            it.copy(
                mentions = newItems,
                loading = false,
                canFetchMore = itemList?.isEmpty() != true,
                refreshing = false,
                initial = false,
            )
        }
    }

    private fun handleItemUpdate(item: PersonMentionModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    mentions =
                    it.mentions.map { i ->
                        if (i.id == item.id) {
                            item
                        } else {
                            i
                        }
                    },
                )
            }
        }
    }

    private suspend fun markAsRead(read: Boolean, mention: PersonMentionModel) {
        val auth = identityRepository.authToken.value
        userRepository.setMentionRead(
            read = read,
            mentionId = mention.id,
            auth = auth,
        )
        val currentState = uiState.value
        if (read && currentState.unreadOnly) {
            updateState {
                it.copy(
                    mentions =
                    currentState.mentions.filter { m ->
                        m.id != mention.id
                    },
                )
            }
        } else {
            val newMention = mention.copy(read = read)
            handleItemUpdate(newMention)
        }
        updateUnreadItems()
    }

    private fun handleUpVoteComment(id: Long) {
        val mention = uiState.value.mentions.first { it.id == id }
        val newValue = mention.myVote <= 0
        val newMention =
            commentRepository.asUpVoted(
                mention = mention,
                voted = newValue,
            )
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
        handleItemUpdate(newMention)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                commentRepository.upVote(
                    auth = auth,
                    comment = mention.comment,
                    voted = newValue,
                )
            if (success) {
                if (!mention.read && shouldBeMarkedAsRead) {
                    userRepository.setMentionRead(
                        read = true,
                        mentionId = mention.id,
                        auth = auth,
                    )
                    handleItemUpdate(newMention.copy(read = true))
                    updateUnreadItems()
                }
            } else {
                handleItemUpdate(mention)
            }
        }
    }

    private fun handleDownVoteComment(id: Long) {
        val mention = uiState.value.mentions.first { it.id == id }
        val newValue = mention.myVote >= 0
        val newMention =
            commentRepository.asDownVoted(
                mention = mention,
                downVoted = newValue,
            )
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
        handleItemUpdate(newMention)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                commentRepository.downVote(
                    auth = auth,
                    comment = mention.comment,
                    downVoted = newValue,
                )
            if (success) {
                if (!mention.read && shouldBeMarkedAsRead) {
                    userRepository.setMentionRead(
                        read = true,
                        mentionId = mention.id,
                        auth = auth,
                    )
                    handleItemUpdate(newMention.copy(read = true))
                    updateUnreadItems()
                }
            } else {
                handleItemUpdate(mention)
            }
        }
    }

    private fun updateUnreadItems() {
        viewModelScope.launch {
            val unreadCount = coordinator.updateUnreadCount()
            emitEffect(InboxMentionsMvi.Effect.UpdateUnreadItems(unreadCount))
        }
    }

    private fun handleLogout() {
        viewModelScope.launch {
            updateState { it.copy(mentions = emptyList()) }
            refresh(initial = true)
        }
    }
}
