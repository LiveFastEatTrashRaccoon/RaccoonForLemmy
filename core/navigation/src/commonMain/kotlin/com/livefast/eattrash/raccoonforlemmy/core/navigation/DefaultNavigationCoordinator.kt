package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultNavigationCoordinator(
    private val navigationAdapterFactory: NavigationAdapterFactory,
    private val bottomNavigationAdapterFactory: BottomNavigationAdapterFactory,
    dispatcher: CoroutineDispatcher = Dispatchers.Main,
) : NavigationCoordinator {
    override val currentSection = MutableStateFlow<TabNavigationSection?>(null)
    override val onDoubleTabSelection = MutableSharedFlow<TabNavigationSection>()
    override val deepLinkUrl = MutableSharedFlow<String>()
    override val composeEvents = MutableSharedFlow<ComposeEvent>()
    override val inboxUnread = MutableStateFlow(0)
    override val canPop = MutableStateFlow(false)
    override val exitMessageVisible = MutableStateFlow(false)
    override val sideMenuEvents = MutableSharedFlow<SideMenuEvents>()
    override val sideMenuOpened = MutableStateFlow(false)
    override val globalMessage = MutableSharedFlow<String>()
    override val showBottomBarRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private var connection: NestedScrollConnection? = null
    private var rootNavAdapter: NavigationAdapter? = null
    private var bottomNavAdapter: BottomNavigationAdapter? = null
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
    private var updateBottomNavigationSectionJob: Job? = null
    private var updateCanPopJob: Job? = null

    companion object {
        private val DEEP_LINK_DELAY = 500.milliseconds
    }

    override fun setupRootNavigationAdapter(backStack: NavBackStack<NavKey>) {
        val adapter = navigationAdapterFactory.create(backStack)
        rootNavAdapter = adapter
        canPop.update { adapter.canPop.value }
        updateCanPopJob?.cancel()
        updateCanPopJob =
            adapter.canPop
                .onEach { newValue ->
                    canPop.update { newValue }
                }.launchIn(scope)
    }

    override fun setupBottomNavigationAdapter(backStack: NavBackStack<NavKey>) {
        val adapter = bottomNavigationAdapterFactory.create(backStack)
        bottomNavAdapter = adapter
        currentSection.update { adapter.currentSection.value }
        updateBottomNavigationSectionJob?.cancel()
        updateBottomNavigationSectionJob =
            adapter.currentSection
                .onEach { newValue ->
                    currentSection.update { newValue }
                }.launchIn(scope)
    }

    override fun setBottomBarScrollConnection(value: NestedScrollConnection?) {
        connection = value
    }

    override fun getBottomBarScrollConnection() = connection

    override fun showBottomBar() {
        showBottomBarRequests.tryEmit(Unit)
    }

    override fun setBottomNavigationSection(section: TabNavigationSection) {
        val old = currentSection.value
        if (old == section) {
            scope.launch {
                onDoubleTabSelection.emit(section)
            }
        } else {
            bottomNavAdapter?.navigate(section)
        }
    }

    override fun submitDeeplink(url: String) {
        scope.launch {
            delay(DEEP_LINK_DELAY)
            safeCallSuspend {
                ensureActive()
                deepLinkUrl.emit(url)
            }
        }
    }

    override fun submitComposeEvent(event: ComposeEvent) {
        scope.launch {
            delay(DEEP_LINK_DELAY)
            safeCallSuspend {
                ensureActive()
                composeEvents.emit(event)
            }
        }
    }

    override fun setInboxUnread(count: Int) {
        inboxUnread.value = count
    }

    override fun replace(destination: Destination) {
        closeSideMenu()
        rootNavAdapter?.navigate(destination, replaceTop = true)
    }

    override fun push(destination: Destination) {
        closeSideMenu()
        rootNavAdapter?.navigate(destination)
    }

    override fun pop() {
        rootNavAdapter?.pop()
    }

    override fun setExitMessageVisible(value: Boolean) {
        exitMessageVisible.value = value
    }

    override fun openSideMenu(content: @Composable () -> Unit) {
        if (!sideMenuOpened.value) {
            scope.launch {
                sideMenuEvents.emit(SideMenuEvents.Open(content))
                sideMenuOpened.value = true
            }
        }
    }

    override fun closeSideMenu() {
        if (sideMenuOpened.value) {
            scope.launch {
                sideMenuEvents.emit(SideMenuEvents.Close)
                sideMenuOpened.value = false
            }
        }
    }

    override fun showGlobalMessage(message: String, delay: Duration) {
        scope.launch {
            delay(delay)
            globalMessage.emit(message)
        }
    }

    override fun popUntilRoot() {
        rootNavAdapter?.popUntilRoot()
    }
}
