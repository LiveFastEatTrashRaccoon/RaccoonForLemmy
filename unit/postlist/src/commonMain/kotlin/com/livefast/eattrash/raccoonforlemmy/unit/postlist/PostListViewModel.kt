package com.livefast.eattrash.raccoonforlemmy.unit.postlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticEffect
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.core.utils.zombiemode.ZombieModeHelper
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.imageUrl
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toSortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostNavigationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class PostListViewModel(
    private val postPaginationManager: PostPaginationManager,
    private val postRepository: PostRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val identityRepository: IdentityRepository,
    private val siteRepository: SiteRepository,
    private val themeRepository: ThemeRepository,
    private val shareHelper: ShareHelper,
    private val settingsRepository: SettingsRepository,
    private val userRepository: UserRepository,
    private val communityRepository: CommunityRepository,
    private val accountRepository: AccountRepository,
    private val userTagRepository: UserTagRepository,
    private val notificationCenter: NotificationCenter,
    private val hapticFeedback: HapticFeedback,
    private val zombieModeHelper: ZombieModeHelper,
    private val imagePreloadManager: ImagePreloadManager,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val postNavigationManager: PostNavigationManager,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<PostListMvi.Intent, PostListMvi.UiState, PostListMvi.Effect>
    by DefaultMviDelegate(initialState = PostListMvi.UiState()),
    PostListMvi {
    private var hideReadPosts = false

    init {
        viewModelScope.launch {
            apiConfigurationRepository.instance
                .onEach { instance ->
                    updateState {
                        it.copy(instance = instance)
                    }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { logged ->
                    refreshUser()
                    updateState { it.copy(isLogged = logged ?: false) }
                    updateAvailableSortTypes()
                    onFirstLoad()
                }.launchIn(this)
            combine(
                identityRepository.isLogged.map { it == true },
                settingsRepository.currentSettings.map { it.enableSwipeActions },
            ) { logged, swipeActionsEnabled ->
                logged && swipeActionsEnabled
            }.onEach { value ->
                updateState { it.copy(swipeActionsEnabled = value) }
            }.launchIn(this)
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)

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
                            showScores = settings.showScores,
                            fadeReadPosts = settings.fadeReadPosts,
                            showUnreadComments = settings.showUnreadComments,
                        )
                    }
                }.launchIn(this)

            notificationCenter
                .subscribe(NotificationCenterEvent.PostUpdated::class)
                .onEach { evt ->
                    if (evt.model.deleted) {
                        handlePostDelete(evt.model)
                    } else {
                        handlePostUpdate(evt.model)
                    }
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.Logout::class)
                .onEach {
                    handleLogout()
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.ChangeFeedType::class)
                .onEach { evt ->
                    handleChangeFeedType(evt.value)
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.InstanceSelected::class)
                .onEach {
                    refresh(initial = true)
                    delay(100.milliseconds)
                    emitEffect(PostListMvi.Effect.BackToTop)
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.ResetHome::class)
                .onEach {
                    onFirstLoad()
                }.launchIn(this)

            zombieModeHelper.index
                .onEach { index ->
                    if (uiState.value.zombieModeActive) {
                        emitEffect(PostListMvi.Effect.ZombieModeTick(index))
                    }
                }.launchIn(this)

            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(
                            downVoteEnabled = value,
                        )
                    }
                }.launchIn(this)
        }

        if (uiState.value.initial) {
            onFirstLoad()
        }
    }

    private fun onFirstLoad() {
        viewModelScope.launch {
            val settings = settingsRepository.currentSettings.value
            updateState {
                it.copy(
                    listingType = settings.defaultListingType.toListingType(),
                    sortType = settings.defaultPostSortType.toSortType(),
                )
            }
            refreshUser()
            refresh(initial = true)
            emitEffect(PostListMvi.Effect.BackToTop)
        }
    }

    private suspend fun refreshUser() {
        val auth = identityRepository.authToken.value.orEmpty()
        val user = siteRepository.getCurrentUser(auth)
        updateState {
            it.copy(currentUserId = user?.id ?: 0)
        }
    }

    private suspend fun updateAvailableSortTypes() {
        val sortTypes = getSortTypesUseCase.getTypesForPosts()
        updateState { it.copy(availableSortTypes = sortTypes) }
    }

    override fun reduce(intent: PostListMvi.Intent) {
        when (intent) {
            PostListMvi.Intent.LoadNextPage -> handleLoadNextPage()

            is PostListMvi.Intent.Refresh -> handleRefresh(hardReset = intent.hardReset)

            is PostListMvi.Intent.ChangeListing -> handleChangeFeedType(intent.value)

            is PostListMvi.Intent.DownVotePost ->
                handleDownVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is PostListMvi.Intent.SavePost ->
                handleSavePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is PostListMvi.Intent.UpVotePost ->
                handleUpVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            PostListMvi.Intent.HapticIndication -> handleHapticIndication()

            is PostListMvi.Intent.DeletePost -> handleDeletePost(intent.id)

            is PostListMvi.Intent.Share -> handleShare(intent.url)

            is PostListMvi.Intent.MarkAsRead -> handleMarkAsRead(intent.id)

            PostListMvi.Intent.ClearRead -> handleClearRead()

            is PostListMvi.Intent.Hide -> handleHide(intent.id)

            PostListMvi.Intent.PauseZombieMode -> handlePauseZombieMode()

            is PostListMvi.Intent.StartZombieMode -> handleStartZombieMode(intent.index)

            is PostListMvi.Intent.WillOpenDetail -> handleWillOpenDetail(intent.id)

            is PostListMvi.Intent.ToggleRead -> handleToggleRead(intent.id)

            is PostListMvi.Intent.BlockActionSelected ->
                handleBlockActionSelected(
                    userId = intent.userId,
                    communityId = intent.communityId,
                    instanceId = intent.instanceId,
                )

            is PostListMvi.Intent.ChangeFeedType -> handleChangeFeedType(intent.value)

            is PostListMvi.Intent.ChangeSortType -> handleChangeSortType(intent.value)
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun handleRefresh(hardReset: Boolean) {
        viewModelScope.launch {
            if (hardReset) {
                refreshUser()
            }
            refresh()
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleShare(url: String) {
        shareHelper.share(url)
    }

    private fun handleMarkAsRead(id: Long) {
        viewModelScope.launch {
            uiState.value.posts.firstOrNull { it.id == id }?.also { post ->
                markAsRead(post)
            }
        }
    }

    private fun handlePauseZombieMode() {
        viewModelScope.launch {
            updateState { it.copy(zombieModeActive = false) }
            zombieModeHelper.pause()
        }
    }

    private fun handleStartZombieMode(index: Int) {
        viewModelScope.launch {
            updateState { it.copy(zombieModeActive = true) }
            zombieModeHelper.start(
                initialValue = index,
                interval = settingsRepository.currentSettings.value.zombieModeInterval,
            )
        }
    }

    private fun handleWillOpenDetail(id: Long) {
        viewModelScope.launch {
            uiState.value.posts.firstOrNull { it.id == id }?.also { post ->
                markAsRead(post)
                val state = postPaginationManager.extractState()
                postNavigationManager.push(state)
                emitEffect(PostListMvi.Effect.OpenDetail(post))
            }
        }
    }

    private fun handleToggleRead(id: Long) {
        viewModelScope.launch {
            uiState.value.posts.firstOrNull { it.id == id }?.also { post ->
                setRead(post = post, read = !post.read)
            }
        }
    }

    private fun handleBlockActionSelected(userId: Long?, communityId: Long?, instanceId: Long?) {
        when {
            userId != null -> blockUser(userId)
            communityId != null -> blockCommunity(communityId)
            instanceId != null -> blockInstance(instanceId)
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        hideReadPosts = false
        val listingType = uiState.value.listingType ?: return
        val sortType = uiState.value.sortType ?: return
        zombieModeHelper.pause()
        postPaginationManager.reset(
            PostPaginationSpecification.Listing(
                listingType = listingType,
                sortType = sortType,
                includeNsfw = settingsRepository.currentSettings.value.includeNsfw,
            ),
        )
        updateState {
            it.copy(
                initial = initial,
                canFetchMore = true,
                refreshing = !initial,
                loading = false,
                zombieModeActive = false,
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
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }
        updateState { it.copy(loading = true) }
        val posts =
            postPaginationManager.loadNextPage().let {
                if (!hideReadPosts) {
                    it
                } else {
                    it.filter { post -> !post.read }
                }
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
                loading = if (it.initial) posts.isEmpty() else false,
                canFetchMore = postPaginationManager.canFetchMore,
                refreshing = false,
                initial = if (it.initial) posts.isEmpty() else false,
            )
        }
    }

    private fun handleChangeSortType(value: SortType) {
        if (uiState.value.sortType == value) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(sortType = value) }
            emitEffect(PostListMvi.Effect.BackToTop)
            delay(50.milliseconds)
            refresh()
        }
    }

    private fun handleChangeFeedType(value: ListingType) {
        if (uiState.value.listingType == value) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(listingType = value) }
            emitEffect(PostListMvi.Effect.BackToTop)
            delay(50.milliseconds)
            refresh()
        }
    }

    private fun handleUpVotePost(id: Long, feedback: Boolean) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val newVote = post.myVote <= 0
        val newPost =
            postRepository.asUpVoted(
                post = post,
                voted = newVote,
            )
        handlePostUpdate(newPost)
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.upVote(
                    post = post,
                    auth = auth,
                    voted = newVote,
                )
            if (success) {
                if (shouldBeMarkedAsRead) {
                    markAsRead(newPost)
                } else {
                    handlePostUpdate(newPost)
                }
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private suspend fun markAsRead(post: PostModel) {
        if (post.read) {
            return
        }

        setRead(post = post, read = true)
    }

    private suspend fun setRead(post: PostModel, read: Boolean) {
        val newPost = post.copy(read = read)
        val auth = identityRepository.authToken.value.orEmpty()
        val success =
            postRepository.setRead(
                read = read,
                postId = post.id,
                auth = auth,
            )
        if (success) {
            handlePostUpdate(newPost)
        } else {
            handlePostUpdate(post)
        }
    }

    private fun handleDownVotePost(id: Long, feedback: Boolean) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val newValue = post.myVote >= 0
        val newPost =
            postRepository.asDownVoted(
                post = post,
                downVoted = newValue,
            )
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.downVote(
                    post = post,
                    auth = auth,
                    downVoted = newValue,
                )
            if (success) {
                if (shouldBeMarkedAsRead) {
                    markAsRead(newPost)
                } else {
                    handlePostUpdate(newPost)
                }
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleSavePost(id: Long, feedback: Boolean) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val newValue = !post.saved
        val newPost =
            postRepository.asSaved(
                post = post,
                saved = newValue,
            )
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
        handlePostUpdate(newPost)
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.save(
                    post = post,
                    auth = auth,
                    saved = newValue,
                )
            if (success) {
                if (shouldBeMarkedAsRead) {
                    markAsRead(newPost)
                } else {
                    handlePostUpdate(newPost)
                }
            } else {
                handlePostUpdate(post)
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

    private fun handleLogout() {
        viewModelScope.launch {
            updateState {
                it.copy(
                    posts = emptyList(),
                    isLogged = false,
                )
            }
            onFirstLoad()
        }
    }

    private fun handleDeletePost(id: Long) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newPost = postRepository.delete(id = id, auth = auth)
            if (newPost != null) {
                handlePostDelete(newPost)
            }
        }
    }

    private fun handlePostDelete(post: PostModel) {
        viewModelScope.launch {
            updateState {
                it.copy(posts = it.posts.filter { p -> p.id != post.id })
            }
        }
    }

    private fun handleClearRead() {
        viewModelScope.launch {
            hideReadPosts = true
            updateState {
                val newPosts = it.posts.filter { e -> !e.read }
                it.copy(posts = newPosts)
            }
        }
    }

    private fun handleHide(id: Long) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val success =
                postRepository.hide(
                    hidden = true,
                    postId = post.id,
                    auth = auth,
                )
            if (success) {
                updateState {
                    val newPosts = it.posts.filter { e -> e.id != post.id }
                    it.copy(
                        posts = newPosts,
                    )
                }
            }
        }
    }

    private fun blockUser(userId: Long) {
        viewModelScope.launch {
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                userRepository.block(
                    id = userId,
                    blocked = true,
                    auth = auth,
                )
            }
        }
    }

    private fun blockCommunity(communityId: Long) {
        viewModelScope.launch {
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                communityRepository.block(
                    id = communityId,
                    blocked = true,
                    auth = auth,
                )
            }
        }
    }

    private fun blockInstance(instanceId: Long) {
        viewModelScope.launch {
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                siteRepository.block(
                    id = instanceId,
                    blocked = true,
                    auth = auth,
                )
            }
        }
    }
}
