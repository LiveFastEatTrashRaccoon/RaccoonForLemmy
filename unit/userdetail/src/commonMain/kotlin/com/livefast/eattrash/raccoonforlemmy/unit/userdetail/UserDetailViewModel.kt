package com.livefast.eattrash.raccoonforlemmy.unit.userdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.UserDetailSection
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.isSpecial
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.imageload.ImagePreloadManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticEffect
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.imageUrl
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toInt
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toSortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommentPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.CommentPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostNavigationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@AssistedInject
class UserDetailViewModel(
    @Assisted private val userId: Long,
    @Assisted private val otherInstance: String,
    private val identityRepository: IdentityRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val postPaginationManager: PostPaginationManager,
    private val commentPaginationManager: CommentPaginationManager,
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val siteRepository: SiteRepository,
    private val themeRepository: ThemeRepository,
    private val shareHelper: ShareHelper,
    private val hapticFeedback: HapticFeedback,
    private val settingsRepository: SettingsRepository,
    private val userTagRepository: UserTagRepository,
    private val userTagHelper: UserTagHelper,
    private val accountRepository: AccountRepository,
    private val notificationCenter: NotificationCenter,
    private val imagePreloadManager: ImagePreloadManager,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val itemCache: LemmyItemCache,
    private val postNavigationManager: PostNavigationManager,
    private val lemmyValueCache: LemmyValueCache,
    private val userSortRepository: UserSortRepository,
) : ViewModel(),
    MviDelegate<UserDetailMvi.Intent, UserDetailMvi.UiState, UserDetailMvi.Effect>
    by DefaultMviDelegate(initialState = UserDetailMvi.UiState()),
    UserDetailMvi {
    init {
        viewModelScope.launch {
            updateState {
                it.copy(
                    instance =
                    otherInstance.takeIf { n -> n.isNotEmpty() }
                        ?: apiConfigurationRepository.instance.value,
                )
            }

            if (uiState.value.user.id == 0L) {
                val user = itemCache.getUser(userId) ?: UserModel()
                updateState {
                    it.copy(user = user)
                }

                val accountId = accountRepository.getActive()?.id
                if (accountId != null) {
                    val tags = userTagRepository.getAll(accountId).filter { !it.isSpecial }
                    updateState {
                        it.copy(availableUserTags = tags)
                    }
                }
                refreshCurrentUserTags()
            }
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.PostUpdated::class)
                .onEach { evt ->
                    handlePostUpdate(evt.model)
                }.launchIn(this)

            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(
                            downVoteEnabled = value,
                        )
                    }
                }.launchIn(this)
            lemmyValueCache.isCurrentUserAdmin
                .onEach { value ->
                    updateState {
                        it.copy(
                            isAdmin = value,
                        )
                    }
                }.launchIn(this)
        }

        viewModelScope.launch {
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            blurNsfw = settings.blurNsfw,
                            doubleTapActionEnabled = settings.enableDoubleTapAction,
                            voteFormat = settings.voteFormat,
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            fullHeightImages = settings.fullHeightImages,
                            fullWidthImages = settings.fullWidthImages,
                            actionsOnSwipeToStartPosts = settings.actionsOnSwipeToStartPosts,
                            actionsOnSwipeToEndPosts = settings.actionsOnSwipeToEndPosts,
                            actionsOnSwipeToStartComments = settings.actionsOnSwipeToStartComments,
                            actionsOnSwipeToEndComments = settings.actionsOnSwipeToEndComments,
                            showScores = settings.showScores,
                        )
                    }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(isLogged = logged ?: false) }
                    updateAvailableSortTypes()
                }.launchIn(this)
            combine(
                identityRepository.isLogged.map { it == true },
                settingsRepository.currentSettings.map { it.enableSwipeActions },
            ) { logged, swipeActionsEnabled ->
                logged && swipeActionsEnabled && otherInstance.isEmpty()
            }.onEach { value ->
                updateState { it.copy(swipeActionsEnabled = value) }
            }.launchIn(this)

            if (uiState.value.currentUserId == null) {
                val auth = identityRepository.authToken.value.orEmpty()
                val user = siteRepository.getCurrentUser(auth)
                updateState {
                    it.copy(
                        currentUserId = user?.id ?: 0,
                    )
                }
            }

            if (uiState.value.initial) {
                val userHandle = uiState.value.user.readableHandle
                val defaultPostSortType =
                    settingsRepository.currentSettings.value.defaultPostSortType
                        .toSortType()
                val customPostSortType =
                    userSortRepository.getForPosts(userHandle)?.toSortType()
                val defaultCommentSortType =
                    settingsRepository.currentSettings.value.defaultCommentSortTypeProfile
                        .toSortType()
                val customCommentSortType =
                    userSortRepository.getForComments(userHandle)?.toSortType()
                updateState {
                    it.copy(
                        postSortType = customPostSortType ?: defaultPostSortType,
                        commentSortType = customCommentSortType ?: defaultCommentSortType,
                    )
                }

                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: UserDetailMvi.Intent) {
        when (intent) {
            is UserDetailMvi.Intent.ChangeSection -> handleChangeSection(intent.section)

            is UserDetailMvi.Intent.DownVoteComment ->
                handleDownVoteComment(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is UserDetailMvi.Intent.DownVotePost ->
                handleDownVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            UserDetailMvi.Intent.HapticIndication -> handleHapticIndication()

            UserDetailMvi.Intent.LoadNextPage -> handleLoadNextPage()

            UserDetailMvi.Intent.Refresh -> handleRefresh()

            is UserDetailMvi.Intent.SaveComment ->
                handleSaveComment(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is UserDetailMvi.Intent.SavePost ->
                handleSavePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is UserDetailMvi.Intent.UpVoteComment ->
                handleUpVoteComment(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is UserDetailMvi.Intent.UpVotePost ->
                handleUpVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is UserDetailMvi.Intent.Share -> handleShare(intent.url)

            UserDetailMvi.Intent.Block -> handleBlock()

            UserDetailMvi.Intent.BlockInstance -> handleBlockInstance()

            is UserDetailMvi.Intent.WillOpenDetail ->
                handleWillOpenDetail(
                    postId = intent.postId,
                    commentId = intent.commentId,
                )

            is UserDetailMvi.Intent.AddUserTag ->
                handleAddUserTag(name = intent.name, color = intent.color)

            is UserDetailMvi.Intent.UpdateTags -> handleUpdateTags(intent.ids)

            is UserDetailMvi.Intent.ChangeSortType ->
                handleChangeSortType(
                    value = intent.value,
                    saveAsDefault = intent.saveAsDefault,
                )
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

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleShare(url: String) {
        shareHelper.share(url)
    }

    private fun handleWillOpenDetail(postId: Long, commentId: Long?) {
        viewModelScope.launch {
            if (commentId == null) {
                val state = postPaginationManager.extractState()
                postNavigationManager.push(state)
            }
            emitEffect(
                UserDetailMvi.Effect.OpenDetail(
                    postId = postId,
                    commentId = commentId,
                ),
            )
        }
    }

    private fun handleChangeSortType(value: SortType, saveAsDefault: Boolean) {
        viewModelScope.launch {
            val userHandle = uiState.value.user.readableHandle
            val section = uiState.value.section
            if (saveAsDefault) {
                when (section) {
                    UserDetailSection.Comments ->
                        userSortRepository.saveForComments(
                            handle = userHandle,
                            value = value.toInt(),
                        )

                    UserDetailSection.Posts ->
                        userSortRepository.saveForPosts(
                            handle = userHandle,
                            value = value.toInt(),
                        )
                }
            }
            applySortType(
                value = value,
                section = section,
            )
        }
    }

    private fun applySortType(value: SortType, section: UserDetailSection) {
        if (uiState.value.postSortType == value && section == UserDetailSection.Posts) {
            return
        }
        if (uiState.value.commentSortType == value && section == UserDetailSection.Comments) {
            return
        }
        viewModelScope.launch(Dispatchers.Main) {
            updateState {
                when (section) {
                    UserDetailSection.Comments -> it.copy(commentSortType = value)
                    UserDetailSection.Posts -> it.copy(postSortType = value)
                }
            }
            emitEffect(UserDetailMvi.Effect.BackToTop)
            delay(50.milliseconds)
            refresh()
        }
    }

    private fun handleChangeSection(section: UserDetailSection) {
        viewModelScope.launch {
            updateState {
                it.copy(section = section)
            }
            updateAvailableSortTypes()
        }
    }

    private suspend fun updateAvailableSortTypes() {
        val sortTypes =
            if (uiState.value.section == UserDetailSection.Posts) {
                getSortTypesUseCase.getTypesForPosts(otherInstance = otherInstance)
            } else {
                // Top is not supported for user comments
                getSortTypesUseCase.getTypesForComments(otherInstance = otherInstance) - SortType.Top.Generic
            }
        updateState { it.copy(availableSortTypes = sortTypes) }
    }

    private suspend fun refresh(initial: Boolean = false) {
        postPaginationManager.reset(
            PostPaginationSpecification.User(
                id = userId,
                name = uiState.value.user.name,
                sortType = uiState.value.postSortType,
                otherInstance = otherInstance,
            ),
        )
        commentPaginationManager.reset(
            CommentPaginationSpecification.User(
                id = userId,
                name = uiState.value.user.name,
                sortType = uiState.value.commentSortType,
                otherInstance = otherInstance,
            ),
        )
        updateState {
            it.copy(
                canFetchMore = true,
                refreshing = !initial,
                initial = initial,
                loading = false,
            )
        }
        val auth = identityRepository.authToken.value
        val refreshedUser =
            userRepository.get(
                id = userId,
                auth = auth,
                otherInstance = otherInstance,
                username = uiState.value.user.name,
            )
        if (refreshedUser != null) {
            updateState { it.copy(user = refreshedUser) }
        }
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }
        updateState { it.copy(loading = true) }
        val refreshing = currentState.refreshing
        val section = currentState.section
        if (section == UserDetailSection.Posts) {
            coroutineScope {
                val posts =
                    async {
                        postPaginationManager.loadNextPage()
                    }.await()
                val comments =
                    async {
                        if (currentState.comments.isEmpty() || refreshing) {
                            // this is needed because otherwise on first selector change
                            // the lazy column scrolls back to top (it must have an empty data set)
                            commentPaginationManager.loadNextPage()
                        } else {
                            currentState.comments
                        }
                    }.await()
                updateState {
                    if (uiState.value.autoLoadImages) {
                        posts.forEach { post ->
                            post.imageUrl.takeIf { i -> i.isNotEmpty() }?.also { url ->
                                imagePreloadManager.preload(url)
                            }
                        }
                    }
                    it.copy(
                        posts = posts,
                        comments = comments,
                        loading = false,
                        canFetchMore = postPaginationManager.canFetchMore,
                        refreshing = false,
                        initial = false,
                    )
                }
            }
        } else {
            val comments = commentPaginationManager.loadNextPage()
            updateState {
                it.copy(
                    comments = comments,
                    loading = false,
                    canFetchMore = commentPaginationManager.canFetchMore,
                    refreshing = false,
                    initial = false,
                )
            }
        }
    }

    private fun handleUpVotePost(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        val newVote = post.myVote <= 0
        val newPost =
            postRepository.asUpVoted(
                post = post,
                voted = newVote,
            )
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.upVote(
                    post = post,
                    auth = auth,
                    voted = newVote,
                )
            if (!success) {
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
                    post = post,
                    auth = auth,
                    saved = newValue,
                )
            if (!success) {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleUpVoteComment(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == id } ?: return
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

    private fun handleDownVoteComment(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == id } ?: return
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

    private fun handleSaveComment(id: Long, feedback: Boolean) {
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val comment = uiState.value.comments.firstOrNull { it.id == id } ?: return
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

    private fun handleBlock() {
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                userRepository.block(
                    id = userId,
                    blocked = true,
                    auth = auth,
                )
                emitEffect(UserDetailMvi.Effect.Success)
            } ?: emitEffect(UserDetailMvi.Effect.Failure)
            updateState { it.copy(asyncInProgress = false) }
        }
    }

    private fun handleBlockInstance() {
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            safeCallSuspend {
                val user = uiState.value.user
                val instanceId = user.instanceId
                val auth = identityRepository.authToken.value
                siteRepository.block(
                    id = instanceId,
                    blocked = true,
                    auth = auth,
                )
                emitEffect(UserDetailMvi.Effect.Success)
            } ?: emitEffect(UserDetailMvi.Effect.Failure)
            updateState { it.copy(asyncInProgress = false) }
        }
    }

    private suspend fun refreshCurrentUserTags() {
        val accountId = accountRepository.getActive()?.id ?: return
        val user = uiState.value.user
        val currentTags =
            userTagRepository.getBelonging(
                accountId = accountId,
                username = user.readableHandle,
            )
        updateState {
            it.copy(
                currentUserTagIds = currentTags.mapNotNull { tag -> tag.id },
            )
        }
    }

    private fun handleAddUserTag(name: String, color: Int?) {
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val model = UserTagModel(name = name, color = color)
            userTagRepository.create(model = model, accountId = accountId)
            val tags = userTagRepository.getAll(accountId).filter { !it.isSpecial }
            updateState {
                it.copy(availableUserTags = tags)
            }
        }
    }

    private fun handleUpdateTags(ids: List<Long>) {
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val username = uiState.value.user.readableHandle
            val currentTagIds =
                userTagRepository
                    .getTags(
                        username = username,
                        accountId = accountId,
                    ).mapNotNull { it.id }

            val idsToRemove = currentTagIds.filter { it !in ids }
            for (id in idsToRemove) {
                userTagRepository.removeMember(
                    username = username,
                    userTagId = id,
                )
            }

            val idsToAdd = ids.filter { it !in currentTagIds }
            for (id in idsToAdd) {
                userTagRepository.addMember(
                    username = username,
                    userTagId = id,
                )
            }
            userTagHelper.clear()
            refreshCurrentUserTags()
        }
    }

    companion object {
        fun getExtras(userId: Long, otherInstance: String) = CreationExtras {
            this[KEY_USER_ID] = userId
            this[KEY_OTHER_INSTANCE] = otherInstance
        }
    }
}

private val KEY_USER_ID = CreationExtras.Key<Long>()
private val KEY_OTHER_INSTANCE = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(UserDetailViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface UserDetailViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): UserDetailViewModel = create(
        userId = extras[KEY_USER_ID] ?: error("userId argument not found"),
        otherInstance = extras[KEY_OTHER_INSTANCE] ?: error("otherInstance argument not found"),
    )

    fun create(@Assisted userId: Long, @Assisted otherInstance: String): UserDetailViewModel
}
