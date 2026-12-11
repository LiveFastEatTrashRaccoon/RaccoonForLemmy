package com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeActionCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_mark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_purge
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_unmark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_allow
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_ban
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_lock
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_mark_as_distinguished
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_mark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_remove
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_unlock
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_unmark_as_distinguished
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_unmark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.moderator_zone_action_contents
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_see_raw
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_section_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_section_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_upvotes_downvotes
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_hidden_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.components.ModdedCommentCard
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.components.ModdedCommentPlaceholder
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.di.FilteredContentsMviModelParams
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.ModerateWithReasonAction
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.toInt
import com.livefast.eattrash.raccoonforlemmy.unit.rawcontent.RawContentDialog
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilteredContentsScreen(
    type: Int,
    modifier: Modifier = Modifier,
    model: FilteredContentsMviModel = getViewModel<FilteredContentsViewModel>(FilteredContentsMviModelParams(type)),
    lazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val drawerCoordinator = rememberDrawerCoordinator()
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val mainRouter = rememberMainRouter()
    var rawContent by remember { mutableStateOf<Any?>(null) }
    val themeRepository = rememberThemeRepository()
    val upVoteColor by themeRepository.upVoteColor.collectAsState()
    val downVoteColor by themeRepository.downVoteColor.collectAsState()
    val replyColor by themeRepository.replyColor.collectAsState()
    val saveColor by themeRepository.saveColor.collectAsState()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val defaultReplyColor = MaterialTheme.colorScheme.secondary
    val defaultSaveColor = MaterialTheme.colorScheme.secondaryContainer
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val isTopLevel = !canPopState
    val connection =
        if (isTopLevel) {
            navigationCoordinator.getBottomBarScrollConnection()
        } else {
            null
        }
    val bottomNavigationInset =
        with(LocalDensity.current) {
            WindowInsets.navigationBars.getBottom(this).toDp()
        }
    var likedTypeBottomSheetOpened by remember { mutableStateOf(false) }

    LaunchedEffect(model) {
        model.effects
            .onEach { effect ->
                when (effect) {
                    FilteredContentsMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            navigationCoordinator.showBottomBar()
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    is FilteredContentsMviModel.Effect.OpenDetail ->
                        mainRouter.openPostDetail(
                            post = PostModel(id = effect.postId),
                            highlightCommentId = effect.commentId,
                            isMod = true,
                        )
                }
            }.launchIn(this)
    }
    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.globalMessage
            .onEach { message ->
                snackbarHostState.showSnackbar(
                    message = message,
                )
            }.launchIn(this)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                navigationCoordinator.pop()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerCoordinator.toggleDrawer()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.menu),
                                contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                            )
                        }
                    }
                },
                title = {
                    Column(modifier = Modifier.padding(horizontal = Spacing.s)) {
                        Text(
                            text =
                            when (uiState.contentsType) {
                                FilteredContentsType.Moderated ->
                                    stringResource(CoreRes.string.moderator_zone_action_contents)

                                FilteredContentsType.Votes -> stringResource(CoreRes.string.profile_upvotes_downvotes)

                                FilteredContentsType.Bookmarks ->
                                    stringResource(CoreRes.string.navigation_drawer_title_bookmarks)

                                FilteredContentsType.Hidden -> stringResource(CoreRes.string.settings_hidden_posts)
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (uiState.contentsType == FilteredContentsType.Votes) {
                            val text =
                                when (uiState.liked) {
                                    true -> stringResource(CoreRes.string.action_upvote)
                                    else -> stringResource(CoreRes.string.action_downvote)
                                }
                            Text(
                                modifier =
                                Modifier.onClick(
                                    onClick = {
                                        likedTypeBottomSheetOpened = true
                                    },
                                ),
                                text = text,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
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
                    Modifier.then(
                        if (isTopLevel) {
                            Modifier.padding(
                                bottom = Spacing.xxxl + Spacing.s + bottomNavigationInset,
                            )
                        } else {
                            Modifier
                        },
                    ),
                    items =
                    buildList {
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
                    },
                )
            }
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
    ) { padding ->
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
                model.reduce(FilteredContentsMviModel.Intent.Refresh)
            },
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
            ) {
                item {
                    if (!uiState.isPostOnly) {
                        SectionSelector(
                            modifier = Modifier.padding(vertical = Spacing.s),
                            titles =
                            listOf(
                                stringResource(CoreRes.string.profile_section_posts),
                                stringResource(CoreRes.string.profile_section_comments),
                            ),
                            currentSection =
                            when (uiState.section) {
                                FilteredContentsSection.Comments -> 1
                                else -> 0
                            },
                            onSectionSelected = {
                                val section =
                                    when (it) {
                                        1 -> FilteredContentsSection.Comments
                                        else -> FilteredContentsSection.Posts
                                    }
                                model.reduce(
                                    FilteredContentsMviModel.Intent.ChangeSection(
                                        section,
                                    ),
                                )
                            },
                        )
                    }
                }

                if (uiState.section == FilteredContentsSection.Posts) {
                    if (uiState.posts.isEmpty() && uiState.loading && uiState.initial) {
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
                    items(
                        items = uiState.posts,
                        key = {
                            it.id.toString() + (it.updateDate ?: it.publishDate)
                        },
                    ) { post ->

                        @Composable
                        fun List<ActionOnSwipe>.toSwipeActions(): List<SwipeAction> = mapNotNull {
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
                                                FilteredContentsMviModel.Intent.UpVotePost(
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
                                                FilteredContentsMviModel.Intent.DownVotePost(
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
                                                FilteredContentsMviModel.Intent.SavePost(
                                                    post.id,
                                                ),
                                            )
                                        },
                                    )

                                else -> null
                            }
                        }
                        SwipeActionCard(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.swipeActionsEnabled,
                            onGestureBegin = {
                                model.reduce(FilteredContentsMviModel.Intent.HapticIndication)
                            },
                            swipeToStartActions = uiState.actionsOnSwipeToStartPosts.toSwipeActions(),
                            swipeToEndActions = uiState.actionsOnSwipeToEndPosts.toSwipeActions(),
                            content = {
                                PostCard(
                                    post = post,
                                    postLayout = uiState.postLayout,
                                    limitBodyHeight = true,
                                    showBot = true,
                                    isCurrentUser = post.creator?.id == uiState.currentUserId,
                                    fullHeightImage = uiState.fullHeightImages,
                                    fullWidthImage = uiState.fullWidthImages,
                                    voteFormat = uiState.voteFormat,
                                    autoLoadImages = uiState.autoLoadImages,
                                    preferNicknames = uiState.preferNicknames,
                                    fadeRead = uiState.fadeReadPosts,
                                    showUnreadComments = uiState.showUnreadComments,
                                    downVoteEnabled = uiState.downVoteEnabled,
                                    botTagColor = uiState.botTagColor,
                                    meTagColor = uiState.meTagColor,
                                    onClick = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.WillOpenDetail(
                                                postId = post.id,
                                            ),
                                        )
                                    },
                                    onOpenCommunity = { community, instance ->
                                        mainRouter.openCommunityDetail(
                                            community,
                                            instance,
                                        )
                                    },
                                    onOpenCreator = { user, instance ->
                                        mainRouter.openUserDetail(user, instance)
                                    },
                                    onUpVote = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.UpVotePost(post.id),
                                        )
                                    },
                                    onDownVote = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.DownVotePost(
                                                post.id,
                                            ),
                                        )
                                    },
                                    onSave = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.SavePost(post.id),
                                        )
                                    },
                                    onReply = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.WillOpenDetail(
                                                postId = post.id,
                                            ),
                                        )
                                    },
                                    onOpenImage = { url ->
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
                                                OptionId.SeeRaw,
                                                stringResource(CoreRes.string.post_action_see_raw),
                                            )
                                        if (uiState.contentsType == FilteredContentsType.Moderated) {
                                            this +=
                                                Option(
                                                    OptionId.FeaturePost,
                                                    if (post.featuredCommunity) {
                                                        stringResource(CoreRes.string.mod_action_unmark_as_featured)
                                                    } else {
                                                        stringResource(CoreRes.string.mod_action_mark_as_featured)
                                                    },
                                                )
                                            this +=
                                                Option(
                                                    OptionId.LockPost,
                                                    if (post.locked) {
                                                        stringResource(CoreRes.string.mod_action_unlock)
                                                    } else {
                                                        stringResource(CoreRes.string.mod_action_lock)
                                                    },
                                                )
                                            this +=
                                                Option(
                                                    OptionId.BanUser,
                                                    if (post.creator?.banned == true) {
                                                        stringResource(CoreRes.string.mod_action_allow)
                                                    } else {
                                                        stringResource(CoreRes.string.mod_action_ban)
                                                    },
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Remove,
                                                    stringResource(CoreRes.string.mod_action_remove),
                                                )
                                        }
                                        if (
                                            uiState.isAdmin &&
                                            uiState.contentsType == FilteredContentsType.Moderated
                                        ) {
                                            this +=
                                                Option(
                                                    OptionId.Purge,
                                                    stringResource(CoreRes.string.admin_action_purge),
                                                )
                                            post.creator?.also { creator ->
                                                this +=
                                                    Option(
                                                        OptionId.PurgeCreator,
                                                        buildString {
                                                            append(stringResource(CoreRes.string.admin_action_purge))
                                                            append(" ")
                                                            append(
                                                                creator.readableName(uiState.preferNicknames),
                                                            )
                                                        },
                                                    )
                                            }
                                            this +=
                                                Option(
                                                    OptionId.AdminFeaturePost,
                                                    if (post.featuredLocal) {
                                                        stringResource(CoreRes.string.admin_action_unmark_as_featured)
                                                    } else {
                                                        stringResource(CoreRes.string.admin_action_mark_as_featured)
                                                    },
                                                )
                                        }
                                    },
                                    onSelectOption = { optionId ->
                                        when (optionId) {
                                            OptionId.SeeRaw -> {
                                                rawContent = post
                                            }

                                            OptionId.FeaturePost ->
                                                model.reduce(
                                                    FilteredContentsMviModel.Intent.ModFeaturePost(
                                                        post.id,
                                                    ),
                                                )

                                            OptionId.AdminFeaturePost ->
                                                model.reduce(
                                                    FilteredContentsMviModel.Intent.AdminFeaturePost(
                                                        post.id,
                                                    ),
                                                )

                                            OptionId.LockPost ->
                                                model.reduce(
                                                    FilteredContentsMviModel.Intent.ModLockPost(
                                                        post.id,
                                                    ),
                                                )

                                            OptionId.Remove -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.RemovePost.toInt(),
                                                    contentId = post.id,
                                                )
                                            }

                                            OptionId.BanUser -> {
                                                post.creator?.id?.also { userId ->
                                                    post.community?.id?.also { communityId ->
                                                        mainRouter.openBanUser(
                                                            userId = userId,
                                                            communityId = communityId,
                                                            newValue = post.creator?.banned != true,
                                                            postId = post.id,
                                                        )
                                                    }
                                                }
                                            }

                                            OptionId.Purge -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.PurgePost.toInt(),
                                                    contentId = post.id,
                                                )
                                            }

                                            OptionId.PurgeCreator -> {
                                                post.creator?.id?.also { userId ->
                                                    mainRouter.openModerateWithReason(
                                                        actionId = ModerateWithReasonAction.PurgeUser.toInt(),
                                                        contentId = userId,
                                                    )
                                                }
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
                } else {
                    if (uiState.comments.isEmpty() && uiState.loading && uiState.initial) {
                        items(5) {
                            ModdedCommentPlaceholder(postLayout = uiState.postLayout)
                            if (uiState.postLayout != PostLayout.Card) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.interItem))
                            } else {
                                Spacer(modifier = Modifier.height(Spacing.interItem))
                            }
                        }
                    }
                    if (uiState.comments.isEmpty() && !uiState.initial && !uiState.loading) {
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
                    items(
                        items = uiState.comments,
                        key = { it.id.toString() + (it.updateDate ?: it.publishDate) },
                    ) { comment ->

                        @Composable
                        fun List<ActionOnSwipe>.toSwipeActions(): List<SwipeAction> = mapNotNull {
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
                                                FilteredContentsMviModel.Intent.UpVoteComment(
                                                    comment.id,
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
                                                FilteredContentsMviModel.Intent.DownVoteComment(
                                                    comment.id,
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
                                            mainRouter.openReply(
                                                originalPost = PostModel(comment.postId),
                                                originalComment = comment,
                                            )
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
                                                FilteredContentsMviModel.Intent.SaveComment(
                                                    comment.id,
                                                ),
                                            )
                                        },
                                    )

                                else -> null
                            }
                        }

                        SwipeActionCard(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.swipeActionsEnabled,
                            onGestureBegin = {
                                model.reduce(FilteredContentsMviModel.Intent.HapticIndication)
                            },
                            swipeToStartActions = uiState.actionsOnSwipeToStartComments.toSwipeActions(),
                            swipeToEndActions = uiState.actionsOnSwipeToEndComments.toSwipeActions(),
                            content = {
                                ModdedCommentCard(
                                    comment = comment,
                                    postLayout = uiState.postLayout,
                                    voteFormat = uiState.voteFormat,
                                    autoLoadImages = uiState.autoLoadImages,
                                    preferNicknames = uiState.preferNicknames,
                                    downVoteEnabled = uiState.downVoteEnabled,
                                    isCurrentUser = comment.creator?.id == uiState.currentUserId,
                                    onOpenUser = { user, instance ->
                                        mainRouter.openUserDetail(user, instance)
                                    },
                                    onOpen = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.WillOpenDetail(
                                                postId = comment.postId,
                                                commentId = comment.id,
                                            ),
                                        )
                                    },
                                    onUpVote = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.UpVoteComment(
                                                comment.id,
                                            ),
                                        )
                                    },
                                    onDownVote = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.DownVoteComment(
                                                comment.id,
                                            ),
                                        )
                                    },
                                    onSave = {
                                        model.reduce(
                                            FilteredContentsMviModel.Intent.SaveComment(comment.id),
                                        )
                                    },
                                    onReply = {
                                        mainRouter.openReply(
                                            originalPost = PostModel(id = comment.postId),
                                            originalComment = comment,
                                        )
                                    },
                                    options =
                                    buildList {
                                        this +=
                                            Option(
                                                OptionId.SeeRaw,
                                                stringResource(CoreRes.string.post_action_see_raw),
                                            )
                                        if (uiState.contentsType == FilteredContentsType.Moderated) {
                                            this +=
                                                Option(
                                                    OptionId.DistinguishComment,
                                                    if (comment.distinguished) {
                                                        stringResource(
                                                            CoreRes.string.mod_action_unmark_as_distinguished,
                                                        )
                                                    } else {
                                                        stringResource(CoreRes.string.mod_action_mark_as_distinguished)
                                                    },
                                                )
                                            this +=
                                                Option(
                                                    OptionId.BanUser,
                                                    if (comment.creator?.banned == true) {
                                                        stringResource(CoreRes.string.mod_action_allow)
                                                    } else {
                                                        stringResource(CoreRes.string.mod_action_ban)
                                                    },
                                                )
                                            this +=
                                                Option(
                                                    OptionId.Remove,
                                                    stringResource(CoreRes.string.mod_action_remove),
                                                )
                                        }
                                        if (
                                            uiState.isAdmin &&
                                            uiState.contentsType == FilteredContentsType.Moderated
                                        ) {
                                            this +=
                                                Option(
                                                    OptionId.Purge,
                                                    stringResource(CoreRes.string.admin_action_purge),
                                                )
                                            comment.creator?.also { creator ->
                                                this +=
                                                    Option(
                                                        OptionId.PurgeCreator,
                                                        buildString {
                                                            append(stringResource(CoreRes.string.admin_action_purge))
                                                            append(" ")
                                                            append(
                                                                creator.readableName(uiState.preferNicknames),
                                                            )
                                                        },
                                                    )
                                            }
                                        }
                                    },
                                    onSelectOption = { optionId ->
                                        when (optionId) {
                                            OptionId.Remove -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.RemoveComment.toInt(),
                                                    contentId = comment.id,
                                                )
                                            }

                                            OptionId.SeeRaw -> {
                                                rawContent = comment
                                            }

                                            OptionId.DistinguishComment ->
                                                model.reduce(
                                                    FilteredContentsMviModel.Intent.ModDistinguishComment(
                                                        comment.id,
                                                    ),
                                                )

                                            OptionId.BanUser -> {
                                                comment.creator?.id?.also { userId ->
                                                    comment.community?.id?.also { communityId ->
                                                        mainRouter.openBanUser(
                                                            userId = userId,
                                                            communityId = communityId,
                                                            newValue = comment.creator?.banned != true,
                                                            commentId = comment.id,
                                                        )
                                                    }
                                                }
                                            }

                                            OptionId.Purge -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.PurgeComment.toInt(),
                                                    contentId = comment.id,
                                                )
                                            }

                                            OptionId.PurgeCreator -> {
                                                comment.creator?.id?.also { userId ->
                                                    mainRouter.openModerateWithReason(
                                                        actionId = ModerateWithReasonAction.PurgeUser.toInt(),
                                                        contentId = userId,
                                                    )
                                                }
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
                }

                item {
                    if (!uiState.initial && !uiState.loading && !uiState.refreshing && uiState.canFetchMore) {
                        model.reduce(FilteredContentsMviModel.Intent.LoadNextPage)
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
                item {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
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
                    url = content.originalUrl,
                    text = content.text,
                    upVotes = content.upvotes,
                    downVotes = content.downvotes,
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

            is CommentModel -> {
                RawContentDialog(
                    publishDate = content.publishDate,
                    updateDate = content.updateDate,
                    text = content.text,
                    upVotes = content.upvotes,
                    downVotes = content.downvotes,
                    onDismiss = {
                        rawContent = null
                    },
                    onQuote = { quotation ->
                        rawContent = null
                        if (quotation != null) {
                            mainRouter.openReply(
                                originalPost = PostModel(id = content.postId),
                                originalComment = content,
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

    if (likedTypeBottomSheetOpened) {
        val values =
            listOf(
                stringResource(CoreRes.string.action_upvote),
                stringResource(CoreRes.string.action_downvote),
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value)
            },
            onSelect = { index ->
                likedTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(FilteredContentsMviModel.Intent.ChangedLikedType(value = index == 0))
                }
            },
        )
    }
}
