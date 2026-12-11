package com.livefast.eattrash.raccoonforlemmy.unit.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeActionCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommentCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.UserItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_search_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_listing_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.uniqueIdentifier
import com.livefast.eattrash.raccoonforlemmy.unit.explore.components.ExploreTopBar
import com.livefast.eattrash.raccoonforlemmy.unit.explore.di.ExploreMviModelParams
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    otherInstance: String = "",
    model: ExploreMviModel = getViewModel<ExploreViewModel>(ExploreMviModelParams(otherInstance)),
    lazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val drawerCoordinator = rememberDrawerCoordinator()
    val focusManager = LocalFocusManager.current
    val keyboardScrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    focusManager.clearFocus()
                    return Offset.Zero
                }
            }
        }
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val themeRepository = rememberThemeRepository()
    val upVoteColor by themeRepository.upVoteColor.collectAsState()
    val downVoteColor by themeRepository.downVoteColor.collectAsState()
    val replyColor by themeRepository.replyColor.collectAsState()
    val saveColor by themeRepository.saveColor.collectAsState()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val defaultReplyColor = MaterialTheme.colorScheme.secondary
    val defaultSaveColor = MaterialTheme.colorScheme.secondaryContainer
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    val mainRouter = rememberMainRouter()
    val connection = navigationCoordinator.getBottomBarScrollConnection()
    val scope = rememberCoroutineScope()
    val isOnOtherInstance = remember { otherInstance.isNotEmpty() }
    val otherInstanceName = remember { otherInstance }
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val searchFocusRequester = remember { FocusRequester() }
    var listingTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var resultTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var sortBottomSheetOpened by remember { mutableStateOf(false) }

    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.onDoubleTabSelection
            .onEach { section ->
                runCatching {
                    if (section == TabNavigationSection.Explore) {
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
            .onEach {
                when (it) {
                    ExploreMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            navigationCoordinator.showBottomBar()
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    ExploreMviModel.Effect.OperationFailure -> {
                        snackbarHostState.showSnackbar(errorMessage)
                    }

                    ExploreMviModel.Effect.OpenSearch -> {
                        searchFocusRequester.requestFocus()
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            ExploreTopBar(
                topAppBarState = topAppBarState,
                scrollBehavior = scrollBehavior,
                listingType = uiState.listingType,
                sortType = uiState.sortType,
                resultType = uiState.resultType,
                otherInstance = otherInstanceName,
                onSelectListingType = {
                    focusManager.clearFocus()
                    listingTypeBottomSheetOpened = true
                },
                onSelectSortType = {
                    focusManager.clearFocus()
                    sortBottomSheetOpened = true
                },
                onSelectResultTypeType = {
                    resultTypeBottomSheetOpened = true
                },
                onTapHamburger = {
                    scope.launch {
                        drawerCoordinator.toggleDrawer()
                    }
                },
                onBack = {
                    navigationCoordinator.pop()
                },
            )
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
        Column(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            SearchField(
                modifier =
                Modifier
                    .focusRequester(searchFocusRequester)
                    .padding(
                        horizontal = Spacing.s,
                        vertical = Spacing.s,
                    ).fillMaxWidth(),
                hint = stringResource(CoreRes.string.explore_search_placeholder),
                value = uiState.searchText,
                onValueChange = { value ->
                    model.reduce(ExploreMviModel.Intent.SetSearch(value))
                },
                onClear = {
                    model.reduce(ExploreMviModel.Intent.SetSearch(""))
                },
            )

            PullToRefreshBox(
                modifier =
                Modifier
                    .padding(top = Spacing.xs)
                    .then(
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
                    ).nestedScroll(keyboardScrollConnection),
                isRefreshing = uiState.refreshing,
                onRefresh = { model.reduce(ExploreMviModel.Intent.Refresh) },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = lazyListState,
                ) {
                    if (uiState.results.isEmpty() && uiState.initial) {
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
                    items(uiState.results, key = { it.uniqueIdentifier }) { result ->
                        when (result) {
                            is SearchResult.Community -> {
                                CommunityItem(
                                    modifier =
                                    Modifier.fillMaxWidth().onClick(
                                        onClick = {
                                            mainRouter.openCommunityDetail(
                                                community = result.model,
                                                otherInstance = otherInstanceName,
                                            )
                                        },
                                    ),
                                    community = result.model,
                                    autoLoadImages = uiState.autoLoadImages,
                                    preferNicknames = uiState.preferNicknames,
                                    showSubscribeButton = !isOnOtherInstance,
                                    onSubscribe = {
                                        model.reduce(
                                            ExploreMviModel.Intent.ToggleSubscription(
                                                result.model.id,
                                            ),
                                        )
                                    },
                                    highlightText = uiState.searchText,
                                )
                            }

                            is SearchResult.Post -> {
                                @Composable
                                fun List<ActionOnSwipe>.toSwipeActions(): List<SwipeAction> = mapNotNull {
                                    when (it) {
                                        ActionOnSwipe.UpVote ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        modifier =
                                                        Modifier.then(
                                                            VoteAction.UpVote.toModifier(),
                                                        ),
                                                        imageVector = VoteAction.UpVote.toIcon(),
                                                        contentDescription = stringResource(
                                                            CoreRes.string.action_upvote,
                                                        ),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                upVoteColor
                                                    ?: defaultUpvoteColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.UpVotePost(
                                                            result.model.id,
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
                                                        contentDescription = stringResource(
                                                            CoreRes.string.action_downvote,
                                                        ),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                downVoteColor
                                                    ?: defaultDownVoteColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.DownVotePost(
                                                            result.model.id,
                                                        ),
                                                    )
                                                },
                                            ).takeIf { uiState.downVoteEnabled }

                                        ActionOnSwipe.Reply ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        imageVector = vectorResource(CoreRes.drawable.reply),
                                                        contentDescription = stringResource(
                                                            CoreRes.string.action_reply,
                                                        ),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                replyColor
                                                    ?: defaultReplyColor,
                                                onTriggered = {
                                                    mainRouter.openReply(
                                                        originalPost = result.model,
                                                    )
                                                },
                                            )

                                        ActionOnSwipe.Save ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        imageVector = vectorResource(CoreRes.drawable.bookmark),
                                                        contentDescription =
                                                        stringResource(CoreRes.string.action_add_to_bookmarks),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                saveColor
                                                    ?: defaultSaveColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.SavePost(
                                                            id = result.model.id,
                                                        ),
                                                    )
                                                },
                                            )

                                        else -> null
                                    }
                                }

                                SwipeActionCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = uiState.swipeActionsEnabled && !isOnOtherInstance,
                                    onGestureBegin = {
                                        model.reduce(ExploreMviModel.Intent.HapticIndication)
                                    },
                                    swipeToStartActions = uiState.actionsOnSwipeToStartPosts.toSwipeActions(),
                                    swipeToEndActions =
                                    if (uiState.isLogged) {
                                        uiState.actionsOnSwipeToEndPosts.toSwipeActions()
                                    } else {
                                        emptyList()
                                    },
                                    content = {
                                        PostCard(
                                            post = result.model,
                                            postLayout = uiState.postLayout,
                                            limitBodyHeight = true,
                                            showBot = true,
                                            isCurrentUser = result.model.creator?.id == uiState.currentUserId,
                                            fullHeightImage = uiState.fullHeightImages,
                                            fullWidthImage = uiState.fullWidthImages,
                                            voteFormat = uiState.voteFormat,
                                            autoLoadImages = uiState.autoLoadImages,
                                            preferNicknames = uiState.preferNicknames,
                                            showScores = uiState.showScores,
                                            blurNsfw = uiState.blurNsfw,
                                            actionButtonsActive = uiState.isLogged,
                                            downVoteEnabled = uiState.downVoteEnabled,
                                            highlightText = uiState.searchText,
                                            botTagColor = uiState.botTagColor,
                                            meTagColor = uiState.meTagColor,
                                            onClick = {
                                                mainRouter.openPostDetail(
                                                    post = result.model,
                                                    otherInstance = otherInstanceName,
                                                )
                                            },
                                            onDoubleClick =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.UpVotePost(
                                                        id = result.model.id,
                                                        feedback = true,
                                                    ),
                                                )
                                            }.takeIf {
                                                uiState.downVoteEnabled &&
                                                    uiState.isLogged &&
                                                    !isOnOtherInstance
                                            },
                                            onOpenCommunity = { community, instance ->
                                                mainRouter.openCommunityDetail(
                                                    community = community,
                                                    otherInstance =
                                                    instance.takeIf {
                                                        it.isNotEmpty()
                                                    } ?: otherInstanceName,
                                                )
                                            },
                                            onOpenCreator = { user, instance ->
                                                mainRouter.openUserDetail(
                                                    user = user,
                                                    otherInstance =
                                                    instance.takeIf {
                                                        it.isNotEmpty()
                                                    } ?: otherInstanceName,
                                                )
                                            },
                                            onUpVote =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.UpVotePost(result.model.id),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onDownVote =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.DownVotePost(
                                                        result.model.id,
                                                    ),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onSave =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.SavePost(result.model.id),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onOpenImage = { url ->
                                                mainRouter.openImage(
                                                    url = url,
                                                    source =
                                                    result.model.community
                                                        ?.readableHandle
                                                        .orEmpty(),
                                                )
                                            },
                                            onOpenVideo = { url ->
                                                mainRouter.openImage(
                                                    url = url,
                                                    isVideo = true,
                                                    source =
                                                    result.model.community
                                                        ?.readableHandle
                                                        .orEmpty(),
                                                )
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

                            is SearchResult.Comment -> {
                                @Composable
                                fun List<ActionOnSwipe>.toSwipeActions(): List<SwipeAction> = mapNotNull {
                                    when (it) {
                                        ActionOnSwipe.UpVote ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        modifier = VoteAction.UpVote.toModifier(),
                                                        imageVector = VoteAction.UpVote.toIcon(),
                                                        contentDescription = stringResource(
                                                            CoreRes.string.action_upvote,
                                                        ),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                upVoteColor
                                                    ?: defaultUpvoteColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.UpVoteComment(
                                                            result.model.id,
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
                                                        contentDescription =
                                                        stringResource(CoreRes.string.action_downvote),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                downVoteColor
                                                    ?: defaultDownVoteColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.DownVoteComment(
                                                            result.model.id,
                                                        ),
                                                    )
                                                },
                                            ).takeIf { uiState.downVoteEnabled }

                                        ActionOnSwipe.Reply ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        imageVector = vectorResource(CoreRes.drawable.reply),
                                                        contentDescription = stringResource(
                                                            CoreRes.string.action_reply,
                                                        ),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                replyColor
                                                    ?: defaultReplyColor,
                                                onTriggered = {
                                                    mainRouter.openPostDetail(
                                                        post = PostModel(id = result.model.postId),
                                                        highlightCommentId = result.model.id,
                                                        otherInstance = otherInstanceName,
                                                    )
                                                },
                                            )

                                        ActionOnSwipe.Save ->
                                            SwipeAction(
                                                swipeContent = {
                                                    Icon(
                                                        imageVector = vectorResource(CoreRes.drawable.bookmark),
                                                        contentDescription =
                                                        stringResource(CoreRes.string.action_add_to_bookmarks),
                                                        tint = Color.White,
                                                    )
                                                },
                                                backgroundColor =
                                                saveColor
                                                    ?: defaultSaveColor,
                                                onTriggered = {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.SaveComment(
                                                            result.model.id,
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
                                        model.reduce(ExploreMviModel.Intent.HapticIndication)
                                    },
                                    swipeToStartActions = uiState.actionsOnSwipeToStartComments.toSwipeActions(),
                                    swipeToEndActions =
                                    if (uiState.isLogged) {
                                        uiState.actionsOnSwipeToEndComments.toSwipeActions()
                                    } else {
                                        emptyList()
                                    },
                                    content = {
                                        CommentCard(
                                            modifier = Modifier.background(MaterialTheme.colorScheme.background),
                                            comment = result.model,
                                            voteFormat = uiState.voteFormat,
                                            autoLoadImages = uiState.autoLoadImages,
                                            preferNicknames = uiState.preferNicknames,
                                            showScores = uiState.showScores,
                                            showBot = true,
                                            showExpandedIndicator = false,
                                            isCurrentUser = result.model.creator?.id == uiState.currentUserId,
                                            indentAmount = 0,
                                            actionButtonsActive = uiState.isLogged,
                                            downVoteEnabled = uiState.downVoteEnabled,
                                            highlightText = uiState.searchText,
                                            botTagColor = uiState.botTagColor,
                                            meTagColor = uiState.meTagColor,
                                            onClick = {
                                                mainRouter.openPostDetail(
                                                    post = PostModel(id = result.model.postId),
                                                    highlightCommentId = result.model.id,
                                                    otherInstance = otherInstanceName,
                                                )
                                            },
                                            onDoubleClick =
                                            {
                                                if (uiState.isLogged) {
                                                    model.reduce(
                                                        ExploreMviModel.Intent.UpVoteComment(
                                                            id = result.model.id,
                                                            feedback = true,
                                                        ),
                                                    )
                                                }
                                            }.takeIf { uiState.doubleTapActionEnabled },
                                            onUpVote =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.UpVoteComment(
                                                        id = result.model.id,
                                                    ),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onDownVote =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.DownVoteComment(
                                                        id = result.model.id,
                                                    ),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onSave =
                                            {
                                                model.reduce(
                                                    ExploreMviModel.Intent.SaveComment(
                                                        id = result.model.id,
                                                    ),
                                                )
                                            }.takeIf { uiState.isLogged },
                                            onOpenCommunity = { community, instance ->
                                                mainRouter.openCommunityDetail(
                                                    community = community,
                                                    otherInstance =
                                                    instance.takeIf {
                                                        it.isNotEmpty()
                                                    } ?: otherInstanceName,
                                                )
                                            },
                                            onOpenCreator = { user, instance ->
                                                mainRouter.openUserDetail(
                                                    user = user,
                                                    otherInstance =
                                                    instance.takeIf {
                                                        it.isNotEmpty()
                                                    } ?: otherInstanceName,
                                                )
                                            },
                                        )
                                    },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = Spacing.interItem),
                                    thickness = 0.25.dp,
                                )
                            }

                            is SearchResult.User -> {
                                UserItem(
                                    modifier =
                                    Modifier.fillMaxWidth().onClick(
                                        onClick = {
                                            mainRouter.openUserDetail(
                                                user = result.model,
                                                otherInstance = otherInstanceName,
                                            )
                                        },
                                    ),
                                    user = result.model,
                                    preferNicknames = uiState.preferNicknames,
                                    highlightText = uiState.searchText,
                                )
                            }
                        }
                    }
                    item {
                        if (!uiState.initial && !uiState.loading && !uiState.refreshing && uiState.canFetchMore) {
                            model.reduce(ExploreMviModel.Intent.LoadNextPage)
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

                    if (uiState.results.isEmpty() && !uiState.loading) {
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
        }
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
            title = stringResource(CoreRes.string.home_listing_title),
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
                    model.reduce(
                        ExploreMviModel.Intent.ChangeFeedType(value = values[index]),
                    )
                }
            },
        )
    }

    if (resultTypeBottomSheetOpened) {
        val values =
            listOf(
                SearchResultType.Posts,
                SearchResultType.Communities,
                SearchResultType.Comments,
                SearchResultType.Users,
                SearchResultType.Urls,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.explore_result_type_title),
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
                resultTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(ExploreMviModel.Intent.ChangeSearchResultType(value = values[index]))
                }
            },
        )
    }

    if (sortBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypes,
            expandTop = uiState.resultType != SearchResultType.Comments,
            onSelect = { value ->
                sortBottomSheetOpened = false
                if (value != null) {
                    model.reduce(ExploreMviModel.Intent.ChangeSortType(value = value))
                }
            },
        )
    }
}
