package com.livefast.eattrash.raccoonforlemmy.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_confirm_exit
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_read_all_inbox_success
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.main.InboxViewModel
import com.livefast.eattrash.raccoonforlemmy.feature.profile.main.ProfileMainViewModel
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsViewModel
import com.livefast.eattrash.raccoonforlemmy.navigation.BottomEntryProviderParams
import com.livefast.eattrash.raccoonforlemmy.navigation.TabNavigationItem
import com.livefast.eattrash.raccoonforlemmy.navigation.bottomGetEntryProvider
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsType
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.toInt
import com.livefast.eattrash.raccoonforlemmy.unit.manageaccounts.ManageAccountsBottomSheet
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.PostListViewModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

private val FEED_CHANGE_DELAY = 750.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen() {
    val uiDeps = LocalUiDeps.current
    val navigationCoordinator = uiDeps.navigationCoordinator
    val mainRouter = uiDeps.mainRouter
    val model: MainMvi = metroViewModel<MainViewModel>()
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val titleVisible by uiDeps.themeRepository.navItemTitles.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    val bottomNavigationInsetPx = WindowInsets.navigationBars.getBottom(LocalDensity.current)
    val scope = rememberCoroutineScope()
    var manageAccountsBottomSheetOpened by remember { mutableStateOf(false) }
    val bottomBackStack =
        rememberNavBackStack(
            configuration = TabNavigationSection.SavedStateConfiguration,
            TabNavigationSection.Home,
        )

    val scrollConnection =
        rememberBottomBarScrollConnection(
            currentOffsetProvider = { uiState.bottomBarOffsetHeightPx },
            bottomBarHeightProvider = { bottomBarHeightPx },
            bottomNavigationInsetPx = bottomNavigationInsetPx,
            onOffsetChange = { newOffset ->
                model.reduce(MainMvi.Intent.SetBottomBarOffsetHeightPx(newOffset))
            },
        )
    navigationCoordinator.setBottomBarScrollConnection(scrollConnection)

    MainScreenEffects(
        model = model,
        navigationCoordinator = navigationCoordinator,
        drawerCoordinator = uiDeps.drawerCoordinator,
        notificationCenter = uiDeps.notificationCenter,
        mainRouter = mainRouter,
        bottomBackStack = bottomBackStack,
        snackbarHostState = snackbarHostState,
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            MainSnackbarHost(
                snackbarHostState = snackbarHostState,
                bottomBarOffsetHeightPx = uiState.bottomBarOffsetHeightPx,
                bottomBarHeightPx = bottomBarHeightPx,
                bottomNavigationInsetPx = bottomNavigationInsetPx,
            )
        },
        bottomBar = {
            MainBottomBar(
                bottomBarSections = uiState.bottomBarSections,
                titleVisible = titleVisible,
                customProfileUrl = uiState.customProfileUrl,
                bottomBarOffsetHeightPx = uiState.bottomBarOffsetHeightPx,
                bottomNavigationInsetPx = bottomNavigationInsetPx,
                onBottomBarHeightChanged = { height ->
                    if (bottomBarHeightPx == 0f) {
                        bottomBarHeightPx = height
                    }
                },
                onSelectSection = navigationCoordinator::setBottomNavigationSection,
                onLongPressSection = { section ->
                    handleTabLongPress(
                        section = section,
                        isLogged = uiState.isLogged,
                        onOpenExploreSearch = {
                            navigationCoordinator.setBottomNavigationSection(TabNavigationSection.Explore)
                            scope.launch {
                                uiDeps.notificationCenter.send(NotificationCenterEvent.OpenSearchInExplore)
                            }
                        },
                        onReadAllInbox = { model.reduce(MainMvi.Intent.ReadAllInbox) },
                        onOpenManageAccounts = { manageAccountsBottomSheetOpened = true },
                    )
                },
            )
        },
    ) {
        MainBottomNavDisplay(
            bottomBackStack = bottomBackStack,
            onBack = navigationCoordinator::pop,
        )

        if (manageAccountsBottomSheetOpened) {
            ManageAccountsBottomSheet(
                onDismiss = { openLogin ->
                    manageAccountsBottomSheetOpened = false
                    if (openLogin) {
                        mainRouter.openLogin()
                    }
                },
            )
        }
    }
}

@Composable
private fun MainBottomNavDisplay(
    bottomBackStack: NavBackStack<NavKey>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bottomEntryProviderParams = rememberBottomEntryProviderParams()
    val bottomEntryProvider =
        remember(bottomEntryProviderParams) {
            bottomGetEntryProvider(bottomEntryProviderParams)
        }
    NavDisplay(
        modifier = modifier,
        backStack = bottomBackStack,
        onBack = onBack,
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
            ),
        entryProvider = bottomEntryProvider,
    )
}

@Composable
private fun rememberBottomBarScrollConnection(
    currentOffsetProvider: () -> Float,
    bottomBarHeightProvider: () -> Float,
    bottomNavigationInsetPx: Int,
    onOffsetChange: (Float) -> Unit,
): NestedScrollConnection {
    val currentOffset by rememberUpdatedState(currentOffsetProvider)
    val currentHeight by rememberUpdatedState(bottomBarHeightProvider)
    val currentOnOffsetChange by rememberUpdatedState(onOffsetChange)
    return remember(bottomNavigationInsetPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = available.y
                val newOffset =
                    (currentOffset() + delta).coerceIn(
                        // 2 times:
                        // - once for the actual offset due to the translation amount
                        // - once for the bottom inset artificially applied to NavigationBar
                        -(currentHeight() + bottomNavigationInsetPx) * 2,
                        0f,
                    )
                currentOnOffsetChange(newOffset)
                return Offset.Zero
            }
        }
    }
}

@Composable
private fun MainScreenEffects(
    model: MainMvi,
    navigationCoordinator: NavigationCoordinator,
    drawerCoordinator: DrawerCoordinator,
    notificationCenter: NotificationCenter,
    mainRouter: MainRouter,
    bottomBackStack: NavBackStack<NavKey>,
    snackbarHostState: SnackbarHostState,
) {
    val exitMessage = stringResource(CoreRes.string.message_confirm_exit)
    val inboxReadAllSuccessMessage = stringResource(CoreRes.string.message_read_all_inbox_success)

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    is MainMvi.Effect.UnreadItemsDetected -> {
                        navigationCoordinator.setInboxUnread(it.value)
                    }

                    MainMvi.Effect.ReadAllInboxSuccess -> {
                        navigationCoordinator.showGlobalMessage(inboxReadAllSuccessMessage)
                    }
                }
            }.launchIn(this)
    }

    LaunchedEffect(navigationCoordinator, bottomBackStack) {
        navigationCoordinator.setupBottomNavigationAdapter(bottomBackStack)
    }

    LaunchedEffect(navigationCoordinator) {
        // reset the bottom bar offset to the default value when:
        // - the current tab changes
        // - a screen explicitly asks for it
        merge(
            navigationCoordinator.currentSection.map {},
            navigationCoordinator.showBottomBarRequests,
        ).onEach {
            model.reduce(MainMvi.Intent.SetBottomBarOffsetHeightPx(0f))
        }.launchIn(this)

        navigationCoordinator.exitMessageVisible
            .onEach { visible ->
                if (visible) {
                    snackbarHostState.showSnackbar(
                        message = exitMessage,
                        duration = SnackbarDuration.Short,
                    )
                    navigationCoordinator.setExitMessageVisible(false)
                }
            }.launchIn(this)

        navigationCoordinator.globalMessage
            .onEach { message ->
                snackbarHostState.showSnackbar(
                    message = message,
                )
            }.launchIn(this)
    }

    LaunchedEffect(drawerCoordinator) {
        drawerCoordinator.events
            .onEach { evt ->
                when (evt) {
                    is DrawerEvent.ChangeListingType -> {
                        if (navigationCoordinator.currentSection.value == TabNavigationSection.Home) {
                            notificationCenter.send(NotificationCenterEvent.ChangeFeedType(evt.value))
                        } else {
                            navigationCoordinator.setBottomNavigationSection(TabNavigationSection.Home)
                            launch {
                                // wait for transition to finish
                                delay(FEED_CHANGE_DELAY)
                                notificationCenter.send(NotificationCenterEvent.ChangeFeedType(evt.value))
                            }
                        }
                    }

                    DrawerEvent.OpenSettings -> mainRouter.openSettings()
                    else -> Unit
                }
            }.launchIn(this)
    }
}

@Composable
private fun MainSnackbarHost(
    snackbarHostState: SnackbarHostState,
    bottomBarOffsetHeightPx: Float,
    bottomBarHeightPx: Float,
    bottomNavigationInsetPx: Int,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = modifier,
    ) { data ->
        Snackbar(
            modifier =
                Modifier.graphicsLayer {
                    translationY =
                        (-bottomBarOffsetHeightPx)
                            .coerceAtMost(bottomBarHeightPx - bottomNavigationInsetPx)
                },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            snackbarData = data,
        )
    }
}

@Composable
private fun MainBottomBar(
    bottomBarSections: List<TabNavigationSection>,
    titleVisible: Boolean,
    customProfileUrl: String?,
    bottomBarOffsetHeightPx: Float,
    bottomNavigationInsetPx: Int,
    onBottomBarHeightChanged: (Float) -> Unit,
    onSelectSection: (TabNavigationSection) -> Unit,
    onLongPressSection: (TabNavigationSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier =
            modifier
                .onGloballyPositioned {
                    onBottomBarHeightChanged(it.size.toSize().height)
                }.offset {
                    IntOffset(
                        x = 0,
                        y = -bottomBarOffsetHeightPx.roundToInt(),
                    )
                },
        windowInsets =
            WindowInsets(
                left = 0,
                top = 0,
                right = 0,
                bottom = bottomNavigationInsetPx,
            ),
        tonalElevation = 0.dp,
    ) {
        // it must be done so (indexed), otherwise section gets remembered in tap callbacks
        bottomBarSections.forEachIndexed { idx, section ->
            TabNavigationItem(
                section = section,
                withText = titleVisible,
                customIconUrl =
                    if (section == TabNavigationSection.Profile) {
                        customProfileUrl
                    } else {
                        null
                    },
                onClick = {
                    val sec = bottomBarSections[idx]
                    onSelectSection(sec)
                },
                onLongPress = {
                    val sec = bottomBarSections[idx]
                    onLongPressSection(sec)
                },
            )
        }
    }
}

@Composable
private fun rememberBottomEntryProviderParams(): BottomEntryProviderParams {
    val postListViewModel = metroViewModel<PostListViewModel>()
    val postListLazyListState = rememberLazyListState()
    val exploreViewModel =
        assistedMetroViewModel<ExploreViewModel>(
            key = "explore_main",
            extras = ExploreViewModel.getExtras(otherInstance = ""),
        )
    val exploreLazyListState = rememberLazyListState()
    val profileViewModel = metroViewModel<ProfileMainViewModel>()
    val profileLoggedViewModel = metroViewModel<ProfileLoggedViewModel>()
    val profileLoggedLazyListState = rememberLazyListState()
    val inboxViewModel = metroViewModel<InboxViewModel>()
    val settingsViewModel = metroViewModel<SettingsViewModel>()
    val settingsScrollState = rememberScrollState()
    val bookmarksViewModel =
        assistedMetroViewModel<FilteredContentsViewModel>(
            key = "filtered_${FilteredContentsType.Bookmarks.toInt()}",
            extras = FilteredContentsViewModel.getExtras(FilteredContentsType.Bookmarks.toInt()),
        )
    val bookmarksLazyListState = rememberLazyListState()

    return remember(
        postListViewModel,
        postListLazyListState,
        exploreViewModel,
        exploreLazyListState,
        profileViewModel,
        profileLoggedViewModel,
        profileLoggedLazyListState,
        inboxViewModel,
        settingsViewModel,
        settingsScrollState,
        bookmarksViewModel,
        bookmarksLazyListState,
    ) {
        BottomEntryProviderParams(
            postListViewModel = postListViewModel,
            postListLazyListState = postListLazyListState,
            exploreViewModel = exploreViewModel,
            exploreLazyListState = exploreLazyListState,
            profileViewModel = profileViewModel,
            profileLoggedViewModel = profileLoggedViewModel,
            profileLoggedLazyListState = profileLoggedLazyListState,
            inboxViewModel = inboxViewModel,
            settingsViewModel = settingsViewModel,
            settingsScrollState = settingsScrollState,
            bookmarksViewModel = bookmarksViewModel,
            bookmarksLazyListState = bookmarksLazyListState,
        )
    }
}

private fun handleTabLongPress(
    section: TabNavigationSection,
    isLogged: Boolean,
    onOpenExploreSearch: () -> Unit,
    onReadAllInbox: () -> Unit,
    onOpenManageAccounts: () -> Unit,
) {
    when (section) {
        TabNavigationSection.Explore -> onOpenExploreSearch()

        TabNavigationSection.Inbox -> {
            if (isLogged) {
                onReadAllInbox()
            }
        }

        TabNavigationSection.Profile -> {
            if (isLogged) {
                onOpenManageAccounts()
            }
        }

        else -> Unit
    }
}
