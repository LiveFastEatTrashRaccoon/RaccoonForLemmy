package com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItemPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.MultiCommunityItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.Destination
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_add
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_add_favorite
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_remove_favorite
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_action_unsubscribe
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_search_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.manage_subscriptions_header_multicommunities
import com.livefast.eattrash.raccoonforlemmy.core.resources.manage_subscriptions_header_subscriptions
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_subscriptions
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageSubscriptionsScreen(modifier: Modifier = Modifier) {
    val model: ManageSubscriptionsMviModel = getViewModel<ManageSubscriptionsViewModel>()
    val uiState by model.uiState.collectAsState()
    val navigatorCoordinator = rememberNavigationCoordinator()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsState()
    val mainRouter = rememberMainRouter()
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
    var multiCommunityIdToDelete by remember { mutableStateOf<Long?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    ManageSubscriptionsMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }

                    ManageSubscriptionsMviModel.Effect.Success -> {
                        snackbarHostState.showSnackbar(successMessage)
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.navigation_drawer_title_subscriptions),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navigatorCoordinator.pop()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.arrow_back),
                            contentDescription = stringResource(CoreRes.string.action_go_back),
                        )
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
        Column(
            modifier =
            Modifier.padding(
                top = padding.calculateTopPadding(),
            ),
        ) {
            SearchField(
                modifier =
                Modifier
                    .padding(
                        horizontal = Spacing.s,
                        vertical = Spacing.s,
                    ).fillMaxWidth(),
                hint = stringResource(CoreRes.string.explore_search_placeholder),
                value = uiState.searchText,
                onValueChange = { value ->
                    model.reduce(ManageSubscriptionsMviModel.Intent.SetSearch(value))
                },
                onClear = {
                    model.reduce(ManageSubscriptionsMviModel.Intent.SetSearch(""))
                },
            )

            PullToRefreshBox(
                modifier =
                Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .nestedScroll(fabNestedScrollConnection)
                    .nestedScroll(keyboardScrollConnection),
                isRefreshing = uiState.refreshing,
                onRefresh = {
                    model.reduce(ManageSubscriptionsMviModel.Intent.Refresh)
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = lazyListState,
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.s),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                modifier = Modifier.padding(vertical = Spacing.xs),
                                text = stringResource(CoreRes.string.manage_subscriptions_header_multicommunities),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    mainRouter.openEditMultiCommunity()
                                },
                            ) {
                                Icon(
                                    imageVector = vectorResource(CoreRes.drawable.add_circle),
                                    contentDescription = stringResource(CoreRes.string.button_add),
                                )
                            }
                        }
                    }
                    items(uiState.multiCommunities) { community ->
                        MultiCommunityItem(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .onClick(
                                    onClick = {
                                        community.id?.also {
                                            navigatorCoordinator.push(Destination.MultiCommunity(it))
                                        }
                                    },
                                ),
                            community = community,
                            autoLoadImages = uiState.autoLoadImages,
                            options =
                            buildList {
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
                            },
                            onSelectOption = { optionId ->
                                when (optionId) {
                                    OptionId.Edit -> {
                                        mainRouter.openEditMultiCommunity(community.id)
                                    }

                                    OptionId.Delete -> {
                                        community.id?.also {
                                            multiCommunityIdToDelete = it
                                        }
                                    }

                                    else -> Unit
                                }
                            },
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.s),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                modifier = Modifier.padding(vertical = Spacing.xs),
                                text = stringResource(CoreRes.string.manage_subscriptions_header_subscriptions),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    if (uiState.initial) {
                        items(5) {
                            CommunityItemPlaceholder()
                        }
                    }
                    items(uiState.communities) { community ->
                        CommunityItem(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .onClick(
                                    onClick = {
                                        mainRouter.openCommunityDetail(community = community)
                                    },
                                ),
                            community = community,
                            autoLoadImages = uiState.autoLoadImages,
                            showFavorite = true,
                            options =
                            buildList {
                                this +=
                                    Option(
                                        OptionId.Unsubscribe,
                                        stringResource(CoreRes.string.community_action_unsubscribe),
                                    )
                                this +=
                                    Option(
                                        OptionId.Favorite,
                                        if (community.favorite) {
                                            stringResource(CoreRes.string.community_action_remove_favorite)
                                        } else {
                                            stringResource(CoreRes.string.community_action_add_favorite)
                                        },
                                    )
                            },
                            onSelectOption = { optionId ->
                                when (optionId) {
                                    OptionId.Unsubscribe -> {
                                        model.reduce(
                                            ManageSubscriptionsMviModel.Intent.Unsubscribe(
                                                community.id,
                                            ),
                                        )
                                    }

                                    OptionId.Favorite -> {
                                        model.reduce(
                                            ManageSubscriptionsMviModel.Intent.ToggleFavorite(
                                                community.id,
                                            ),
                                        )
                                    }

                                    else -> Unit
                                }
                            },
                        )
                    }

                    if (uiState.multiCommunities.isEmpty() && uiState.communities.isEmpty() && !uiState.initial) {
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
                        if (!uiState.initial && !uiState.loading && !uiState.refreshing && uiState.canFetchMore) {
                            model.reduce(ManageSubscriptionsMviModel.Intent.LoadNextPage)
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
                }
            }
        }
    }

    multiCommunityIdToDelete?.also { itemId ->
        AlertDialog(
            onDismissRequest = {
                multiCommunityIdToDelete = null
            },
            dismissButton = {
                Button(
                    onClick = {
                        multiCommunityIdToDelete = null
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        model.reduce(
                            ManageSubscriptionsMviModel.Intent.DeleteMultiCommunity(
                                itemId,
                            ),
                        )
                        multiCommunityIdToDelete = null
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
}
