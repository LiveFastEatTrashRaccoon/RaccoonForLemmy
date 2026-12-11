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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DefaultBottomNavigationAdapter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.notifications.di.rememberNotificationCenter
import com.livefast.eattrash.raccoonforlemmy.feature.home.ui.HomeTab
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.main.InboxViewModel
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.ui.InboxTab
import com.livefast.eattrash.raccoonforlemmy.feature.profile.main.ProfileMainViewModel
import com.livefast.eattrash.raccoonforlemmy.feature.profile.ui.ProfileTab
import com.livefast.eattrash.raccoonforlemmy.feature.search.ui.ExploreTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.SettingsTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsViewModel
import com.livefast.eattrash.raccoonforlemmy.navigation.BookmarksTab
import com.livefast.eattrash.raccoonforlemmy.navigation.TabNavigationItem
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.explore.di.ExploreMviModelParams
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsType
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.di.FilteredContentsMviModelParams
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.toInt
import com.livefast.eattrash.raccoonforlemmy.unit.manageaccounts.ManageAccountsBottomSheet
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedViewModel
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.PostListViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_confirm_exit
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_read_all_inbox_success
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen() {
    val themeRepository = rememberThemeRepository()
    val navigationCoordinator = rememberNavigationCoordinator()
    val mainRouter = rememberMainRouter()
    val model: MainMviModel = getViewModel<MainViewModel>()
    val uiState by model.uiState.collectAsState()
    val uiFontScale by themeRepository.uiFontScale.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val exitMessage = stringResource(CoreRes.string.message_confirm_exit)
    val drawerCoordinator = rememberDrawerCoordinator()
    val notificationCenter = rememberNotificationCenter()
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    val bottomNavigationInsetPx = WindowInsets.navigationBars.getBottom(LocalDensity.current)
    val scope = rememberCoroutineScope()
    val inboxReadAllSuccessMessage = stringResource(CoreRes.string.message_read_all_inbox_success)
    var manageAccountsBottomSheetOpened by remember { mutableStateOf(false) }
    val bottomNavController = rememberNavController()

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    is MainMviModel.Effect.UnreadItemsDetected -> {
                        navigationCoordinator.setInboxUnread(it.value)
                    }

                    MainMviModel.Effect.ReadAllInboxSuccess -> {
                        navigationCoordinator.showGlobalMessage(inboxReadAllSuccessMessage)
                    }
                }
            }.launchIn(this)
    }

    val scrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    val delta = available.y
                    val newOffset =
                        (uiState.bottomBarOffsetHeightPx + delta).coerceIn(
                            // 2 times:
                            // - once for the actual offset due to the translation amount
                            // - once for the bottom inset artificially applied to NavigationBar
                            -(bottomBarHeightPx + bottomNavigationInsetPx) * 2,
                            0f,
                        )
                    model.reduce(MainMviModel.Intent.SetBottomBarOffsetHeightPx(newOffset))
                    return Offset.Zero
                }
            }
        }
    navigationCoordinator.setBottomBarScrollConnection(scrollConnection)

    LaunchedEffect(navigationCoordinator) {
        // reset the bottom bar offset to the default value when:
        // - the current tab changes
        // - a screen explicitly asks for it
        merge(
            navigationCoordinator.currentSection.map {},
            navigationCoordinator.showBottomBarRequests,
        ).onEach {
            model.reduce(MainMviModel.Intent.SetBottomBarOffsetHeightPx(0f))
        }.launchIn(this)
    }

    LaunchedEffect(navigationCoordinator) {
        with(navigationCoordinator) {
            if (currentSection.value == null) {
                setBottomNavigationSection(TabNavigationSection.Home)
            }
        }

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

        val adapter = DefaultBottomNavigationAdapter(bottomNavController)
        navigationCoordinator.setBottomNavigator(adapter)
    }

    LaunchedEffect(drawerCoordinator) {
        drawerCoordinator.events
            .onEach { evt ->
                when (evt) {
                    is DrawerEvent.ChangeListingType -> {
                        if (navigationCoordinator.currentSection.value == TabNavigationSection.Home) {
                            notificationCenter.send(NotificationCenterEvent.ChangeFeedType(evt.value))
                        } else {
                            with(navigationCoordinator) {
                                setBottomNavigationSection(TabNavigationSection.Home)
                            }
                            launch {
                                // wait for transition to finish
                                delay(750.milliseconds)
                                notificationCenter.send(NotificationCenterEvent.ChangeFeedType(evt.value))
                            }
                        }
                    }

                    DrawerEvent.OpenSettings -> mainRouter.openSettings()
                    else -> Unit
                }
            }.launchIn(this)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    modifier =
                        Modifier
                            .graphicsLayer {
                                translationY =
                                    (-uiState.bottomBarOffsetHeightPx)
                                        .coerceAtMost(bottomBarHeightPx - bottomNavigationInsetPx)
                            },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
        bottomBar = {
            CompositionLocalProvider(
                LocalDensity provides
                    Density(
                        density = LocalDensity.current.density,
                        fontScale = uiFontScale,
                    ),
            ) {
                val titleVisible by themeRepository.navItemTitles.collectAsState()
                var uiFontSizeWorkaround by remember { mutableStateOf(true) }
                LaunchedEffect(themeRepository) {
                    themeRepository.uiFontScale
                        .drop(1)
                        .onEach {
                            uiFontSizeWorkaround = false
                            delay(50.milliseconds)
                            uiFontSizeWorkaround = true
                        }.launchIn(this)
                }

                fun handleOnLongPress(
                    section: TabNavigationSection,
                ) {
                    when (section) {
                        TabNavigationSection.Explore -> {
                            navigationCoordinator.setBottomNavigationSection(TabNavigationSection.Explore)
                            scope.launch {
                                notificationCenter.send(NotificationCenterEvent.OpenSearchInExplore)
                            }
                        }

                        TabNavigationSection.Inbox -> {
                            if (uiState.isLogged) {
                                model.reduce(MainMviModel.Intent.ReadAllInbox)
                            }
                        }

                        TabNavigationSection.Profile -> {
                            if (uiState.isLogged) {
                                manageAccountsBottomSheetOpened = true
                            }
                        }

                        else -> Unit
                    }
                }

                if (uiFontSizeWorkaround) {
                    NavigationBar(
                        modifier =
                            Modifier
                                .onGloballyPositioned {
                                    if (bottomBarHeightPx == 0f) {
                                        bottomBarHeightPx = it.size.toSize().height
                                    }
                                }.offset {
                                    IntOffset(
                                        x = 0,
                                        y = -uiState.bottomBarOffsetHeightPx.roundToInt(),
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
                        uiState.bottomBarSections.forEachIndexed { idx, section ->
                            TabNavigationItem(
                                section = section,
                                withText = titleVisible,
                                customIconUrl =
                                    if (section == TabNavigationSection.Profile) {
                                        uiState.customProfileUrl
                                    } else {
                                        null
                                    },
                                onClick = {
                                    val sec = uiState.bottomBarSections[idx]
                                    navigationCoordinator.setBottomNavigationSection(sec)
                                },
                                onLongPress = {
                                    val sec = uiState.bottomBarSections[idx]
                                    handleOnLongPress(sec)
                                },
                            )
                        }
                    }
                }
            }
        },
    ) {
        val postListViewModel = getViewModel<PostListViewModel>()
        val postListLazyListState = rememberLazyListState()
        val exploreViewModel = getViewModel<ExploreViewModel>(ExploreMviModelParams(otherInstance = ""))
        val exploreLazyListState = rememberLazyListState()
        val profileViewModel = getViewModel<ProfileMainViewModel>()
        val profileLoggedViewModel = getViewModel<ProfileLoggedViewModel>()
        val profileLoggedLazyListState = rememberLazyListState()
        val inboxViewModel = getViewModel<InboxViewModel>()
        val settingsViewModel = getViewModel<SettingsViewModel>()
        val settingsScrollState = rememberScrollState()
        val bookmarksViewModel =
            getViewModel<FilteredContentsViewModel>(
                FilteredContentsMviModelParams(FilteredContentsType.Bookmarks.toInt()),
            )
        val bookmarksLazyListState = rememberLazyListState()
        NavHost(
            navController = bottomNavController,
            startDestination = TabNavigationSection.Home,
        ) {
            composable<TabNavigationSection.Home> {
                HomeTab(
                    model = postListViewModel,
                    lazyListState = postListLazyListState,
                )
            }
            composable<TabNavigationSection.Explore> {
                ExploreTab(
                    model = exploreViewModel,
                    lazyListState = exploreLazyListState,
                )
            }
            composable<TabNavigationSection.Profile> {
                ProfileTab(
                    model = profileViewModel,
                    loggedModel = profileLoggedViewModel,
                    loggedLazyListState = profileLoggedLazyListState,
                )
            }
            composable<TabNavigationSection.Inbox> {
                InboxTab(model = inboxViewModel)
            }
            composable<TabNavigationSection.Settings> {
                SettingsTab(
                    model = settingsViewModel,
                    scrollState = settingsScrollState,
                )
            }
            composable<TabNavigationSection.Bookmarks> {
                BookmarksTab(
                    model = bookmarksViewModel,
                    lazyListState = bookmarksLazyListState,
                )
            }
        }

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
