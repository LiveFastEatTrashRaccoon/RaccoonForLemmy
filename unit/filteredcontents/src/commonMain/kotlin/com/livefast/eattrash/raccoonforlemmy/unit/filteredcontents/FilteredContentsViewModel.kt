package com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.imageload.ImagePreloadManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticEffect
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.imageUrl
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommentPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommentPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostNavigationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AssistedInject
class FilteredContentsViewModel(
    @Assisted private val contentsType: Int,
    private val postPaginationManager: PostPaginationManager,
    private val commentPaginationManager: CommentPaginationManager,
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val identityRepository: IdentityRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val accountRepository: AccountRepository,
    private val userTagRepository: UserTagRepository,
    private val imagePreloadManager: ImagePreloadManager,
    private val hapticFeedback: HapticFeedback,
    private val notificationCenter: NotificationCenter,
    private val postNavigationManager: PostNavigationManager,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<FilteredContentsMvi.Intent, FilteredContentsMvi.State, FilteredContentsMvi.Effect>
    by DefaultMviDelegate(initialState = FilteredContentsMvi.State()),
    FilteredContentsMvi {
    init {
        viewModelScope.launch {
            updateState {
                val type = contentsType.toFilteredContentsType()
                it.copy(
                    contentsType = type,
                    isPostOnly = type == FilteredContentsType.Hidden,
                )
            }

            identityRepository.isLogged
                .onEach { _ ->
                    updateState { it.copy(currentUserId = identityRepository.cachedUser?.id) }
                    // when this is a top-level screen, listen for auth changes
                    refresh(initial = true)
                }.launchIn(this)
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)

            lemmyValueCache.isCurrentUserAdmin
                .onEach { value ->
                    updateState {
                        it.copy(isAdmin = value)
                    }
                }.launchIn(this)
            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(downVoteEnabled = value)
                    }
                }.launchIn(this)

            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            swipeActionsEnabled = settings.enableSwipeActions,
                            voteFormat = settings.voteFormat,
                            fullHeightImages = settings.fullHeightImages,
                            fullWidthImages = settings.fullWidthImages,
                            fadeReadPosts = settings.fadeReadPosts,
                            showUnreadComments = settings.showUnreadComments,
                            actionsOnSwipeToStartPosts = settings.actionsOnSwipeToStartPosts,
                            actionsOnSwipeToEndPosts = settings.actionsOnSwipeToEndPosts,
                            actionsOnSwipeToStartComments = settings.actionsOnSwipeToStartComments,
                            actionsOnSwipeToEndComments = settings.actionsOnSwipeToEndComments,
                        )
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: FilteredContentsMvi.Intent) {
        when (intent) {
            is FilteredContentsMvi.Intent.ChangeSection -> handleChangeSection(intent.value)

            FilteredContentsMvi.Intent.Refresh -> handleRefresh()

            FilteredContentsMvi.Intent.HapticIndication -> handleHapticIndication()

            FilteredContentsMvi.Intent.LoadNextPage -> handleLoadNextPage()

            is FilteredContentsMvi.Intent.UpVotePost ->
                handleUpVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.DownVotePost ->
                handleDownVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.SavePost ->
                handleSavePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.ModFeaturePost -> handleModFeaturePost(intent.id)

            is FilteredContentsMvi.Intent.AdminFeaturePost -> handleAdminFeaturePost(intent.id)

            is FilteredContentsMvi.Intent.ModLockPost -> handleModLockPost(intent.id)

            is FilteredContentsMvi.Intent.UpVoteComment ->
                handleUpVoteComment(
                    commentId = intent.commentId,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.DownVoteComment ->
                handleDownVoteComment(
                    commentId = intent.commentId,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.SaveComment ->
                handleSaveComment(
                    commentId = intent.commentId,
                    feedback = intent.feedback,
                )

            is FilteredContentsMvi.Intent.ModDistinguishComment -> handleModDistinguishComment(intent.commentId)

            is FilteredContentsMvi.Intent.WillOpenDetail ->
                handleWillOpenDetail(
                    postId = intent.postId,
                    commentId = intent.commentId,
                )

            is FilteredContentsMvi.Intent.ChangedLikedType -> handleChangedLikedType(value = intent.value)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun handleWillOpenDetail(postId: Long, commentId: Long?) {
        viewModelScope.launch {
            if (commentId == null) {
                val state = postPaginationManager.extractState()
                postNavigationManager.push(state)
            }
            emitEffect(
                FilteredContentsMvi.Effect.OpenDetail(
                    postId = postId,
                    commentId = commentId,
                ),
            )
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        val currentState = uiState.value
        val postSpecification =
            when (currentState.contentsType) {
                FilteredContentsType.Moderated ->
                    PostPaginationSpecification.Listing(
                        listingType = ListingType.ModeratorView,
                        sortType = SortType.New,
                    )

                FilteredContentsType.Votes ->
                    PostPaginationSpecification.Votes(
                        liked = currentState.liked,
                        sortType = SortType.New,
                    )

                FilteredContentsType.Bookmarks ->
                    PostPaginationSpecification.Saved(
                        sortType = SortType.New,
                    )

                FilteredContentsType.Hidden ->
                    PostPaginationSpecification.Hidden(
                        sortType = SortType.New,
                    )
            }
        postPaginationManager.reset(postSpecification)
        val commentSpecification =
            when (currentState.contentsType) {
                FilteredContentsType.Moderated ->
                    CommentPaginationSpecification.Replies(
                        listingType = ListingType.ModeratorView,
                        sortType = SortType.New,
                    )

                FilteredContentsType.Votes ->
                    CommentPaginationSpecification.Votes(
                        liked = currentState.liked,
                        sortType = SortType.New,
                    )

                FilteredContentsType.Bookmarks ->
                    CommentPaginationSpecification.Saved(
                        sortType = SortType.New,
                    )

                FilteredContentsType.Hidden -> null
            }
        if (commentSpecification != null) {
            commentPaginationManager.reset(commentSpecification)
        }
        updateState {
            it.copy(
                canFetchMore = true,
                refreshing = !initial,
                initial = initial,
                loading = false,
            )
        }
        val accountId = accountRepository.getActive()?.id
        val botTagColor =
            userTagRepository.getSpecialTagColor(
                accountId = accountId ?: 0,
                type = UserTagType.Bot,
            )
        val meTagColor =
            userTagRepository.getSpecialTagColor(
                accountId = accountId ?: 0,
                type = UserTagType.Me,
            )
        updateState {
            it.copy(botTagColor = botTagColor, meTagColor = meTagColor)
        }
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun handleChangeSection(section: FilteredContentsSection) {
        viewModelScope.launch {
            updateState {
                it.copy(section = section)
            }
        }
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }
        updateState { it.copy(loading = true) }
        val refreshing = currentState.refreshing

        if (currentState.section == FilteredContentsSection.Posts) {
            coroutineScope {
                val posts =
                    async {
                        postPaginationManager.loadNextPage()
                    }.await()
                val comments =
                    if (currentState.isPostOnly) {
                        emptyList()
                    } else {
                        async {
                            if (currentState.comments.isEmpty() || refreshing) {
                                // this is needed because otherwise on first selector change
                                // the lazy column scrolls back to top (it must have an empty data set)
                                commentPaginationManager.loadNextPage()
                            } else {
                                currentState.comments
                            }
                        }.await()
                    }
                if (uiState.value.autoLoadImages) {
                    posts.forEach { post ->
                        post.imageUrl.takeIf { i -> i.isNotEmpty() }?.also { url ->
                            imagePreloadManager.preload(url)
                        }
                    }
                }
                updateState {
                    it.copy(
                        posts = posts,
                        comments = comments,
                        loading = if (it.initial) posts.isEmpty() else false,
                        canFetchMore = postPaginationManager.canFetchMore,
                        refreshing = false,
                        initial = if (it.initial) posts.isEmpty() else false,
                    )
                }
            }
        } else {
            val comments = commentPaginationManager.loadNextPage()
            updateState {
                it.copy(
                    comments = comments,
                    loading = if (it.initial) comments.isEmpty() else false,
                    canFetchMore = commentPaginationManager.canFetchMore,
                    refreshing = false,
                    initial = if (it.initial) comments.isEmpty() else false,
                )
            }
        }
    }

    private fun handleUpVotePost(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        val newValue = post.myVote <= 0
        val newPost =
            postRepository.asUpVoted(
                post = post,
                voted = newValue,
            )
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.upVote(
                    auth = auth,
                    post = post,
                    voted = newValue,
                )
            if (success) {
                notificationCenter.send(
                    event = NotificationCenterEvent.PostUpdated(newPost),
                )
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleDownVotePost(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        val newValue = post.myVote >= 0
        val newPost =
            postRepository.asDownVoted(
                post = post,
                downVoted = newValue,
            )
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.downVote(
                    post = post,
                    auth = auth,
                    downVoted = newValue,
                )
            if (!success) {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleSavePost(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        val newValue = !post.saved
        val newPost =
            postRepository.asSaved(
                post = post,
                saved = newValue,
            )
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.save(
                    auth = auth,
                    post = post,
                    saved = newValue,
                )
            if (success) {
                notificationCenter.send(
                    event = NotificationCenterEvent.PostUpdated(newPost),
                )
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleModFeaturePost(id: Long) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newPost =
                postRepository.featureInCommunity(
                    postId = post.id,
                    auth = auth,
                    featured = !post.featuredCommunity,
                )
            if (newPost != null) {
                handlePostUpdate(newPost)
            }
        }
    }

    private fun handleAdminFeaturePost(id: Long) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newPost =
                postRepository.featureInInstance(
                    postId = post.id,
                    auth = auth,
                    featured = !post.featuredLocal,
                )
            if (newPost != null) {
                handlePostUpdate(newPost)
            }
        }
    }

    private fun handleModLockPost(id: Long) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newPost =
                postRepository.lock(
                    postId = post.id,
                    auth = auth,
                    locked = !post.locked,
                )
            if (newPost != null) {
                handlePostUpdate(newPost)
            }
        }
    }

    private fun handlePostUpdate(post: PostModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    posts =
                    it.posts.map { p ->
                        if (p.id == post.id) {
                            post
                        } else {
                            p
                        }
                    },
                )
            }
        }
    }

    private fun handleUpVoteComment(commentId: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == commentId } ?: return
        val newValue = comment.myVote <= 0
        val newComment =
            commentRepository.asUpVoted(
                comment = comment,
                voted = newValue,
            )
        handleCommentUpdate(newComment)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                commentRepository.upVote(
                    auth = auth,
                    comment = comment,
                    voted = newValue,
                )
            if (!success) {
                handleCommentUpdate(comment)
            }
        }
    }

    private fun handleDownVoteComment(commentId: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == commentId } ?: return
        val newValue = comment.myVote >= 0
        val newComment = commentRepository.asDownVoted(comment, newValue)
        handleCommentUpdate(newComment)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                commentRepository.downVote(
                    auth = auth,
                    comment = comment,
                    downVoted = newValue,
                )
            if (!success) {
                handleCommentUpdate(comment)
            }
        }
    }

    private fun handleSaveComment(commentId: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == commentId } ?: return
        val newValue = !comment.saved
        val newComment =
            commentRepository.asSaved(
                comment = comment,
                saved = newValue,
            )
        handleCommentUpdate(newComment)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                commentRepository.save(
                    auth = auth,
                    comment = comment,
                    saved = newValue,
                )
            if (!success) {
                handleCommentUpdate(comment)
            }
        }
    }

    private fun handleModDistinguishComment(commentId: Long) {
        val comment = uiState.value.comments.firstOrNull { it.id == commentId } ?: return
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newComment =
                commentRepository.distinguish(
                    commentId = comment.id,
                    auth = auth,
                    distinguished = !comment.distinguished,
                )
            if (newComment != null) {
                handleCommentUpdate(newComment)
            }
        }
    }

    private fun handleCommentUpdate(comment: CommentModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    comments =
                    it.comments.map { c ->
                        if (c.id == comment.id) {
                            comment
                        } else {
                            c
                        }
                    },
                )
            }
        }
    }

    private fun handleChangedLikedType(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(liked = value) }
            refresh(initial = true)
            emitEffect(FilteredContentsMvi.Effect.BackToTop)
        }
    }

    companion object {
        fun getExtras(contentsType: Int) = CreationExtras {
            this[KEY_CONTENTS_TYPE] = contentsType
        }
    }
}

private val KEY_CONTENTS_TYPE = CreationExtras.Key<Int>()

@AssistedFactory
@ViewModelAssistedFactoryKey(FilteredContentsViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface FilteredContentsViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): FilteredContentsViewModel = create(
        contentsType = extras[KEY_CONTENTS_TYPE] ?: error("contentsType argument not found"),
    )

    fun create(@Assisted contentsType: Int): FilteredContentsViewModel
}
