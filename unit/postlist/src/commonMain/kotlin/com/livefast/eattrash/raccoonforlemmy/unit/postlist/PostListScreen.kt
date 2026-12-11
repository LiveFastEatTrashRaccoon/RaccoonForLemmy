package com.livefast.eattrash.raccoonforlemmy.unit.postlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeActionCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.BlockActionType
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.notifications.di.rememberNotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_activate_zombie_mode
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_clear_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_copy_clipboard
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_create_post
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_deactivate_zombie_mode
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_toggle_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.add
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_retry
import com.livefast.eattrash.raccoonforlemmy.core.resources.clear_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_block
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_both
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_text
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_cross_post
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_hide
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_report
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_see_raw
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_list_load_more_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync_disabled
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.keepscreenon.rememberKeepScreenOn
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.ModerateWithReasonAction
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.toInt
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.components.PostsTopBar
import com.livefast.eattrash.raccoonforlemmy.unit.rawcontent.RawContentDialog
import com.livefast.eattrash.raccoonforlemmy.unit.selectinstance.SelectInstanceBottomSheet
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListScreen(
    modifier: Modifier = Modifier,
    model: PostListMviModel = getViewModel<PostListViewModel>(),
    lazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val themeRepository = rememberThemeRepository()
    val upVoteColor by themeRepository.upVoteColor.collectAsState()
    val downVoteColor by themeRepository.downVoteColor.collectAsState()
    val replyColor by themeRepository.replyColor.collectAsState()
    val saveColor by themeRepository.saveColor.collectAsState()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val defaultReplyColor = MaterialTheme.colorScheme.secondary
    val defaultSaveColor = MaterialTheme.colorScheme.secondaryContainer
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    val drawerCoordinator = rememberDrawerCoordinator()
    val scope = rememberCoroutineScope()
    val notificationCenter = rememberNotificationCenter()
    var rawContent by remember { mutableStateOf<Any?>(null) }
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val keepScreenOn = rememberKeepScreenOn()
    val mainRouter = rememberMainRouter()
    val connection = navigationCoordinator.getBottomBarScrollConnection()
    val bottomNavigationInset =
        with(LocalDensity.current) {
            WindowInsets.navigationBars.getBottom(this).toDp()
        }
    val clipboard = LocalClipboard.current
    val clipboardHelper = rememberClipboardHelper(clipboard)
    var itemIdToDelete by remember { mutableStateOf<Long?>(null) }
    var listingTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var shareBottomSheetUrls by remember { mutableStateOf<List<String>?>(null) }
    var blockBottomSheetItems by remember {
        mutableStateOf<List<Triple<BlockActionType, Long?, String?>>?>(null)
    }
    var sortBottomSheetOpened by remember { mutableStateOf(false) }
    var copyPostBottomSheet by remember { mutableStateOf<PostModel?>(null) }
    var selectInstanceBottomSheetOpened by remember { mutableStateOf(false) }

    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.onDoubleTabSelection
            .onEach { section ->
                if (section == TabNavigationSection.Home) {
                    runCatching {
                        lazyListState.scrollToItem(0)
                        navigationCoordinator.showBottomBar()
                        topAppBarState.heightOffset = 0f
                        topAppBarState.contentOffset = 0f
                    }
                }
            }.launchIn(this)
    }
    LaunchedEffect(model) {
        model.effects
            .onEach { effect ->
                when (effect) {
                    PostListMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            navigationCoordinator.showBottomBar()
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    is PostListMviModel.Effect.ZombieModeTick -> {
                        runCatching {
                            if (effect.index >= 0) {
                                lazyListState.animateScrollBy(
                                    value = settings.zombieModeScrollAmount,
                                    animationSpec = tween(350),
                                )
                            }
                        }
                    }

                    is PostListMviModel.Effect.OpenDetail ->
                        mainRouter.openPostDetail(effect.post)
                }
            }.launchIn(this)
    }
    LaunchedEffect(uiState.zombieModeActive) {
        if (uiState.zombieModeActive) {
            keepScreenOn.activate()
        } else {
            keepScreenOn.deactivate()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            PostsTopBar(
                currentInstance = uiState.instance,
                listingType = uiState.listingType,
                sortType = uiState.sortType,
                scrollBehavior = scrollBehavior,
                topAppBarState = topAppBarState,
                onTapHamburger = {
                    scope.launch {
                        drawerCoordinator.toggleDrawer()
                    }
                },
                onSelectListingType = {
                    listingTypeBottomSheetOpened = true
                },
                onSelectInstance =
                {
                    selectInstanceBottomSheetOpened = true
                }.takeIf { !uiState.isLogged },
                onSelectSortType = {
                    sortBottomSheetOpened = true
                },
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isFabVisible,
                enter =
                slideInVertically(
                    initialOffsetY = { it * 2 },
                ),
                exit =
                slideOutVertically(
                    targetOffsetY = { it * 2 },
                ),
            ) {
                FloatingActionButtonMenu(
                    modifier =
                    Modifier.padding(
                        bottom = Spacing.xxxl + Spacing.s + bottomNavigationInset,
                    ),
                    items =
                    buildList {
                        if (uiState.zombieModeActive) {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.sync_disabled),
                                    text = stringResource(CoreRes.string.action_deactivate_zombie_mode),
                                    onSelected = {
                                        model.reduce(PostListMviModel.Intent.PauseZombieMode)
                                    },
                                )
                        } else {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.sync),
                                    text = stringResource(CoreRes.string.action_activate_zombie_mode),
                                    onSelected = {
                                        model.reduce(
                                            PostListMviModel.Intent.StartZombieMode(
                                                -1,
                                            ),
                                        )
                                    },
                                )
                        }
                        this +=
                            FloatingActionButtonMenuItem(
                                icon = vectorResource(CoreRes.drawable.unfold_less),
                                text = stringResource(CoreRes.string.action_back_to_top),
                                onSelected = {
                                    scope.launch {
                                        runCatching {
                                            lazyListState.scrollToItem(0)
                                            navigationCoordinator.showBottomBar()
                                            topAppBarState.heightOffset = 0f
                                            topAppBarState.contentOffset = 0f
                                        }
                                    }
                                },
                            )
                        if (uiState.isLogged) {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.clear_all),
                                    text = stringResource(CoreRes.string.action_clear_read),
                                    onSelected = {
                                        model.reduce(PostListMviModel.Intent.ClearRead)
                                        scope.launch {
                                            runCatching {
                                                lazyListState.scrollToItem(0)
                                                navigationCoordinator.showBottomBar()
                                                topAppBarState.heightOffset = 0f
                                                topAppBarState.contentOffset = 0f
                                            }
                                        }
                                    },
                                )

                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.add),
                                    text = stringResource(CoreRes.string.action_create_post),
                                    onSelected = {
                                        mainRouter.openCreatePost(
                                            forceCommunitySelection = true,
                                        )
                                    },
                                )
                        }
                    },
                )
            }
        },
    ) { padding ->
        if (uiState.currentUserId != null) {
            PullToRefreshBox(
                modifier =
                Modifier
                    .padding(
                        top = padding.calculateTopPadding(),
                    ).then(
                        if (connection != null && settings.hideNavigationBarWhileScrolling) {
                            Modifier.nestedScroll(connection)
                        } else {
                            Modifier
                        },
                    ).then(
                        if (settings.hideNavigationBarWhileScrolling) {
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        } else {
                            Modifier
                        },
                    ).nestedScroll(fabNestedScrollConnection),
                isRefreshing = uiState.refreshing,
                onRefresh = {
                    model.reduce(PostListMviModel.Intent.Refresh())
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = lazyListState,
                    userScrollEnabled = !uiState.zombieModeActive,
                ) {
                    if (uiState.posts.isEmpty() && uiState.initial && uiState.loading) {
                        items(5) {
                            PostCardPlaceholder(
                                postLayout = uiState.postLayout,
                            )
                            if (uiState.postLayout != PostLayout.Card) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.interItem))
                            } else {
                                Spacer(modifier = Modifier.height(Spacing.interItem))
                            }
                        }
                    }
                    items(
                        items = uiState.posts,
                        // isLogged is added to the key to force swipe action refresh
                        key = {
                            it.id.toString() + (
                                it.updateDate ?: it.publishDate
                                ) + uiState.isLogged
                        },
                    ) { post ->
                        LaunchedEffect(post.id) {
                            if (settings.markAsReadWhileScrolling && !post.read) {
                                model.reduce(PostListMviModel.Intent.MarkAsRead(post.id))
                            }
                        }

                        @Composable
                        fun List<ActionOnSwipe>.toSwipeActions(canEdit: Boolean): List<SwipeAction> = mapNotNull {
                            when (it) {
                                ActionOnSwipe.UpVote ->
                                    SwipeAction(
                                        swipeContent = {
                                            Icon(
                                                modifier = VoteAction.UpVote.toModifier(),
                                                imageVector = VoteAction.UpVote.toIcon(),
                                                contentDescription = stringResource(CoreRes.string.action_upvote),
                                                tint = Color.White,
                                            )
                                        },
                                        backgroundColor = upVoteColor ?: defaultUpvoteColor,
                                        onTriggered = {
                                            model.reduce(
                                                PostListMviModel.Intent.UpVotePost(
                                                    post.id,
                                                ),
                                            )
                                        },
                                    )

                                ActionOnSwipe.DownVote ->
                                    SwipeAction(
                                        swipeContent = {
                                            Icon(
                                                modifier = VoteAction.DownVote.toModifier(),
                                                imageVector = VoteAction.DownVote.toIcon(),
                                                contentDescription = stringResource(CoreRes.string.action_downvote),
                                                tint = Color.White,
                                            )
                                        },
                                        backgroundColor =
                                        downVoteColor
                                            ?: defaultDownVoteColor,
                                        onTriggered = {
                                            model.reduce(
                                                PostListMviModel.Intent.DownVotePost(
                                                    post.id,
                                                ),
                                            )
                                        },
                                    ).takeIf { uiState.downVoteEnabled }

                                ActionOnSwipe.Reply ->
                                    SwipeAction(
                                        swipeContent = {
                                            Icon(
                                                imageVector = vectorResource(CoreRes.drawable.reply),
                                                contentDescription = stringResource(CoreRes.string.action_reply),
                                                tint = Color.White,
                                            )
                                        },
                                        backgroundColor = replyColor ?: defaultReplyColor,
                                        onTriggered = {
                                            mainRouter.openReply(originalPost = post)
                                        },
                                    )

                                ActionOnSwipe.Save ->
                                    SwipeAction(
                                        swipeContent = {
                                            Icon(
                                                imageVector = vectorResource(CoreRes.drawable.bookmark),
                                                contentDescription = stringResource(
                                                    CoreRes.string.action_add_to_bookmarks,
                                                ),
                                                tint = Color.White,
                                            )
                                        },
                                        backgroundColor = saveColor ?: defaultSaveColor,
                                        onTriggered = {
                                            model.reduce(
                                                PostListMviModel.Intent.SavePost(
                                                    post.id,
                                                ),
                                            )
                                        },
                                    )

                                ActionOnSwipe.Edit ->
                                    SwipeAction(
                                        swipeContent = {
                                            Icon(
                                                imageVector = vectorResource(CoreRes.drawable.edit),
                                                contentDescription = stringResource(CoreRes.string.post_action_edit),
                                                tint = Color.White,
                                            )
                                        },
                                        backgroundColor = MaterialTheme.colorScheme.tertiary,
                                        onTriggered = {
                                            mainRouter.openCreatePost(editedPost = post)
                                        },
                                    ).takeIf { canEdit }

                                else -> null
                            }
                        }

                        SwipeActionCard(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.swipeActionsEnabled,
                            onGestureBegin = {
                                model.reduce(PostListMviModel.Intent.HapticIndication)
                            },
                            swipeToStartActions =
                            uiState.actionsOnSwipeToStartPosts.toSwipeActions(
                                canEdit = post.creator?.id == uiState.currentUserId,
                            ),
                            swipeToEndActions =
                            uiState.actionsOnSwipeToEndPosts.toSwipeActions(
                                canEdit = post.creator?.id == uiState.currentUserId,
                            ),
                            content = {
                                PostCard(
                                    post = post,
                                    postLayout = uiState.postLayout,
                                    limitBodyHeight = true,
                                    isCurrentUser = post.creator?.id == uiState.currentUserId,
                                    showBot = true,
                                    fullHeightImage = uiState.fullHeightImages,
                                    fullWidthImage = uiState.fullWidthImages,
                                    voteFormat = uiState.voteFormat,
                                    autoLoadImages = uiState.autoLoadImages,
                                    preferNicknames = uiState.preferNicknames,
                                    showScores = uiState.showScores,
                                    actionButtonsActive = uiState.isLogged,
                                    blurNsfw = uiState.blurNsfw,
                                    fadeRead = uiState.fadeReadPosts,
                                    showUnreadComments = uiState.showUnreadComments,
                                    downVoteEnabled = uiState.downVoteEnabled,
                                    botTagColor = uiState.botTagColor,
                                    meTagColor = uiState.meTagColor,
                                    onClick = {
                                        model.reduce(PostListMviModel.Intent.WillOpenDetail(post.id))
                                    },
                                    onDoubleClick =
                                    {
                                        model.reduce(
                                            PostListMviModel.Intent.UpVotePost(post.id),
                                        )
                                    }.takeIf { uiState.doubleTapActionEnabled && uiState.isLogged },
                                    onOpenCommunity = { community, instance ->
                                        mainRouter.openCommunityDetail(
                                            community = community,
                                            otherInstance = instance,
                                        )
                                    },
                                    onOpenCreator = { user, instance ->
                                        mainRouter.openUserDetail(
                                            user = user,
                                            otherInstance = instance,
                                        )
                                    },
                                    onUpVote = {
                                        if (uiState.isLogged) {
                                            model.reduce(
                                                PostListMviModel.Intent.UpVotePost(post.id),
                                            )
                                        }
                                    },
                                    onDownVote = {
                                        if (uiState.isLogged) {
                                            model.reduce(
                                                PostListMviModel.Intent.DownVotePost(
                                                    post.id,
                                                ),
                                            )
                                        }
                                    },
                                    onSave = {
                                        if (uiState.isLogged) {
                                            model.reduce(PostListMviModel.Intent.SavePost(post.id))
                                        }
                                    },
                                    onReply = {
                                        if (uiState.isLogged) {
                                            model.reduce(
                                                PostListMviModel.Intent.WillOpenDetail(post.id),
                                            )
                                        }
                                    },
                                    onOpenImage = { url ->
                                        model.reduce(PostListMviModel.Intent.MarkAsRead(post.id))
                                        mainRouter.openImage(
                                            url = url,
                                            source = post.community?.readableHandle.orEmpty(),
                                        )
                                    },
                                    onOpenVideo = { url ->
                                        mainRouter.openImage(
                                            url = url,
                                            isVideo = true,
                                            source = post.community?.readableHandle.orEmpty(),
                                        )
                                    },
                                    options =
                                    buildList {
                                        this +=
                                            Option(
                                                OptionId.Share,
                                                stringResource(CoreRes.string.post_action_share),
                                            )
                                        this +=
                                            Option(
                                                OptionId.Copy,
                                                stringResource(CoreRes.string.action_copy_clipboard),
                                            )
                                        if (uiState.isLogged) {
                                            this +=
                                                Option(
                                                    OptionId.ToggleRead,
                                                    stringResource(CoreRes.string.action_toggle_read),
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Hide,
                                                    stringResource(CoreRes.string.post_action_hide),
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Block,
                                                    stringResource(CoreRes.string.community_detail_block),
                                                )
                                        }
                                        this +=
                                            Option(
                                                OptionId.SeeRaw,
                                                stringResource(CoreRes.string.post_action_see_raw),
                                            )
                                        if (uiState.isLogged) {
                                            this +=
                                                Option(
                                                    OptionId.CrossPost,
                                                    stringResource(CoreRes.string.post_action_cross_post),
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Report,
                                                    stringResource(CoreRes.string.post_action_report),
                                                )
                                        }
                                        if (post.creator?.id == uiState.currentUserId) {
                                            this +=
                                                Option(
                                                    OptionId.Edit,
                                                    stringResource(CoreRes.string.post_action_edit),
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Delete,
                                                    stringResource(CoreRes.string.comment_action_delete),
                                                )
                                        }
                                    },
                                    onSelectOption = { optionId ->
                                        when (optionId) {
                                            OptionId.Delete -> {
                                                itemIdToDelete = post.id
                                            }

                                            OptionId.Edit -> {
                                                mainRouter.openCreatePost(editedPost = post)
                                            }

                                            OptionId.Report -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.ReportPost.toInt(),
                                                    contentId = post.id,
                                                )
                                            }

                                            OptionId.CrossPost -> {
                                                mainRouter.openCreatePost(
                                                    crossPost = post,
                                                    forceCommunitySelection = true,
                                                )
                                            }

                                            OptionId.SeeRaw -> {
                                                rawContent = post
                                            }

                                            OptionId.Hide ->
                                                model.reduce(
                                                    PostListMviModel.Intent.Hide(post.id),
                                                )

                                            OptionId.Share -> {
                                                val urls =
                                                    listOfNotNull(
                                                        post.originalUrl,
                                                        "https://${uiState.instance}/post/${post.id}",
                                                    ).distinct()
                                                if (urls.size == 1) {
                                                    model.reduce(
                                                        PostListMviModel.Intent.Share(urls.first()),
                                                    )
                                                } else {
                                                    shareBottomSheetUrls = urls
                                                }
                                            }

                                            OptionId.Block -> {
                                                blockBottomSheetItems =
                                                    buildList {
                                                        val userName =
                                                            post.creator?.readableName(
                                                                uiState.preferNicknames,
                                                            )
                                                        val userId = post.creator?.id
                                                        val communityName =
                                                            post.community?.readableName(
                                                                uiState.preferNicknames,
                                                            )
                                                        val communityId = post.community?.id
                                                        val instanceName = post.community?.host
                                                        val instanceId =
                                                            post.community?.instanceId
                                                        val userInstanceName =
                                                            post.creator?.host
                                                        val userInstanceId =
                                                            post.creator?.instanceId
                                                        if (userName != null && userId != null) {
                                                            this +=
                                                                Triple(
                                                                    first = BlockActionType.User,
                                                                    second = userId,
                                                                    third = userName,
                                                                )
                                                        }
                                                        if (communityName != null && communityId != null) {
                                                            this +=
                                                                Triple(
                                                                    first = BlockActionType.Community,
                                                                    second = communityId,
                                                                    third = communityName,
                                                                )
                                                        }
                                                        if (instanceName != null && instanceId != null) {
                                                            this +=
                                                                Triple(
                                                                    first = BlockActionType.Instance,
                                                                    second = instanceId,
                                                                    third = instanceName,
                                                                )
                                                        }
                                                        if (userInstanceName != null &&
                                                            userInstanceId != null &&
                                                            userInstanceName != instanceName
                                                        ) {
                                                            this +=
                                                                Triple(
                                                                    first = BlockActionType.Instance,
                                                                    second = userInstanceId,
                                                                    third = userInstanceName,
                                                                )
                                                        }
                                                    }
                                            }

                                            OptionId.Copy -> {
                                                val texts =
                                                    listOfNotNull(
                                                        post.title.takeIf { it.isNotBlank() },
                                                        post.text.takeIf { it.isNotBlank() },
                                                    ).distinct()
                                                if (texts.size == 1) {
                                                    scope.launch {
                                                        clipboardHelper.setText(texts.first())
                                                    }
                                                } else {
                                                    copyPostBottomSheet = post
                                                }
                                            }

                                            OptionId.ToggleRead -> {
                                                model.reduce(
                                                    PostListMviModel.Intent.ToggleRead(post.id),
                                                )
                                            }

                                            else -> Unit
                                        }
                                    },
                                )
                            },
                        )
                        if (uiState.postLayout != PostLayout.Card) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.interItem))
                        } else {
                            Spacer(modifier = Modifier.height(Spacing.interItem))
                        }
                    }
                    item {
                        if (!uiState.initial && !uiState.loading && !uiState.refreshing && uiState.canFetchMore) {
                            if (settings.infiniteScrollEnabled) {
                                model.reduce(PostListMviModel.Intent.LoadNextPage)
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Button(
                                        onClick = {
                                            model.reduce(PostListMviModel.Intent.LoadNextPage)
                                        },
                                    ) {
                                        Text(
                                            text = stringResource(CoreRes.string.post_list_load_more_posts),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            }
                        }
                        if (uiState.loading && !uiState.refreshing) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(Spacing.xs),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(25.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                    if (uiState.posts.isEmpty() && !uiState.initial && !uiState.loading) {
                        item {
                            Text(
                                modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                                textAlign = TextAlign.Center,
                                text = stringResource(CoreRes.string.message_empty_list),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(Spacing.xxxl))
                    }
                }
            }
        } else if (!uiState.initial) {
            Column(
                modifier = Modifier.padding(padding),
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Text(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.xs),
                    textAlign = TextAlign.Center,
                    text = stringResource(CoreRes.string.message_generic_error),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Button(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = {
                        model.reduce(PostListMviModel.Intent.Refresh(hardReset = true))
                    },
                ) {
                    Text(stringResource(CoreRes.string.button_retry))
                }
            }
        }
    }

    if (rawContent != null) {
        when (val content = rawContent) {
            is PostModel -> {
                RawContentDialog(
                    title = content.title,
                    publishDate = content.publishDate,
                    updateDate = content.updateDate,
                    url = content.url,
                    text = content.text,
                    upVotes = content.upvotes,
                    downVotes = content.downvotes,
                    isLogged = uiState.isLogged,
                    onDismiss = {
                        rawContent = null
                    },
                    onQuote = { quotation ->
                        rawContent = null
                        if (quotation != null) {
                            mainRouter.openReply(
                                originalPost = content,
                                initialText =
                                buildString {
                                    append("> ")
                                    append(quotation)
                                    append("\n\n")
                                },
                            )
                        }
                    },
                )
            }
        }
    }

    itemIdToDelete?.also { itemId ->
        AlertDialog(
            onDismissRequest = {
                itemIdToDelete = null
            },
            dismissButton = {
                Button(
                    onClick = {
                        itemIdToDelete = null
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        model.reduce(PostListMviModel.Intent.DeletePost(itemId))
                        itemIdToDelete = null
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_are_you_sure))
            },
        )
    }

    if (listingTypeBottomSheetOpened) {
        val values =
            buildList {
                if (uiState.isLogged) {
                    this += ListingType.Subscribed
                }
                this += ListingType.All
                this += ListingType.Local
            }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label = value.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = value.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                listingTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(PostListMviModel.Intent.ChangeFeedType(value = values[index]))
                }
            },
        )
    }

    shareBottomSheetUrls?.also { values ->
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.post_action_share),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value)
            },
            onSelect = { index ->
                shareBottomSheetUrls = null
                if (index != null) {
                    model.reduce(PostListMviModel.Intent.Share(url = values[index]))
                }
            },
        )
    }

    blockBottomSheetItems?.also { values ->
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.community_detail_block),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label =
                    buildString {
                        append(value.first.toReadableName())
                        val additionalText = value.third
                        if (!additionalText.isNullOrEmpty()) {
                            append("\n")
                            append("(")
                            append(additionalText)
                            append(")")
                        }
                    },
                )
            },
            onSelect = { index ->
                blockBottomSheetItems = null
                if (index != null) {
                    val value = values[index]
                    val intent =
                        when (value.first) {
                            BlockActionType.Community ->
                                PostListMviModel.Intent.BlockActionSelected(
                                    communityId = value.second,
                                )

                            BlockActionType.Instance ->
                                PostListMviModel.Intent.BlockActionSelected(
                                    instanceId = value.second,
                                )

                            BlockActionType.User ->
                                PostListMviModel.Intent.BlockActionSelected(
                                    userId = value.second,
                                )
                        }
                    model.reduce(intent)
                }
            },
        )
    }

    if (sortBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypes,
            expandTop = true,
            onSelect = { value ->
                sortBottomSheetOpened = false
                if (value != null) {
                    model.reduce(PostListMviModel.Intent.ChangeSortType(value = value))
                }
            },
        )
    }

    copyPostBottomSheet?.also { post ->
        val titleCanBeCopied = post.title.isNotBlank()
        val textCanBeCopied = post.text.isNotBlank()
        val texts = mutableListOf<String>()
        val values = mutableListOf<CustomModalBottomSheetItem>()
        if (titleCanBeCopied) {
            texts += post.title
            values += CustomModalBottomSheetItem(label = stringResource(CoreRes.string.copy_title))
        }
        if (textCanBeCopied) {
            texts += post.text
            values += CustomModalBottomSheetItem(label = stringResource(CoreRes.string.copy_text))
            if (titleCanBeCopied) {
                texts +=
                    buildString {
                        append(post.title)
                        append("\n")
                        append(post.text)
                    }
                values += CustomModalBottomSheetItem(label = stringResource(CoreRes.string.copy_both))
            }
        }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.action_copy_clipboard),
            items = values,
            onSelect = { index ->
                copyPostBottomSheet = null
                if (index != null) {
                    scope.launch {
                        clipboardHelper.setText(texts[index])
                    }
                }
            },
        )
    }

    if (selectInstanceBottomSheetOpened) {
        SelectInstanceBottomSheet(
            state = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            onSelect = { instance ->
                selectInstanceBottomSheetOpened = false
                if (instance != null) {
                    notificationCenter.send(NotificationCenterEvent.InstanceSelected(instance))
                }
            },
        )
    }
}
