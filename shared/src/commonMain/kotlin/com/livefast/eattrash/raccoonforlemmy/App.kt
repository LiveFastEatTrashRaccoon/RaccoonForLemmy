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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.AppTheme
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.DraggableSideMenu
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.Destination
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.SideMenuEvents
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.di.RootGraph
import com.livefast.eattrash.raccoonforlemmy.main.RootMviModel
import com.livefast.eattrash.raccoonforlemmy.main.RootViewModel
import com.livefast.eattrash.raccoonforlemmy.navigation.getEntryProvider
import com.livefast.eattrash.raccoonforlemmy.unit.drawer.content.ModalDrawerContent
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val DEEP_LINK_DEBOUNCE = 750.milliseconds
private val SIDE_MENU_CLOSE_DELAY = 250.milliseconds

@OptIn(FlowPreview::class, ExperimentalComposeUiApi::class)
@Composable
fun App(rootGraph: RootGraph, onLoadingFinished: () -> Unit = {}) {
    val uiDeps = rootGraph.uiDeps
    val themeRepository = uiDeps.themeRepository
    val navigationCoordinator = uiDeps.navigationCoordinator
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerCoordinator = uiDeps.drawerCoordinator
    val drawerGesturesEnabled by drawerCoordinator.gesturesEnabled.collectAsStateWithLifecycle()
    val mainRouter = uiDeps.mainRouter
    var screenWidth by remember { mutableStateOf(0f) }
    var sideMenuContent by remember { mutableStateOf<@Composable (() -> Unit)?>(null) }
    val sideMenuOpened by navigationCoordinator.sideMenuOpened.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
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

    LaunchedEffect(navigationCoordinator, backStack) {
        navigationCoordinator.setupRootNavigationAdapter(backStack)
    }

    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.deepLinkUrl
            .debounce(DEEP_LINK_DEBOUNCE)
            .filterNotNull()
            .onEach { uri ->
                customUriHandler.openUri(uri = uri, allowOpenExternal = false)
            }.launchIn(this)
        navigationCoordinator.sideMenuEvents
            .onEach { evt ->
                when (evt) {
                    is SideMenuEvents.Open -> {
                        sideMenuContent = evt.content
                    }

                    SideMenuEvents.Close -> {
                        delay(SIDE_MENU_CLOSE_DELAY)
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
        val model: RootMviModel = metroViewModel<RootViewModel>()
        val uiState by model.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(uiState.isInitialized) {
            if (uiState.isInitialized) {
                onLoadingFinished()
            }
        }

        ProvideAppCompositionLocals(
            uiDeps = uiDeps,
            lang = uiState.lang,
            fontScale = uiState.uiFontScale,
            uriHandler = customUriHandler,
        ) {
            AppTheme(
                repository = themeRepository,
                barColorProvider = uiDeps.barColorProvider,
                colorSchemeProvider = uiDeps.colorSchemeProvider,
                useDynamicColors = uiState.useDynamicColors,
                barTheme = uiState.currentSettings.systemBarTheme.toUiBarTheme(),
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
                    val drawerOpened by drawerCoordinator.drawerOpened.collectAsStateWithLifecycle()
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
