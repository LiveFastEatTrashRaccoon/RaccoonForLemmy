package com.livefast.eattrash.raccoonforlemmy.unit.manageban

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenu
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FloatingActionButtonMenuItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItemPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.UserItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.EditTextualInfoDialog
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_add
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_communities
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_search_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_action_unban
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_domain_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_section_domains
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_section_instances
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_section_stop_words
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban_stop_word_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.unfold_less
import com.livefast.eattrash.raccoonforlemmy.unit.manageban.components.ManageBanItem
import com.livefast.eattrash.raccoonforlemmy.unit.manageban.components.ManageBanItemPlaceholder
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBanScreen(modifier: Modifier = Modifier) {
    val model: ManageBanMviModel = getViewModel<ManageBanViewModel>()
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val lazyListState = rememberLazyListState()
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
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val scope = rememberCoroutineScope()
    var addDomainDialogOpen by remember { mutableStateOf(false) }
    var addStopWordDialogOpen by remember { mutableStateOf(false) }

    LaunchedEffect(model) {
        model.effects
            .onEach { evt ->
                when (evt) {
                    is ManageBanMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(evt.message ?: errorMessage)
                    }

                    ManageBanMviModel.Effect.Success -> {
                        snackbarHostState.showSnackbar(successMessage)
                    }

                    ManageBanMviModel.Effect.BackToTop -> {
                        runCatching {
                            lazyListState.scrollToItem(0)
                            topAppBarState.heightOffset = 0f
                            topAppBarState.contentOffset = 0f
                        }
                    }
                }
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
                        text = stringResource(CoreRes.string.settings_manage_ban),
                        style = MaterialTheme.typography.titleMedium,
                    )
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
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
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
                        when (uiState.section) {
                            ManageBanSection.Domains ->
                                this +=
                                    FloatingActionButtonMenuItem(
                                        icon = vectorResource(CoreRes.drawable.add_circle),
                                        text = stringResource(CoreRes.string.button_add),
                                        onSelected = {
                                            addDomainDialogOpen = true
                                        },
                                    )

                            ManageBanSection.StopWords ->
                                this +=
                                    FloatingActionButtonMenuItem(
                                        icon = vectorResource(CoreRes.drawable.add_circle),
                                        text = stringResource(CoreRes.string.button_add),
                                        onSelected = {
                                            addStopWordDialogOpen = true
                                        },
                                    )

                            else -> Unit
                        }
                    },
                )
            }
        },
    ) { padding ->
        Column(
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
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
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
                    model.reduce(ManageBanMviModel.Intent.SetSearch(value))
                },
                onClear = {
                    model.reduce(ManageBanMviModel.Intent.SetSearch(""))
                },
            )

            SectionSelector(
                modifier = Modifier.padding(vertical = Spacing.xs),
                titles =
                listOf(
                    stringResource(CoreRes.string.explore_result_type_users),
                    stringResource(CoreRes.string.explore_result_type_communities),
                    stringResource(CoreRes.string.settings_manage_ban_section_instances),
                    stringResource(CoreRes.string.settings_manage_ban_section_domains),
                    stringResource(CoreRes.string.settings_manage_ban_section_stop_words),
                ),
                scrollable = true,
                currentSection = uiState.section.toInt(),
                onSectionSelected = { idx ->
                    val section = idx.toManageBanSection()
                    model.reduce(ManageBanMviModel.Intent.ChangeSection(section))
                },
            )

            PullToRefreshBox(
                modifier =
                Modifier
                    .then(
                        if (settings.hideNavigationBarWhileScrolling) {
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        } else {
                            Modifier
                        },
                    ).nestedScroll(keyboardScrollConnection),
                isRefreshing = uiState.refreshing,
                onRefresh = {
                    model.reduce(ManageBanMviModel.Intent.Refresh)
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = lazyListState,
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    when (uiState.section) {
                        ManageBanSection.Users -> {
                            if (uiState.bannedUsers.isEmpty()) {
                                if (uiState.initial) {
                                    items(5) {
                                        CommunityItemPlaceholder()
                                    }
                                } else {
                                    item {
                                        Text(
                                            modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = Spacing.xs),
                                            textAlign = TextAlign.Center,
                                            text = stringResource(CoreRes.string.message_empty_list),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = uiState.bannedUsers,
                                    key = { it.id },
                                ) { user ->
                                    UserItem(
                                        user = user,
                                        autoLoadImages = uiState.autoLoadImages,
                                        preferNicknames = uiState.preferNicknames,
                                        options =
                                        buildList {
                                            this +=
                                                Option(
                                                    OptionId.Unban,
                                                    stringResource(CoreRes.string.settings_manage_ban_action_unban),
                                                )
                                        },
                                        onSelectOption = { optionId ->
                                            when (optionId) {
                                                OptionId.Unban -> {
                                                    model.reduce(
                                                        ManageBanMviModel.Intent.UnblockUser(
                                                            user.id,
                                                        ),
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        ManageBanSection.Communities -> {
                            if (uiState.bannedCommunities.isEmpty()) {
                                if (uiState.initial) {
                                    items(5) {
                                        CommunityItemPlaceholder()
                                    }
                                } else {
                                    item {
                                        Text(
                                            modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = Spacing.xs),
                                            textAlign = TextAlign.Center,
                                            text = stringResource(CoreRes.string.message_empty_list),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = uiState.bannedCommunities,
                                    key = { it.id },
                                ) { community ->
                                    CommunityItem(
                                        community = community,
                                        autoLoadImages = uiState.autoLoadImages,
                                        preferNicknames = uiState.preferNicknames,
                                        options =
                                        buildList {
                                            this +=
                                                Option(
                                                    OptionId.Unban,
                                                    stringResource(CoreRes.string.settings_manage_ban_action_unban),
                                                )
                                        },
                                        onSelectOption = { optionId ->
                                            when (optionId) {
                                                OptionId.Unban -> {
                                                    model.reduce(
                                                        ManageBanMviModel.Intent.UnblockCommunity(
                                                            community.id,
                                                        ),
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        ManageBanSection.Instances -> {
                            if (uiState.bannedInstances.isEmpty()) {
                                if (uiState.initial) {
                                    items(5) {
                                        ManageBanItemPlaceholder()
                                    }
                                } else {
                                    item {
                                        Text(
                                            modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = Spacing.xs),
                                            textAlign = TextAlign.Center,
                                            text = stringResource(CoreRes.string.message_empty_list),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = uiState.bannedInstances,
                                    key = { it.id },
                                ) { instance ->
                                    ManageBanItem(
                                        title = instance.domain,
                                        options =
                                        buildList {
                                            this +=
                                                Option(
                                                    OptionId.Unban,
                                                    stringResource(CoreRes.string.settings_manage_ban_action_unban),
                                                )
                                        },
                                        onSelectOption = { optionId ->
                                            when (optionId) {
                                                OptionId.Unban -> {
                                                    model.reduce(
                                                        ManageBanMviModel.Intent.UnblockInstance(
                                                            instance.id,
                                                        ),
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        ManageBanSection.Domains -> {
                            if (uiState.blockedDomains.isEmpty()) {
                                if (uiState.initial) {
                                    items(5) {
                                        ManageBanItemPlaceholder()
                                    }
                                } else {
                                    item {
                                        Text(
                                            modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = Spacing.xs),
                                            textAlign = TextAlign.Center,
                                            text = stringResource(CoreRes.string.message_empty_list),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = uiState.blockedDomains,
                                    key = { it },
                                ) { domain ->
                                    ManageBanItem(
                                        title = domain,
                                        options =
                                        buildList {
                                            this +=
                                                Option(
                                                    OptionId.Unban,
                                                    stringResource(CoreRes.string.settings_manage_ban_action_unban),
                                                )
                                        },
                                        onSelectOption = { optionId ->
                                            when (optionId) {
                                                OptionId.Unban -> {
                                                    model.reduce(
                                                        ManageBanMviModel.Intent.UnblockDomain(
                                                            domain,
                                                        ),
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        ManageBanSection.StopWords -> {
                            if (uiState.stopWords.isEmpty()) {
                                if (uiState.initial) {
                                    items(5) {
                                        ManageBanItemPlaceholder()
                                    }
                                } else {
                                    item {
                                        Text(
                                            modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = Spacing.xs),
                                            textAlign = TextAlign.Center,
                                            text = stringResource(CoreRes.string.message_empty_list),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = uiState.stopWords,
                                    key = { it },
                                ) { domain ->
                                    ManageBanItem(
                                        title = domain,
                                        options =
                                        buildList {
                                            this +=
                                                Option(
                                                    OptionId.Unban,
                                                    stringResource(CoreRes.string.settings_manage_ban_action_unban),
                                                )
                                        },
                                        onSelectOption = { optionId ->
                                            when (optionId) {
                                                OptionId.Unban -> {
                                                    model.reduce(
                                                        ManageBanMviModel.Intent.RemoveStopWord(
                                                            domain,
                                                        ),
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (addDomainDialogOpen) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.button_add),
            label = stringResource(CoreRes.string.settings_manage_ban_domain_placeholder),
            value = "",
            onClose = { newValue ->
                addDomainDialogOpen = false
                newValue?.also {
                    model.reduce(ManageBanMviModel.Intent.BlockDomain(it))
                }
            },
        )
    }
    if (addStopWordDialogOpen) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.button_add),
            label = stringResource(CoreRes.string.settings_manage_ban_stop_word_placeholder),
            value = "",
            onClose = { newValue ->
                addStopWordDialogOpen = false
                newValue?.also {
                    model.reduce(ManageBanMviModel.Intent.AddStopWord(it))
                }
            },
        )
    }
}
