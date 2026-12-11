package com.livefast.eattrash.raccoonforlemmy.unit.communitydetail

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SwipeActionCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.IndicatorCallout
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCard
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SelectLanguageDialog
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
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
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_exit_search
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_option_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_restore
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_search_in_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_toggle_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.add
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_mark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_purge
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_unmark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.beta
import com.livefast.eattrash.raccoonforlemmy.core.resources.block_action_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.check_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.clear_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_add_favorite
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_remove_favorite
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_unsubscribe
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_view_modlog
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_block_instance
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_instance_info
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_set_custom_sort
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_set_preferred_language
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_status_not_subscribed
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_status_pending
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_status_subscribed
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_both
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_text
import com.livefast.eattrash.raccoonforlemmy.core.resources.copy_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_search_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_add_mod
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_allow
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_ban
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_lock
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_mark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_open_reports
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_remove
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_remove_mod
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_unlock
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_unmark_as_featured
import com.livefast.eattrash.raccoonforlemmy.core.resources.more_vert
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_search
import com.livefast.eattrash.raccoonforlemmy.core.resources.notice_banned_user
import com.livefast.eattrash.raccoonforlemmy.core.resources.notice_community_local_only
import com.livefast.eattrash.raccoonforlemmy.core.resources.pending
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_cross_post
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_hide
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_report
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_see_raw
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_unhide
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_list_load_more_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync_disabled
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.keepscreenon.rememberKeepScreenOn
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.containsId
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.communitydetail.di.CommunityDetailMviModelParams
import com.livefast.eattrash.raccoonforlemmy.unit.communityinfo.CommunityInfoScreen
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
fun CommunityDetailScreen(communityId: Long, modifier: Modifier = Modifier, otherInstance: String = "") {
    val model: CommunityDetailMviModel =
        getViewModel<CommunityDetailViewModel>(
            CommunityDetailMviModelParams(
                communityId = communityId,
                otherInstance = otherInstance,
            ),
        )
    val uiState by model.uiState.collectAsState()
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val isOnOtherInstance = remember { otherInstance.isNotEmpty() }
    val otherInstanceName = remember { otherInstance }
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val themeRepository = rememberThemeRepository()
    val upVoteColor by themeRepository.upVoteColor.collectAsState()
    val downVoteColor by themeRepository.downVoteColor.collectAsState()
    val replyColor by themeRepository.replyColor.collectAsState()
    val saveColor by themeRepository.saveColor.collectAsState()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val defaultReplyColor = MaterialTheme.colorScheme.secondary
    val defaultSaveColor = MaterialTheme.colorScheme.secondaryContainer
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    var rawContent by remember { mutableStateOf<Any?>(null) }
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val keepScreenOn = rememberKeepScreenOn()
    val mainRouter = rememberMainRouter()
    val clipboard = LocalClipboard.current
    val clipboardHelper = rememberClipboardHelper(clipboard)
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
    var itemIdToDelete by remember { mutableStateOf<Long?>(null) }
    var selectLanguageDialogOpen by remember { mutableStateOf(false) }
    var unsubscribeConfirmDialogOpen by remember { mutableStateOf(false) }
    var deleteConfirmDialogOpen by remember { mutableStateOf(false) }
    var shareBottomSheetUrls by remember { mutableStateOf<List<String>?>(null) }
    var sortBottomSheetOpened by remember { mutableStateOf(false) }
    var defaultSortBottomSheetOpened by remember { mutableStateOf(false) }
    var copyPostBottomSheet by remember { mutableStateOf<PostModel?>(null) }

    LaunchedEffect(model) {
        model.effects
            .onEach { effect ->
                when (effect) {
                    is CommunityDetailMviModel.Effect.Error -> {
                        snackbarHostState.showSnackbar(effect.message ?: genericError)
                    }

                    CommunityDetailMviModel.Effect.Success -> {
                        snackbarHostState.showSnackbar(successMessage)
                    }

                    CommunityDetailMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    is CommunityDetailMviModel.Effect.ZombieModeTick -> {
                        runCatching {
                            if (effect.index >= 0) {
                                lazyListState.animateScrollBy(
                                    value = settings.zombieModeScrollAmount,
                                    animationSpec = tween(350),
                                )
                            }
                        }
                    }

                    is CommunityDetailMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(effect.message ?: genericError)
                    }

                    CommunityDetailMviModel.Effect.Back -> navigationCoordinator.pop()

                    is CommunityDetailMviModel.Effect.OpenDetail ->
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
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = uiState.community.readableName(uiState.preferNicknames),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    // subscribe button
                    if (!isOnOtherInstance && uiState.isLogged) {
                        IconButton(
                            onClick = {
                                when (uiState.community.subscribed) {
                                    false -> model.reduce(CommunityDetailMviModel.Intent.Subscribe)

                                    else -> {
                                        unsubscribeConfirmDialogOpen = true
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector =
                                when (uiState.community.subscribed) {
                                    true -> vectorResource(CoreRes.drawable.check_circle)
                                    false -> vectorResource(CoreRes.drawable.add_circle)
                                    else -> vectorResource(CoreRes.drawable.pending)
                                },
                                contentDescription =
                                when (uiState.community.subscribed) {
                                    true -> stringResource(CoreRes.string.community_status_subscribed)
                                    false -> stringResource(CoreRes.string.community_status_not_subscribed)
                                    else -> stringResource(CoreRes.string.community_status_pending)
                                },
                            )
                        }
                    }

                    // sort button
                    IconButton(
                        onClick = {
                            sortBottomSheetOpened = true
                        },
                    ) {
                        Icon(
                            imageVector = uiState.sortType.toIcon(),
                            contentDescription = uiState.sortType.toReadableName(),
                        )
                    }

                    // options menu
                    Box {
                        val options =
                            buildList {
                                if (!isOnOtherInstance) {
                                    this +=
                                        Option(
                                            OptionId.Search,
                                            if (uiState.searching) {
                                                stringResource(CoreRes.string.action_exit_search)
                                            } else {
                                                buildString {
                                                    append(stringResource(CoreRes.string.action_search_in_community))
                                                }
                                            },
                                        )
                                }
                                this +=
                                    Option(
                                        OptionId.SetCustomSort,
                                        stringResource(CoreRes.string.community_set_custom_sort),
                                    )
                                if (uiState.isLogged) {
                                    this +=
                                        Option(
                                            OptionId.SetPreferredLanguage,
                                            stringResource(CoreRes.string.community_set_preferred_language),
                                        )
                                }
                                this +=
                                    Option(
                                        OptionId.InfoInstance,
                                        stringResource(CoreRes.string.community_detail_instance_info),
                                    )
                                this +=
                                    Option(
                                        OptionId.ExploreInstance,
                                        buildString {
                                            append(stringResource(CoreRes.string.navigation_search))
                                            append(" ")
                                            append(uiState.community.host)
                                            append(" (")
                                            append(stringResource(CoreRes.string.beta))
                                            append(")")
                                        },
                                    )
                                this +=
                                    Option(
                                        OptionId.Share,
                                        stringResource(CoreRes.string.post_action_share),
                                    )
                                if (uiState.isLogged) {
                                    this +=
                                        Option(
                                            OptionId.Block,
                                            stringResource(CoreRes.string.block_action_community),
                                        )
                                    this +=
                                        Option(
                                            OptionId.BlockInstance,
                                            stringResource(CoreRes.string.community_detail_block_instance),
                                        )
                                }
                                if (uiState.currentUserId != null && otherInstanceName.isEmpty()) {
                                    this +=
                                        Option(
                                            OptionId.Favorite,
                                            if (uiState.community.favorite) {
                                                stringResource(CoreRes.string.community_action_remove_favorite)
                                            } else {
                                                stringResource(CoreRes.string.community_action_add_favorite)
                                            },
                                        )
                                }

                                this +=
                                    Option(
                                        OptionId.ViewModlog,
                                        stringResource(CoreRes.string.community_action_view_modlog),
                                    )

                                if (uiState.moderators.containsId(uiState.currentUserId)) {
                                    this +=
                                        Option(
                                            OptionId.OpenReports,
                                            stringResource(CoreRes.string.mod_action_open_reports),
                                        )
                                    this +=
                                        Option(
                                            OptionId.Edit,
                                            stringResource(CoreRes.string.community_action_edit),
                                        )
                                    this +=
                                        Option(
                                            OptionId.Delete,
                                            stringResource(CoreRes.string.comment_action_delete),
                                        )
                                }
                                if (uiState.isAdmin) {
                                    if (uiState.community.hidden) {
                                        this +=
                                            Option(
                                                OptionId.Hide,
                                                stringResource(CoreRes.string.post_action_unhide),
                                            )
                                    } else {
                                        this +=
                                            Option(
                                                OptionId.Hide,
                                                stringResource(CoreRes.string.post_action_hide),
                                            )
                                    }
                                    this +=
                                        Option(
                                            OptionId.Purge,
                                            stringResource(CoreRes.string.admin_action_purge),
                                        )
                                }
                            }
                        var optionsExpanded by remember { mutableStateOf(false) }
                        var optionsOffset by remember { mutableStateOf(Offset.Zero) }
                        IconButton(
                            modifier =
                            Modifier
                                .onGloballyPositioned {
                                    optionsOffset = it.positionInParent()
                                },
                            onClick = {
                                optionsExpanded = true
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.more_vert),
                                contentDescription = stringResource(CoreRes.string.action_open_option_menu),
                            )
                        }

                        CustomDropDown(
                            expanded = optionsExpanded,
                            onDismiss = {
                                optionsExpanded = false
                            },
                            offset =
                            DpOffset(
                                x = optionsOffset.x.toLocalDp(),
                                y = optionsOffset.y.toLocalDp(),
                            ),
                        ) {
                            options.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(option.text)
                                    },
                                    onClick = {
                                        optionsExpanded = false
                                        when (option.id) {
                                            OptionId.BlockInstance ->
                                                model.reduce(CommunityDetailMviModel.Intent.BlockInstance)

                                            OptionId.Block ->
                                                model.reduce(CommunityDetailMviModel.Intent.Block)

                                            OptionId.InfoInstance -> {
                                                mainRouter.openInstanceInfo(uiState.community.instanceUrl)
                                            }

                                            OptionId.OpenReports -> {
                                                mainRouter.openReports(communityId = uiState.community.id)
                                            }

                                            OptionId.Favorite -> {
                                                model.reduce(CommunityDetailMviModel.Intent.ToggleFavorite)
                                            }

                                            OptionId.ViewModlog -> {
                                                mainRouter.openModlog(communityId = uiState.community.id)
                                            }

                                            OptionId.Share -> {
                                                val urls =
                                                    buildList {
                                                        if (uiState.community.host != uiState.instance) {
                                                            add(
                                                                buildString {
                                                                    append("https://")
                                                                    append(uiState.instance)
                                                                    append("/c/")
                                                                    append(uiState.community.readableHandle)
                                                                },
                                                            )
                                                        }
                                                        add(
                                                            buildString {
                                                                append("https://")
                                                                append(uiState.community.host)
                                                                append("/c/")
                                                                append(uiState.community.name)
                                                            },
                                                        )
                                                    }
                                                if (urls.size == 1) {
                                                    model.reduce(
                                                        CommunityDetailMviModel.Intent.Share(urls.first()),
                                                    )
                                                } else {
                                                    shareBottomSheetUrls = urls
                                                }
                                            }

                                            OptionId.SetCustomSort -> {
                                                defaultSortBottomSheetOpened = true
                                            }

                                            OptionId.Search -> {
                                                model.reduce(
                                                    CommunityDetailMviModel.Intent.ChangeSearching(!uiState.searching),
                                                )
                                            }

                                            OptionId.ExploreInstance -> {
                                                mainRouter.openExplore(uiState.community.host)
                                            }

                                            OptionId.Edit -> {
                                                mainRouter.openEditCommunity(uiState.community.id)
                                            }

                                            OptionId.Delete -> {
                                                deleteConfirmDialogOpen = true
                                            }

                                            OptionId.Hide -> {
                                                if (uiState.community.hidden) {
                                                    model.reduce(CommunityDetailMviModel.Intent.UnhideCommunity)
                                                } else {
                                                    mainRouter.openModerateWithReason(
                                                        actionId = ModerateWithReasonAction.HideCommunity.toInt(),
                                                        contentId = uiState.community.id,
                                                    )
                                                }
                                            }

                                            OptionId.Purge -> {
                                                mainRouter.openModerateWithReason(
                                                    actionId = ModerateWithReasonAction.PurgeCommunity.toInt(),
                                                    contentId = uiState.community.id,
                                                )
                                            }

                                            OptionId.SetPreferredLanguage -> {
                                                selectLanguageDialogOpen = true
                                            }

                                            else -> Unit
                                        }
                                    },
                                )
                            }
                        }
                    }
                },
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
                    items =
                    buildList {
                        if (uiState.zombieModeActive) {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.sync_disabled),
                                    text = stringResource(CoreRes.string.action_deactivate_zombie_mode),
                                    onSelected = {
                                        model.reduce(CommunityDetailMviModel.Intent.PauseZombieMode)
                                    },
                                )
                        } else {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.sync),
                                    text = stringResource(CoreRes.string.action_activate_zombie_mode),
                                    onSelected = {
                                        model.reduce(
                                            CommunityDetailMviModel.Intent.StartZombieMode(-1),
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
                                            topAppBarState.heightOffset = 0f
                                            topAppBarState.contentOffset = 0f
                                        }
                                    }
                                },
                            )
                        if (uiState.isLogged && !isOnOtherInstance) {
                            this +=
                                FloatingActionButtonMenuItem(
                                    icon = vectorResource(CoreRes.drawable.clear_all),
                                    text = stringResource(CoreRes.string.action_clear_read),
                                    onSelected = {
                                        model.reduce(CommunityDetailMviModel.Intent.ClearRead)
                                        scope.launch {
                                            runCatching {
                                                lazyListState.scrollToItem(0)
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
                                            communityId = uiState.community.id,
                                        )
                                    },
                                )
                        }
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
        if (uiState.currentUserId != null) {
            Column(
                modifier =
                Modifier.padding(
                    top = padding.calculateTopPadding(),
                ),
            ) {
                if (uiState.searching) {
                    SearchField(
                        modifier =
                        Modifier
                            .padding(
                                horizontal = Spacing.xs,
                                vertical = Spacing.s,
                            ).fillMaxWidth(),
                        hint = stringResource(CoreRes.string.explore_search_placeholder),
                        value = uiState.searchText,
                        onValueChange = { value ->
                            model.reduce(CommunityDetailMviModel.Intent.SetSearch(value))
                        },
                        onClear = {
                            model.reduce(CommunityDetailMviModel.Intent.SetSearch(""))
                        },
                    )
                }

                PullToRefreshBox(
                    modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (settings.hideNavigationBarWhileScrolling) {
                                Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                            } else {
                                Modifier
                            },
                        ).nestedScroll(fabNestedScrollConnection)
                        .nestedScroll(keyboardScrollConnection),
                    isRefreshing = uiState.refreshing,
                    onRefresh = {
                        model.reduce(CommunityDetailMviModel.Intent.Refresh)
                    },
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = lazyListState,
                        userScrollEnabled = !uiState.zombieModeActive,
                    ) {
                        item {
                            if (!uiState.searching) {
                                CommunityHeader(
                                    modifier = Modifier.padding(bottom = Spacing.s),
                                    community = uiState.community,
                                    autoLoadImages = uiState.autoLoadImages,
                                    onOpenImage = { url ->
                                        mainRouter.openImage(
                                            url = url,
                                            source = uiState.community.readableHandle,
                                        )
                                    },
                                    onInfo = {
                                        navigationCoordinator.openSideMenu {
                                            CommunityInfoScreen(
                                                communityId = uiState.community.id,
                                                communityName = uiState.community.name,
                                                otherInstance = otherInstanceName,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                        item {
                            if (!uiState.searching && uiState.notices.isNotEmpty()) {
                                Column(
                                    modifier =
                                    Modifier.padding(
                                        start = Spacing.s,
                                        end = Spacing.s,
                                        bottom = Spacing.s,
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                                ) {
                                    for (notice in uiState.notices) {
                                        IndicatorCallout(
                                            modifier = Modifier.fillMaxWidth(),
                                            text =
                                            when (notice) {
                                                CommunityNotices.LocalOnlyVisibility ->
                                                    stringResource(CoreRes.string.notice_community_local_only)

                                                CommunityNotices.BannedUser ->
                                                    stringResource(CoreRes.string.notice_banned_user)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        if (uiState.posts.isEmpty() && uiState.initial) {
                            items(5) {
                                PostCardPlaceholder(
                                    modifier = Modifier.padding(horizontal = Spacing.xs),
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
                            key = {
                                it.id.toString() + (it.updateDate ?: it.publishDate)
                            },
                        ) { post ->
                            LaunchedEffect(post.id) {
                                if (settings.markAsReadWhileScrolling && !post.read) {
                                    model.reduce(CommunityDetailMviModel.Intent.MarkAsRead(post.id))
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
                                            backgroundColor =
                                            upVoteColor
                                                ?: defaultUpvoteColor,
                                            onTriggered = {
                                                model.reduce(
                                                    CommunityDetailMviModel.Intent.UpVotePost(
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
                                                    CommunityDetailMviModel.Intent.DownVotePost(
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
                                            backgroundColor =
                                            replyColor
                                                ?: defaultReplyColor,
                                            onTriggered = {
                                                mainRouter.openReply(originalPost = post)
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
                                            backgroundColor = saveColor ?: defaultSaveColor,
                                            onTriggered = {
                                                model.reduce(
                                                    CommunityDetailMviModel.Intent.SavePost(
                                                        id = post.id,
                                                    ),
                                                )
                                            },
                                        )

                                    ActionOnSwipe.Edit ->
                                        SwipeAction(
                                            swipeContent = {
                                                Icon(
                                                    imageVector = vectorResource(CoreRes.drawable.edit),
                                                    contentDescription = stringResource(
                                                        CoreRes.string.post_action_edit,
                                                    ),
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
                                    model.reduce(CommunityDetailMviModel.Intent.HapticIndication)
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
                                        modifier = Modifier.padding(horizontal = Spacing.xs),
                                        post = post,
                                        isFromModerator = uiState.moderators.containsId(post.creator?.id),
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
                                        actionButtonsActive = uiState.isLogged,
                                        downVoteEnabled = uiState.downVoteEnabled,
                                        highlightText = uiState.searchText,
                                        blurNsfw =
                                        when {
                                            uiState.community.nsfw -> false
                                            else -> uiState.blurNsfw
                                        },
                                        fadeRead = uiState.fadeReadPosts,
                                        showUnreadComments = uiState.showUnreadComments,
                                        botTagColor = uiState.botTagColor,
                                        meTagColor = uiState.meTagColor,
                                        onClick = {
                                            model.reduce(CommunityDetailMviModel.Intent.WillOpenDetail(post.id))
                                            mainRouter.openPostDetail(
                                                post = post,
                                                otherInstance = otherInstanceName,
                                                isMod = uiState.moderators.containsId(uiState.currentUserId),
                                            )
                                        },
                                        onDoubleClick =
                                        {
                                            model.reduce(
                                                CommunityDetailMviModel.Intent.UpVotePost(
                                                    id = post.id,
                                                    feedback = true,
                                                ),
                                            )
                                        }.takeIf {
                                            uiState.doubleTapActionEnabled &&
                                                uiState.isLogged &&
                                                !isOnOtherInstance
                                        },
                                        onOpenCreator = { user, instance ->
                                            mainRouter.openUserDetail(user, instance)
                                        },
                                        onUpVote =
                                        {
                                            model.reduce(CommunityDetailMviModel.Intent.UpVotePost(id = post.id))
                                        }.takeIf { uiState.isLogged && !isOnOtherInstance },
                                        onDownVote =
                                        {
                                            model.reduce(CommunityDetailMviModel.Intent.DownVotePost(id = post.id))
                                        }.takeIf { uiState.isLogged && !isOnOtherInstance },
                                        onSave =
                                        {
                                            model.reduce(CommunityDetailMviModel.Intent.SavePost(id = post.id))
                                        }.takeIf { uiState.isLogged && !isOnOtherInstance },
                                        onReply =
                                        {
                                            model.reduce(CommunityDetailMviModel.Intent.WillOpenDetail(post.id))
                                            mainRouter.openPostDetail(post)
                                        }.takeIf { uiState.isLogged && !isOnOtherInstance },
                                        onOpenImage = { url ->
                                            model.reduce(CommunityDetailMviModel.Intent.MarkAsRead(post.id))
                                            mainRouter.openImage(
                                                url = url,
                                                source = uiState.community.readableHandle,
                                            )
                                        },
                                        onOpenVideo = { url ->
                                            mainRouter.openImage(
                                                url = url,
                                                isVideo = true,
                                                source = uiState.community.readableHandle,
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
                                            if (uiState.isLogged && !isOnOtherInstance) {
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
                                            }
                                            this +=
                                                Option(
                                                    OptionId.SeeRaw,
                                                    stringResource(CoreRes.string.post_action_see_raw),
                                                )
                                            if (uiState.isLogged && !isOnOtherInstance) {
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
                                            if (post.creator?.id == uiState.currentUserId &&
                                                !isOnOtherInstance
                                            ) {
                                                this +=
                                                    Option(
                                                        OptionId.Edit,
                                                        stringResource(CoreRes.string.post_action_edit),
                                                    )
                                                if (post.deleted) {
                                                    this +=
                                                        Option(
                                                            OptionId.Restore,
                                                            stringResource(CoreRes.string.action_restore),
                                                        )
                                                } else {
                                                    this +=
                                                        Option(
                                                            OptionId.Delete,
                                                            stringResource(CoreRes.string.comment_action_delete),
                                                        )
                                                }
                                            }
                                            if (uiState.moderators.containsId(uiState.currentUserId)) {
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
                                                        OptionId.Remove,
                                                        stringResource(CoreRes.string.mod_action_remove),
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
                                                post.creator?.id?.also { creatorId ->
                                                    if (uiState.currentUserId != creatorId) {
                                                        this +=
                                                            Option(
                                                                OptionId.AddMod,
                                                                if (uiState.moderators.containsId(
                                                                        creatorId,
                                                                    )
                                                                ) {
                                                                    stringResource(CoreRes.string.mod_action_remove_mod)
                                                                } else {
                                                                    stringResource(CoreRes.string.mod_action_add_mod)
                                                                },
                                                            )
                                                    }
                                                }
                                            }
                                            if (uiState.isAdmin) {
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
                                                                append(
                                                                    stringResource(CoreRes.string.admin_action_purge),
                                                                )
                                                                append(" ")
                                                                append(
                                                                    creator.readableName(
                                                                        uiState.preferNicknames,
                                                                    ),
                                                                )
                                                            },
                                                        )
                                                }
                                                this +=
                                                    Option(
                                                        OptionId.AdminFeaturePost,
                                                        if (post.featuredLocal) {
                                                            stringResource(
                                                                CoreRes.string.admin_action_unmark_as_featured,
                                                            )
                                                        } else {
                                                            stringResource(CoreRes.string.admin_action_mark_as_featured)
                                                        },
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
                                                        CommunityDetailMviModel.Intent.Hide(post.id),
                                                    )

                                                OptionId.Share -> {
                                                    val urls =
                                                        listOfNotNull(
                                                            post.originalUrl,
                                                            "https://${uiState.instance}/post/${post.id}",
                                                        ).distinct()
                                                    if (urls.size == 1) {
                                                        model.reduce(
                                                            CommunityDetailMviModel.Intent.Share(
                                                                urls.first(),
                                                            ),
                                                        )
                                                    } else {
                                                        shareBottomSheetUrls = urls
                                                    }
                                                }

                                                OptionId.FeaturePost ->
                                                    model.reduce(
                                                        CommunityDetailMviModel.Intent.ModFeaturePost(
                                                            post.id,
                                                        ),
                                                    )

                                                OptionId.AdminFeaturePost ->
                                                    model.reduce(
                                                        CommunityDetailMviModel.Intent.AdminFeaturePost(
                                                            post.id,
                                                        ),
                                                    )

                                                OptionId.LockPost ->
                                                    model.reduce(
                                                        CommunityDetailMviModel.Intent.ModLockPost(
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
                                                        mainRouter.openBanUser(
                                                            userId = userId,
                                                            communityId = uiState.community.id,
                                                            newValue = post.creator?.banned != true,
                                                            postId = post.id,
                                                        )
                                                    }
                                                }

                                                OptionId.AddMod -> {
                                                    post.creator?.id?.also { userId ->
                                                        model.reduce(
                                                            CommunityDetailMviModel.Intent.ModToggleModUser(userId),
                                                        )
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

                                                OptionId.Restore -> {
                                                    model.reduce(CommunityDetailMviModel.Intent.RestorePost(post.id))
                                                }

                                                OptionId.ToggleRead -> {
                                                    model.reduce(CommunityDetailMviModel.Intent.ToggleRead(post.id))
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
                            if (!uiState.initial &&
                                !uiState.loading &&
                                !uiState.refreshing &&
                                uiState.canFetchMore
                            ) {
                                if (settings.infiniteScrollEnabled) {
                                    model.reduce(CommunityDetailMviModel.Intent.LoadNextPage)
                                } else {
                                    Row(
                                        modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = Spacing.s),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Button(
                                            onClick = {
                                                model.reduce(CommunityDetailMviModel.Intent.LoadNextPage)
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
                        item {
                            Spacer(modifier = Modifier.height(Spacing.xxxl))
                        }
                    }

                    if (uiState.asyncInProgress) {
                        ProgressHud()
                    }
                }
            }
        }
    }

    if (rawContent != null) {
        when (val content = rawContent) {
            is PostModel -> {
                RawContentDialog(
                    title = content.title,
                    text = content.text,
                    publishDate = content.publishDate,
                    updateDate = content.updateDate,
                    url = content.url,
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

            is CommentModel -> {
                RawContentDialog(
                    text = content.text,
                    isLogged = uiState.isLogged,
                    publishDate = content.publishDate,
                    updateDate = content.updateDate,
                    upVotes = content.upvotes,
                    downVotes = content.downvotes,
                    onDismiss = {
                        rawContent = null
                    },
                    onQuote = { quotation ->
                        rawContent = null
                        if (quotation != null) {
                            mainRouter.openReply(
                                originalComment = content,
                                originalPost = PostModel(id = content.postId),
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
                        model.reduce(CommunityDetailMviModel.Intent.DeletePost(itemId))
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

    if (selectLanguageDialogOpen) {
        SelectLanguageDialog(
            languages = uiState.availableLanguages,
            currentLanguageId = uiState.currentPreferredLanguageId,
            onSelect = { langId ->
                model.reduce(CommunityDetailMviModel.Intent.SelectPreferredLanguage(langId))
                selectLanguageDialogOpen = false
            },
            onDismiss = {
                selectLanguageDialogOpen = false
            },
        )
    }

    if (unsubscribeConfirmDialogOpen) {
        AlertDialog(
            onDismissRequest = {
                unsubscribeConfirmDialogOpen = false
            },
            title = {
                Text(
                    text = stringResource(CoreRes.string.community_action_unsubscribe),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_are_you_sure))
            },
            dismissButton = {
                Button(
                    onClick = {
                        unsubscribeConfirmDialogOpen = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        unsubscribeConfirmDialogOpen = false
                        model.reduce(CommunityDetailMviModel.Intent.Unsubscribe)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            },
        )
    }

    if (deleteConfirmDialogOpen) {
        AlertDialog(
            onDismissRequest = {
                deleteConfirmDialogOpen = false
            },
            title = {
                Text(
                    text = stringResource(CoreRes.string.comment_action_delete),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_are_you_sure))
            },
            dismissButton = {
                Button(
                    onClick = {
                        deleteConfirmDialogOpen = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleteConfirmDialogOpen = false
                        model.reduce(CommunityDetailMviModel.Intent.DeleteCommunity)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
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
                    model.reduce(CommunityDetailMviModel.Intent.Share(values[index]))
                }
            },
        )
    }

    if (sortBottomSheetOpened || defaultSortBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypes,
            expandTop = true,
            onSelect = { value ->
                val wasDefaultSortBottomSheetOpened = defaultSortBottomSheetOpened
                sortBottomSheetOpened = false
                defaultSortBottomSheetOpened = false
                if (value != null) {
                    model.reduce(
                        CommunityDetailMviModel.Intent.ChangeSortType(
                            value = value,
                            saveAsDefault = wasDefaultSortBottomSheetOpened,
                        ),
                    )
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
}
