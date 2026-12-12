package com.livefast.eattrash.raccoonforlemmy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toCommentBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toPostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.AppTheme
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.DraggableSideMenu
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.ComposeEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.Destination
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.SideMenuEvents
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInts
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.di.RootGraph
import com.livefast.eattrash.raccoonforlemmy.navigation.getEntryProvider
import com.livefast.eattrash.raccoonforlemmy.unit.drawer.content.ModalDrawerContent
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalComposeUiApi::class)
@Composable
fun App(rootGraph: RootGraph, onLoadingFinished: () -> Unit = {}) {
    val uiDeps = rootGraph.uiDeps
    val accountRepository = uiDeps.accountRepository
    val settingsRepository = uiDeps.settingsRepository
    val appColorRepository = uiDeps.appColorRepository
    val settings by settingsRepository.currentSettings.collectAsState()
    var hasBeenInitialized by remember { mutableStateOf(false) }
    val apiConfigurationRepository = uiDeps.apiConfigurationRepository
    val themeRepository = uiDeps.themeRepository
    val useDynamicColors by themeRepository.dynamicColors.collectAsState()
    val uiFontScale by themeRepository.uiFontScale.collectAsState()
    val navigationCoordinator = uiDeps.navigationCoordinator
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerCoordinator = uiDeps.drawerCoordinator
    val drawerGesturesEnabled by drawerCoordinator.gesturesEnabled.collectAsState()
    val mainRouter = uiDeps.mainRouter
    val l10nManager = uiDeps.l10nManager
    val langState by l10nManager.lang.collectAsState()
    var screenWidth by remember { mutableStateOf(0f) }
    var sideMenuContent by remember { mutableStateOf<@Composable (() -> Unit)?>(null) }
    val sideMenuOpened by navigationCoordinator.sideMenuOpened.collectAsState()
    val scope = rememberCoroutineScope()
    val subscriptionsCache = rootGraph.subscriptionsCache
    val appConfigStore = uiDeps.appConfigStore
    val bottomNavItemsRepository = uiDeps.bottomNavItemsRepository
    val fallbackUriHandler = LocalUriHandler.current
    val customUriHandler =
        remember(uiDeps, fallbackUriHandler) {
            uiDeps.getCustomUriHandler(fallbackUriHandler)
        }
    val backStack =
        rememberNavBackStack(
            configuration = Destination.SavedStateConfiguration,
            Destination.Main,
        )
    val drawerNavState = rememberNavigationEventState(NavigationEventInfo.None)
    val sideMenuNavState = rememberNavigationEventState(NavigationEventInfo.None)

    LaunchedEffect(settingsRepository) {
        val lastActiveAccount = accountRepository.getActive()
        val lastInstance = lastActiveAccount?.instance?.takeIf { it.isNotEmpty() }
        val accountId = lastActiveAccount?.id
        val currentSettings = settingsRepository.getSettings(accountId)
        val seedColor =
            if (currentSettings.randomThemeColor) {
                appColorRepository
                    .getRandomColor()
                    .toColor()
                    .toArgb()
            } else {
                currentSettings.customSeedColor
            }
        settingsRepository.changeCurrentSettings(currentSettings.copy(customSeedColor = seedColor))
        val bottomBarSections = bottomNavItemsRepository.get(accountId)
        settingsRepository.changeCurrentBottomBarSections(bottomBarSections.toInts())
        if (lastInstance != null) {
            apiConfigurationRepository.changeInstance(lastInstance)
        }

        subscriptionsCache.initialize()
        appConfigStore.initialize()

        hasBeenInitialized = true

        launch {
            delay(50.milliseconds)
            onLoadingFinished()
        }
    }

    LaunchedEffect(settings) {
        l10nManager.changeLanguage(settings.locale ?: "en")
        with(themeRepository) {
            changeUiTheme(settings.theme.toUiTheme())
            changeNavItemTitles(settings.navigationTitlesVisible)
            changeDynamicColors(settings.dynamicColors)
            changeCustomSeedColor(settings.customSeedColor?.let { Color(it) })
            changePostLayout(settings.postLayout.toPostLayout())
            changeContentFontScale(settings.contentFontScale)
            changeUiFontScale(settings.uiFontScale)
            changeUiFontFamily(settings.uiFontFamily.toUiFontFamily())
            changeContentFontFamily(settings.contentFontFamily.toUiFontFamily())
            changeUpVoteColor(settings.upVoteColor?.let { Color(it) })
            changeDownVoteColor(settings.downVoteColor?.let { Color(it) })
            changeReplyColor(settings.replyColor?.let { Color(it) })
            changeSaveColor(settings.saveColor?.let { Color(it) })
            changeCommentBarTheme(settings.commentBarTheme.toCommentBarTheme())
        }
    }

    LaunchedEffect(navigationCoordinator, backStack) {
        navigationCoordinator.setupRootNavigationAdapter(backStack)
    }

    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.deepLinkUrl
            .debounce(750)
            .filterNotNull()
            .onEach { uri ->
                customUriHandler.openUri(uri = uri, allowOpenExternal = false)
            }.launchIn(this)
        navigationCoordinator.composeEvents
            .debounce(750)
            .onEach { event ->
                when (event) {
                    is ComposeEvent.WithText ->
                        mainRouter.openCreatePost(
                            initialText = event.text,
                            forceCommunitySelection = true,
                        )

                    is ComposeEvent.WithUrl ->
                        mainRouter.openCreatePost(
                            initialUrl = event.url,
                            forceCommunitySelection = true,
                        )

                    else -> Unit
                }
            }.launchIn(this)
        navigationCoordinator.sideMenuEvents
            .onEach { evt ->
                when (evt) {
                    is SideMenuEvents.Open -> {
                        sideMenuContent = evt.content
                    }

                    SideMenuEvents.Close -> {
                        delay(250.milliseconds)
                        sideMenuContent = null
                    }
                }
            }.launchIn(this)
    }

    LaunchedEffect(drawerCoordinator) {
        // centralizes the information about drawer opening
        snapshotFlow {
            drawerState.isClosed
        }.onEach { closed ->
            drawerCoordinator.changeDrawerOpened(!closed)
        }.launchIn(this)

        drawerCoordinator.events
            .onEach { evt ->
                when (evt) {
                    DrawerEvent.Toggle -> {
                        drawerState.apply {
                            launch {
                                if (isClosed) {
                                    open()
                                } else {
                                    close()
                                }
                            }
                        }
                    }

                    DrawerEvent.Close -> {
                        drawerState.apply {
                            launch {
                                if (!isClosed) {
                                    close()
                                }
                            }
                        }
                    }

                    is DrawerEvent.OpenCommunity -> {
                        mainRouter.openCommunityDetail(community = evt.community)
                    }

                    is DrawerEvent.OpenMultiCommunity -> {
                        evt.community.id?.also { id ->
                            mainRouter.openMultiCommunity(id)
                        }
                    }

                    else -> Unit
                }
            }.launchIn(this)
    }

    CompositionLocalProvider(
        LocalMetroViewModelFactory provides rootGraph.metroViewModelFactory,
    ) {
        ProvideAppCompositionLocals(
            uiDeps = uiDeps,
            lang = langState,
            fontScale = uiFontScale,
            uriHandler = customUriHandler,
        ) {
            AppTheme(
                repository = themeRepository,
                barColorProvider = uiDeps.barColorProvider,
                colorSchemeProvider = uiDeps.colorSchemeProvider,
                useDynamicColors = useDynamicColors,
                barTheme = settings.systemBarTheme.toUiBarTheme(),
            ) {
                ModalNavigationDrawer(
                    modifier =
                    Modifier
                        .fillMaxSize()
                        .onGloballyPositioned {
                            screenWidth = it.size.toSize().width
                        },
                    drawerState = drawerState,
                    gesturesEnabled = drawerGesturesEnabled,
                    drawerContent = {
                        ModalDrawerSheet {
                            ModalDrawerContent()
                        }
                    },
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigationCoordinator.pop() },
                        entryDecorators =
                            listOf(
                                rememberSaveableStateHolderNavEntryDecorator(),
                                rememberViewModelStoreNavEntryDecorator(),
                            ),
                        entryProvider = remember { getEntryProvider() },
                    )
                    val drawerOpened by drawerCoordinator.drawerOpened.collectAsState()
                    NavigationBackHandler(
                        state = drawerNavState,
                        isBackEnabled = drawerOpened,
                        onBackCompleted = {
                            scope.launch {
                                drawerCoordinator.toggleDrawer()
                            }
                        },
                    )
                }

                // scrim for draggable side menu
                AnimatedVisibility(
                    modifier = Modifier.fillMaxSize(),
                    visible = sideMenuOpened,
                ) {
                    Surface(
                        modifier =
                        Modifier
                            .onClick(
                                onClick = {
                                    navigationCoordinator.closeSideMenu()
                                },
                            ),
                        color = DrawerDefaults.scrimColor,
                    ) {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }

                // draggable side menu
                DraggableSideMenu(
                    availableWidth = screenWidth.toLocalDp(),
                    opened = sideMenuOpened,
                    onDismiss = {
                        navigationCoordinator.closeSideMenu()
                    },
                    content = {
                        sideMenuContent?.invoke()
                    },
                )
                NavigationBackHandler(
                    state = sideMenuNavState,
                    isBackEnabled = sideMenuOpened,
                    onBackCompleted = {
                        navigationCoordinator.closeSideMenu()
                    },
                )
            }
        }
    }
}
