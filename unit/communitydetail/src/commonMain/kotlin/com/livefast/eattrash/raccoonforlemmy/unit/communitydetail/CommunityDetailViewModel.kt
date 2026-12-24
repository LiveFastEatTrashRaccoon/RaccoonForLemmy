package com.livefast.eattrash.raccoonforlemmy.unit.communitydetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FavoriteCommunityModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.FavoriteCommunityRepository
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
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityVisibilityType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.containsId
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.imageUrl
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toInt
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toSortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostNavigationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination.PostPaginationSpecification
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@AssistedInject
class CommunityDetailViewModel(
    @Assisted private val communityId: Long,
    @Assisted private val otherInstance: String,
    private val identityRepository: IdentityRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val postPaginationManager: PostPaginationManager,
    private val communityRepository: CommunityRepository,
    private val postRepository: PostRepository,
    private val siteRepository: SiteRepository,
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val favoriteCommunityRepository: FavoriteCommunityRepository,
    private val shareHelper: ShareHelper,
    private val hapticFeedback: HapticFeedback,
    private val zombieModeHelper: ZombieModeHelper,
    private val imagePreloadManager: ImagePreloadManager,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val notificationCenter: NotificationCenter,
    private val itemCache: LemmyItemCache,
    private val communitySortRepository: CommunitySortRepository,
    private val postNavigationManager: PostNavigationManager,
    private val communityPreferredLanguageRepository: CommunityPreferredLanguageRepository,
    private val userTagRepository: UserTagRepository,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<CommunityDetailMvi.Intent, CommunityDetailMvi.UiState, CommunityDetailMvi.Effect>
    by DefaultMviDelegate(initialState = CommunityDetailMvi.UiState()),
    CommunityDetailMvi {
    private var hideReadPosts = false

    init {
        viewModelScope.launch {
            if (uiState.value.community.id == 0L) {
                val community = itemCache.getCommunity(communityId) ?: CommunityModel()
                updateState {
                    it.copy(
                        community = community,
                        instance =
                        otherInstance.takeIf { n -> n.isNotEmpty() }
                            ?: apiConfigurationRepository.instance.value,
                    )
                }
            }

            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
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

            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            blurNsfw = settings.blurNsfw,
                            doubleTapActionEnabled = settings.enableDoubleTapAction,
                            fullHeightImages = settings.fullHeightImages,
                            fullWidthImages = settings.fullWidthImages,
                            voteFormat = settings.voteFormat,
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            actionsOnSwipeToStartPosts = settings.actionsOnSwipeToStartPosts,
                            actionsOnSwipeToEndPosts = settings.actionsOnSwipeToEndPosts,
                            showScores = settings.showScores,
                            fadeReadPosts = settings.fadeReadPosts,
                            showUnreadComments = settings.showUnreadComments,
                        )
                    }
                }.launchIn(this)

            zombieModeHelper.index
                .onEach { index ->
                    if (uiState.value.zombieModeActive) {
                        emitEffect(CommunityDetailMvi.Effect.ZombieModeTick(index))
                    }
                }.launchIn(this)

            notificationCenter
                .subscribe(NotificationCenterEvent.PostUpdated::class)
                .onEach { evt ->
                    handlePostUpdate(evt.model)
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.PostRemoved::class)
                .onEach { evt ->
                    handlePostDelete(evt.model.id)
                }.launchIn(this)
            notificationCenter
                .subscribe(NotificationCenterEvent.UserBannedPost::class)
                .onEach { evt ->
                    val postId = evt.postId
                    val newUser = evt.user
                    updateState {
                        it.copy(
                            posts =
                            it.posts.map { p ->
                                if (p.id == postId) {
                                    p.copy(
                                        creator = newUser,
                                        updateDate = newUser.updateDate,
                                    )
                                } else {
                                    p
                                }
                            },
                        )
                    }
                }.launchIn(this)

            uiState
                .map { it.searchText }
                .distinctUntilChanged()
                .drop(1)
                .debounce(1_000)
                .onEach { _ ->
                    if (!uiState.value.initial) {
                        updateState { it.copy(loading = false) }
                        emitEffect(CommunityDetailMvi.Effect.BackToTop)
                        delay(50.milliseconds)
                        refresh()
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
            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(
                            downVoteEnabled = value,
                        )
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                val communityHandle = uiState.value.community.readableHandle
                val defaultPostSortType =
                    settingsRepository.currentSettings.value.defaultPostSortType
                        .toSortType()
                val customPostSortType =
                    communitySortRepository.get(communityHandle)?.toSortType()
                val preferredLanguageId = communityPreferredLanguageRepository.get(communityHandle)
                val auth = identityRepository.authToken.value.orEmpty()
                val languages = siteRepository.getLanguages(auth)
                updateState {
                    it.copy(
                        sortType = customPostSortType ?: defaultPostSortType,
                        currentPreferredLanguageId = preferredLanguageId,
                        availableLanguages = languages,
                        currentUserId = identityRepository.cachedUser?.id ?: 0,
                    )
                }
                refresh(initial = true)
            }
        }
    }

    private suspend fun updateAvailableSortTypes() {
        val sortTypes = getSortTypesUseCase.getTypesForPosts(otherInstance = otherInstance)
        updateState { it.copy(availableSortTypes = sortTypes) }
    }

    override fun reduce(intent: CommunityDetailMvi.Intent) {
        when (intent) {
            CommunityDetailMvi.Intent.LoadNextPage -> handleLoadNextPage()

            CommunityDetailMvi.Intent.Refresh -> handleRefresh()

            is CommunityDetailMvi.Intent.DownVotePost ->
                handleDownVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is CommunityDetailMvi.Intent.Share -> handleShare(intent.url)

            is CommunityDetailMvi.Intent.SavePost ->
                handleSavePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            is CommunityDetailMvi.Intent.UpVotePost ->
                handleUpVotePost(
                    id = intent.id,
                    feedback = intent.feedback,
                )

            CommunityDetailMvi.Intent.HapticIndication -> handleHapticIndication()

            CommunityDetailMvi.Intent.Subscribe -> handleSubscribe()

            CommunityDetailMvi.Intent.Unsubscribe -> handleUnsubscribe()

            is CommunityDetailMvi.Intent.DeletePost -> handlePostDelete(intent.id)

            CommunityDetailMvi.Intent.Block -> handleBlock()

            CommunityDetailMvi.Intent.BlockInstance -> handleBlockInstance()

            is CommunityDetailMvi.Intent.MarkAsRead -> handleMarkAsRead(intent.id)

            CommunityDetailMvi.Intent.ClearRead -> handleClearRead()

            is CommunityDetailMvi.Intent.Hide -> handleHide(intent.id)

            CommunityDetailMvi.Intent.PauseZombieMode -> handlePauseZombieMode()

            is CommunityDetailMvi.Intent.StartZombieMode -> handleStartZombieMode(intent.index)

            is CommunityDetailMvi.Intent.ModFeaturePost -> handleModFeaturePost(intent.id)

            is CommunityDetailMvi.Intent.AdminFeaturePost -> handleAdminFeaturePost(intent.id)

            is CommunityDetailMvi.Intent.ModLockPost -> handleModLockPost(intent.id)

            is CommunityDetailMvi.Intent.ModToggleModUser -> handleModToggleModUser(intent.id)

            CommunityDetailMvi.Intent.ToggleFavorite -> handleToggleFavorite()

            is CommunityDetailMvi.Intent.ChangeSearching -> handleChangeSearching(intent.value)

            is CommunityDetailMvi.Intent.SetSearch -> handleSetSearch(intent.value)

            is CommunityDetailMvi.Intent.WillOpenDetail -> handleWillOpenDetail(intent.id)

            CommunityDetailMvi.Intent.UnhideCommunity -> handleUnhideCommunity()

            is CommunityDetailMvi.Intent.SelectPreferredLanguage ->
                handleSelectPreferredLanguage(intent.languageId)

            CommunityDetailMvi.Intent.DeleteCommunity -> handleDeleteCommunity()

            is CommunityDetailMvi.Intent.RestorePost -> handleRestorePost(intent.id)

            is CommunityDetailMvi.Intent.ToggleRead -> handleToggleRead(intent.id)

            is CommunityDetailMvi.Intent.ChangeSortType ->
                handleChangeSortType(
                    value = intent.value,
                    saveAsDefault = intent.saveAsDefault,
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
        }
    }

    private fun handleShare(url: String) {
        shareHelper.share(url)
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleMarkAsRead(id: Long) {
        viewModelScope.launch {
            markAsRead(uiState.value.posts.first { it.id == id })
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

    private fun handleChangeSearching(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(searching = value) }
            if (!value) {
                handleSetSearch("")
            }
        }
    }

    private fun handleWillOpenDetail(id: Long) {
        viewModelScope.launch {
            uiState.value.posts
                .firstOrNull { it.id == id }
                ?.also { post ->
                    markAsRead(post)
                    val state = postPaginationManager.extractState()
                    postNavigationManager.push(state)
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

    private fun handleChangeSortType(value: SortType, saveAsDefault: Boolean) {
        viewModelScope.launch {
            val communityHandle = uiState.value.community.readableHandle
            if (saveAsDefault) {
                communitySortRepository.save(
                    handle = communityHandle,
                    value = value.toInt(),
                )
            }
            applySortType(value)
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        hideReadPosts = false
        val currentState = uiState.value
        zombieModeHelper.pause()
        postPaginationManager.reset(
            PostPaginationSpecification.Community(
                id = currentState.community.id,
                sortType = currentState.sortType,
                name = currentState.community.name,
                otherInstance = otherInstance,
                query = currentState.searchText.takeIf { currentState.searching },
                includeNsfw = settingsRepository.currentSettings.value.includeNsfw,
            ),
        )
        updateState {
            it.copy(
                canFetchMore = true,
                refreshing = !initial,
                initial = initial,
            )
        }
        val auth = identityRepository.authToken.value
        val accountId = accountRepository.getActive()?.id
        val isFavorite =
            favoriteCommunityRepository.getBy(
                accountId = accountId,
                communityId = currentState.community.id,
            ) != null
        val refreshedCommunity =
            communityRepository
                .get(
                    auth = auth,
                    name = currentState.community.name,
                    id = currentState.community.id,
                    instance = otherInstance,
                )?.copy(favorite = isFavorite)
        val moderators =
            communityRepository.getModerators(
                auth = auth,
                id = currentState.community.id,
            )
        if (refreshedCommunity != null) {
            val newNotices = currentState.notices.toMutableList()
            if (refreshedCommunity.visibilityType == CommunityVisibilityType.LocalOnly &&
                newNotices.none { it == CommunityNotices.LocalOnlyVisibility }
            ) {
                newNotices += CommunityNotices.LocalOnlyVisibility
            }
            if (refreshedCommunity.currentlyBanned && newNotices.none { it == CommunityNotices.BannedUser }) {
                newNotices += CommunityNotices.BannedUser
            }
            updateState {
                it.copy(
                    community = refreshedCommunity,
                    moderators = moderators,
                    loading = false,
                    zombieModeActive = false,
                    notices = newNotices,
                )
            }
        }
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

    private fun applySortType(value: SortType) {
        if (uiState.value.sortType == value) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(sortType = value) }
            emitEffect(CommunityDetailMvi.Effect.BackToTop)
            delay(50.milliseconds)
            refresh()
        }
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }
        updateState { it.copy(loading = true) }
        val posts =
            postPaginationManager
                .loadNextPage()
                .let {
                    if (!hideReadPosts) {
                        it
                    } else {
                        it.filter { post -> !post.read }
                    }
                }.let {
                    if (currentState.searching) {
                        it.filter { post ->
                            listOf(post.title, post.text).any { s ->
                                s.contains(
                                    other = currentState.searchText,
                                    ignoreCase = true,
                                )
                            }
                        }
                    } else {
                        it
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
                loading = false,
                canFetchMore = postPaginationManager.canFetchMore,
                refreshing = false,
                initial = false,
            )
        }
    }

    private fun handleUpVotePost(id: Long, feedback: Boolean) {
        val post = uiState.value.posts.firstOrNull { it.id == id } ?: return
        if (feedback) {
            hapticFeedback.vibrate()
        }
        val newValue = post.myVote <= 0
        val newPost =
            postRepository.asUpVoted(
                post = post,
                voted = newValue,
            )
        val shouldBeMarkedAsRead = settingsRepository.currentSettings.value.markAsReadOnInteraction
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
                completeInteraction(newPost = newPost, shouldBeMarkedAsRead = shouldBeMarkedAsRead)
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private suspend fun completeInteraction(newPost: PostModel, shouldBeMarkedAsRead: Boolean) {
        val markedAsRead =
            shouldBeMarkedAsRead &&
                !newPost.read &&
                postRepository.setRead(
                    read = true,
                    postId = newPost.id,
                    auth = identityRepository.authToken.value.orEmpty(),
                )
        val updatedPost = if (markedAsRead) newPost.copy(read = true) else newPost
        handlePostUpdate(updatedPost)
        notificationCenter.send(
            event = NotificationCenterEvent.PostUpdated(updatedPost),
        )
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
                    auth = auth,
                    post = post,
                    downVoted = newValue,
                )
            if (success) {
                completeInteraction(
                    newPost = newPost,
                    shouldBeMarkedAsRead = shouldBeMarkedAsRead,
                )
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
                    auth = auth,
                    post = post,
                    saved = newValue,
                )
            if (success) {
                completeInteraction(
                    newPost = newPost,
                    shouldBeMarkedAsRead = shouldBeMarkedAsRead,
                )
            } else {
                handlePostUpdate(post)
            }
        }
    }

    private fun handleSubscribe() {
        hapticFeedback.vibrate()
        viewModelScope.launch {
            val community =
                communityRepository.subscribe(
                    auth = identityRepository.authToken.value,
                    id = communityId,
                )
            if (community != null) {
                updateState { it.copy(community = community) }
                notificationCenter.send(NotificationCenterEvent.CommunitySubscriptionChanged(community))
            }
        }
    }

    private fun handleUnsubscribe() {
        hapticFeedback.vibrate()
        viewModelScope.launch {
            val community =
                communityRepository.unsubscribe(
                    auth = identityRepository.authToken.value,
                    id = communityId,
                )
            if (community != null) {
                updateState { it.copy(community = community) }
                notificationCenter.send(
                    NotificationCenterEvent.CommunitySubscriptionChanged(
                        community,
                    ),
                )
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

    private fun handlePostDelete(id: Long) {
        viewModelScope.launch {
            updateState { it.copy(posts = it.posts.filter { post -> post.id != id }) }
        }
    }

    private fun handleBlock() {
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value
                communityRepository.block(
                    id = communityId,
                    blocked = true,
                    auth = auth,
                )
                emitEffect(CommunityDetailMvi.Effect.Success)
            } ?: emitEffect(CommunityDetailMvi.Effect.Failure)
            updateState { it.copy(asyncInProgress = false) }
        }
    }

    private fun handleBlockInstance() {
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            safeCallSuspend {
                val community = uiState.value.community
                val instanceId = community.instanceId
                val auth = identityRepository.authToken.value
                siteRepository.block(instanceId, true, auth)
                emitEffect(CommunityDetailMvi.Effect.Success)
            } ?: emitEffect(CommunityDetailMvi.Effect.Failure)
            updateState { it.copy(asyncInProgress = false) }
        }
    }

    private fun handleClearRead() {
        viewModelScope.launch {
            hideReadPosts = true
            updateState {
                val newPosts = it.posts.filter { e -> !e.read }
                it.copy(
                    posts = newPosts,
                )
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

    private fun handleModToggleModUser(userId: Long) {
        viewModelScope.launch {
            val isModerator = uiState.value.moderators.containsId(userId)
            val auth = identityRepository.authToken.value.orEmpty()
            val newModerators =
                communityRepository.addModerator(
                    auth = auth,
                    communityId = communityId,
                    added = !isModerator,
                    userId = userId,
                )
            updateState {
                it.copy(moderators = newModerators)
            }
        }
    }

    private fun handleToggleFavorite() {
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: 0L
            val newValue = !uiState.value.community.favorite
            if (newValue) {
                val model = FavoriteCommunityModel(communityId = communityId)
                favoriteCommunityRepository.create(model, accountId)
                notificationCenter.send(NotificationCenterEvent.FavoritesUpdated)
            } else {
                favoriteCommunityRepository.getBy(accountId, communityId)?.also { toDelete ->
                    favoriteCommunityRepository.delete(accountId, toDelete)
                    notificationCenter.send(NotificationCenterEvent.FavoritesUpdated)
                }
            }
            val newCommunity = uiState.value.community.copy(favorite = newValue)
            updateState { it.copy(community = newCommunity) }
            emitEffect(CommunityDetailMvi.Effect.Success)
        }
    }

    private fun handleSetSearch(value: String) {
        viewModelScope.launch {
            updateState { it.copy(searchText = value) }
        }
    }

    private fun handleUnhideCommunity() {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value
            safeCallSuspend {
                communityRepository.hide(
                    auth = auth,
                    communityId = communityId,
                    hidden = false,
                )
                emitEffect(CommunityDetailMvi.Effect.Success)
            } ?: emitEffect(CommunityDetailMvi.Effect.Failure)
        }
    }

    private fun handleSelectPreferredLanguage(languageId: Long?) {
        viewModelScope.launch {
            val communityHandle = uiState.value.community.readableHandle
            communityPreferredLanguageRepository.save(handle = communityHandle, value = languageId)
            updateState {
                it.copy(currentPreferredLanguageId = languageId)
            }
        }
    }

    private fun handleDeleteCommunity() {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            safeCallSuspend {
                communityRepository.delete(
                    auth = auth,
                    communityId = communityId,
                )
                emitEffect(CommunityDetailMvi.Effect.Back)
            } ?: emitEffect(CommunityDetailMvi.Effect.Failure)
        }
    }

    private fun handleRestorePost(id: Long) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val newPost =
                postRepository.restore(
                    id = id,
                    auth = auth,
                )
            if (newPost != null) {
                handlePostUpdate(newPost)
            }
        }
    }

    companion object {
        fun getExtras(communityId: Long, otherInstance: String) = CreationExtras {
            this[KEY_COMMUNITY_ID] = communityId
            this[KEY_OTHER_INSTANCE] = otherInstance
        }
    }
}

private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()
private val KEY_OTHER_INSTANCE = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(CommunityDetailViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface CommunityDetailViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): CommunityDetailViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID] ?: error("communityId argument not found"),
        otherInstance = extras[KEY_OTHER_INSTANCE] ?: error("otherInstance argument not found"),
    )

    fun create(@Assisted communityId: Long, @Assisted otherInstance: String): CommunityDetailViewModel
}
