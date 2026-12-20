package com.livefast.eattrash.raccoonforlemmy.unit.multicommunity.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeActionCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.ScrolledPastItemsEffect
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.toLazyListKey
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FabAction
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_clear_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_copy_clipboard
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_toggle_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.clear_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_block
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_both
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_text
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_hide
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_report
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_list_load_more_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.getAdditionalLabel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.ModerateWithReasonAction
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.toInt
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiCommunityScreen(communityId: Long, modifier: Modifier = Modifier) {
    val model: MultiCommunityMviModel =
        assistedMetroViewModel<MultiCommunityViewModel>(
            extras = MultiCommunityViewModel.getExtras(communityId = communityId),
        )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val uiDeps = LocalUiDeps.current
    val navigationCoordinator = uiDeps.navigationCoordinator
    val themeRepository = uiDeps.themeRepository
    val upVoteColor by themeRepository.upVoteColor.collectAsStateWithLifecycle()
    val downVoteColor by themeRepository.downVoteColor.collectAsStateWithLifecycle()
    val replyColor by themeRepository.replyColor.collectAsStateWithLifecycle()
    val saveColor by themeRepository.saveColor.collectAsStateWithLifecycle()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val defaultReplyColor = MaterialTheme.colorScheme.secondary
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    val defaultSaveColor = MaterialTheme.colorScheme.secondaryContainer
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val fabNestedScrollConnection = uiDeps.fabNestedScrollConnection
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val settingsRepository = uiDeps.settingsRepository
    val settings by settingsRepository.currentSettings.collectAsStateWithLifecycle()
    val mainRouter = uiDeps.mainRouter
    val clipboard = LocalClipboard.current
    val clipboardHelper = remember(uiDeps, clipboard) { uiDeps.getClipboardHelper(clipboard) }
    var shareBottomSheetUrls by remember { mutableStateOf<List<String>?>(null) }
    var sortBottomSheetOpened by remember { mutableStateOf(false) }
    var copyPostBottomSheet by remember { mutableStateOf<PostModel?>(null) }

    LaunchedEffect(model) {
        model.effects
            .onEach { effect ->
                when (effect) {
                    MultiCommunityMviModel.Effect.BackToTop -> {
                        safeCallSuspend {
                            lazyListState.scrollToItem(0)
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    is MultiCommunityMviModel.Effect.OpenDetail ->
                        mainRouter.openPostDetail(effect.post)
                }
            }.launchIn(this)
    }

    ScrolledPastItemsEffect(
        lazyListState = lazyListState,
        items = uiState.posts,
        key = { it.toLazyListKey() },
        enabled = settings.markAsReadWhileScrolling,
        onItemScrolledPast = { post -> model.reduce(MultiCommunityMviModel.Intent.MarkAsRead(post.id)) },
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            val sortType = uiState.sortType
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                title = {
                    Text(
                        text = uiState.community.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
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
                },
                actions = {
                    val additionalLabel = sortType.getAdditionalLabel()
                    if (additionalLabel.isNotEmpty()) {
                        Text(
                            text =
                            buildString {
                                append("(")
                                append(additionalLabel)
                                append(")")
                            },
                        )
                        Spacer(modifier = Modifier.width(Spacing.xs))
                    }
                    if (sortType != null) {
                        IconButton(
                            onClick = {
                                sortBottomSheetOpened = true
                            },
                        ) {
                            Icon(
                                imageVector = sortType.toIcon(),
                                contentDescription = sortType.toReadableName(),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            val backToTopItem =
                FloatingActionButtonMenuItem(
                    icon = vectorResource(CoreRes.drawable.unfold_less),
                    text = stringResource(CoreRes.string.action_back_to_top),
                    onSelected = {
                        scope.launch {
                            safeCallSuspend {
                                lazyListState.scrollToItem(0)
                                topAppBarState.heightOffset = 0f
                                topAppBarState.contentOffset = 0f
                            }
                        }
                    },
                )
            val clearReadItem =
                FloatingActionButtonMenuItem(
                    icon = vectorResource(CoreRes.drawable.clear_all),
                    text = stringResource(CoreRes.string.action_clear_read),
                    onSelected = {
                        model.reduce(MultiCommunityMviModel.Intent.ClearRead)
                        scope.launch {
                            safeCallSuspend {
                                lazyListState.scrollToItem(0)
                                topAppBarState.heightOffset = 0f
                                topAppBarState.contentOffset = 0f
                            }
                        }
                    },
                )
            // multi-communities share the setting of communities
            val fabAction = settings.fabActionCommunity
            val primaryItem =
                when (fabAction) {
                    FabAction.BackToTop -> backToTopItem
                    FabAction.ClearRead -> clearReadItem
                    FabAction.OpenMenu, FabAction.Hidden, FabAction.CreatePost, FabAction.Reply -> null
                }

            AnimatedVisibility(
                visible = isFabVisible && fabAction != FabAction.Hidden,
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
                    items =
                    listOf(
                        backToTopItem,
                        clearReadItem,
                    ),
                    primaryItem = primaryItem,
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
                    if (settings.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ).nestedScroll(fabNestedScrollConnection),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(MultiCommunityMviModel.Intent.Refresh)
            },
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
            ) {
                if (uiState.posts.isEmpty() && uiState.loading) {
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
                    key = { it.toLazyListKey() },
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
                                            MultiCommunityMviModel.Intent.UpVotePost(post.id),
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
                                    backgroundColor = downVoteColor ?: defaultDownVoteColor,
                                    onTriggered = {
                                        model.reduce(
                                            MultiCommunityMviModel.Intent.DownVotePost(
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
                                            contentDescription = stringResource(CoreRes.string.action_add_to_bookmarks),
                                            tint = Color.White,
                                        )
                                    },
                                    backgroundColor = saveColor ?: defaultSaveColor,
                                    onTriggered = {
                                        model.reduce(
                                            MultiCommunityMviModel.Intent.SavePost(
                                                id = post.id,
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
                            model.reduce(MultiCommunityMviModel.Intent.HapticIndication)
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
                                showScores = uiState.showScores,
                                blurNsfw = uiState.blurNsfw,
                                fadeRead = uiState.fadeReadPosts,
                                showUnreadComments = uiState.showUnreadComments,
                                downVoteEnabled = uiState.downVoteEnabled,
                                botTagColor = uiState.botTagColor,
                                meTagColor = uiState.meTagColor,
                                onClick = {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.WillOpenDetail(post.id),
                                    )
                                },
                                onDoubleClick =
                                {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.UpVotePost(
                                            id = post.id,
                                            feedback = true,
                                        ),
                                    )
                                }.takeIf { uiState.swipeActionsEnabled },
                                onOpenCommunity = { community, instance ->
                                    mainRouter.openCommunityDetail(community, instance)
                                },
                                onOpenCreator = { user, instance ->
                                    mainRouter.openUserDetail(user, instance)
                                },
                                onUpVote = {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.UpVotePost(id = post.id),
                                    )
                                },
                                onDownVote = {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.DownVotePost(id = post.id),
                                    )
                                },
                                onSave = {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.SavePost(id = post.id),
                                    )
                                },
                                onReply = {
                                    model.reduce(
                                        MultiCommunityMviModel.Intent.WillOpenDetail(post.id),
                                    )
                                },
                                onOpenImage = { url ->
                                    model.reduce(MultiCommunityMviModel.Intent.MarkAsRead(post.id))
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
                                    if (uiState.currentUserId != null) {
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
                                                OptionId.Report,
                                                stringResource(CoreRes.string.post_action_report),
                                            )
                                    }
                                },
                                onSelectOption = { optionId ->
                                    when (optionId) {
                                        OptionId.Report -> {
                                            mainRouter.openModerateWithReason(
                                                actionId = ModerateWithReasonAction.ReportPost.toInt(),
                                                contentId = post.id,
                                            )
                                        }

                                        OptionId.Hide ->
                                            model.reduce(
                                                MultiCommunityMviModel.Intent.Hide(
                                                    post.id,
                                                ),
                                            )

                                        OptionId.ToggleRead -> {
                                            model.reduce(
                                                MultiCommunityMviModel.Intent.ToggleRead(post.id),
                                            )
                                        }

                                        OptionId.Share -> {
                                            val urls =
                                                listOfNotNull(
                                                    post.originalUrl,
                                                    "https://${uiState.instance}/post/${post.id}",
                                                ).distinct()
                                            if (urls.size == 1) {
                                                model.reduce(
                                                    MultiCommunityMviModel.Intent.Share(
                                                        urls.first(),
                                                    ),
                                                )
                                            } else {
                                                shareBottomSheetUrls = urls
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
                            model.reduce(MultiCommunityMviModel.Intent.LoadNextPage)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Button(
                                    onClick = {
                                        model.reduce(MultiCommunityMviModel.Intent.LoadNextPage)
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

                if (uiState.posts.isEmpty() && !uiState.initial) {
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
                    model.reduce(MultiCommunityMviModel.Intent.Share(url = values[index]))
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
                    model.reduce(MultiCommunityMviModel.Intent.ChangeSortType(value = value))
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
            title = stringResource(CoreRes.string.community_detail_block),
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
}
