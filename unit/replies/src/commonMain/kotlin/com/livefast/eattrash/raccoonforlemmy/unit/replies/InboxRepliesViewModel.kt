package com.livefast.eattrash.raccoonforlemmy.unit.replies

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
class InboxRepliesViewModel(
    private val identityRepository: IdentityRepository,
    private val userRepository: UserRepository,
    private val commentRepository: CommentRepository,
    private val themeRepository: ThemeRepository,
    private val hapticFeedback: HapticFeedback,
    private val coordinator: InboxCoordinator,
    private val notificationCenter: NotificationCenter,
    private val settingsRepository: SettingsRepository,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<InboxRepliesMvi.Intent, InboxRepliesMvi.UiState, InboxRepliesMvi.Effect>
    by DefaultMviDelegate(initialState = InboxRepliesMvi.UiState()),
    InboxRepliesMvi {
    private var currentPage: Int = 1

    init {
        viewModelScope.launch {
            coordinator.events
                .onEach {
                    when (it) {
                        InboxCoordinator.Event.Refresh -> {
                            refresh()
                            emitEffect(InboxRepliesMvi.Effect.BackToTop)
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

    override fun reduce(intent: InboxRepliesMvi.Intent) {
        when (intent) {
            InboxRepliesMvi.Intent.LoadNextPage -> handleLoadNextPage()

            InboxRepliesMvi.Intent.Refresh -> handleRefresh()

            is InboxRepliesMvi.Intent.MarkAsRead -> handleMarkAsRead(id = intent.id, read = intent.read)

            InboxRepliesMvi.Intent.HapticIndication -> handleHapticIndication()

            is InboxRepliesMvi.Intent.DownVoteComment -> handleDownVoteComment(intent.id)

            is InboxRepliesMvi.Intent.UpVoteComment -> handleUpVoteComment(intent.id)

            is InboxRepliesMvi.Intent.WillOpenDetail ->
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
            emitEffect(InboxRepliesMvi.Effect.BackToTop)
        }
    }

    private fun handleMarkAsRead(id: Long, read: Boolean) {
        viewModelScope.launch {
            val reply = uiState.value.replies.first { it.id == id }
            markAsRead(read = read, reply = reply)
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleWillOpenDetail(id: Long, post: PostModel, commentId: Long) {
        viewModelScope.launch {
            uiState.value.replies.firstOrNull { it.id == id }?.also { reply ->
                if (!reply.read) {
                    markAsRead(
                        reply = reply,
                        read = true,
                    )
                }
                emitEffect(
                    InboxRepliesMvi.Effect.OpenDetail(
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
            emitEffect(InboxRepliesMvi.Effect.BackToTop)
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
                .getReplies(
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
                    it.replies + itemList.orEmpty()
                }.distinctBy { reply -> reply.id }
            it.copy(
                replies = newItems,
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
                    replies =
                    it.replies.map { i ->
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

    private suspend fun markAsRead(read: Boolean, reply: PersonMentionModel) {
        val auth = identityRepository.authToken.value
        userRepository.setReplyRead(
            read = read,
            replyId = reply.id,
            auth = auth,
        )
        val currentState = uiState.value
        if (read && currentState.unreadOnly) {
            updateState {
                it.copy(
                    replies =
                    currentState.replies.filter { r ->
                        r.id != reply.id
                    },
                )
            }
        } else {
            val newItem = reply.copy(read = read)
            handleItemUpdate(newItem)
        }
        updateUnreadItems()
    }

    private fun handleUpVoteComment(id: Long) {
        val mention = uiState.value.replies.first { it.id == id }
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
                    userRepository.setReplyRead(
                        read = true,
                        replyId = mention.id,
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
        val mention = uiState.value.replies.first { it.id == id }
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
                    userRepository.setReplyRead(
                        read = true,
                        replyId = mention.id,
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

    private suspend fun updateUnreadItems() {
        val unreadCount = coordinator.updateUnreadCount()
        emitEffect(InboxRepliesMvi.Effect.UpdateUnreadItems(unreadCount))
    }

    private fun handleLogout() {
        viewModelScope.launch {
            updateState { it.copy(replies = emptyList()) }
            refresh(initial = true)
        }
    }
}
