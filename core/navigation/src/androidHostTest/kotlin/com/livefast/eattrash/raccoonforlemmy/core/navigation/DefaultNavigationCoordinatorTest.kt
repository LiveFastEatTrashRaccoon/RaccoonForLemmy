package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.core.testutils.DispatcherTestRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNavigationCoordinatorTest {
    @get:Rule
    val dispatcherRule = DispatcherTestRule()

    private val rootAdapter =
        mockk<NavigationAdapter>(relaxUnitFun = true) {
            every { canPop } returns MutableStateFlow(false)
        }
    private val bottomAdapter =
        mockk<BottomNavigationAdapter>(relaxUnitFun = true) {
            every { currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        }
    private val navigationAdapterFactory =
        mockk<NavigationAdapterFactory> {
            every { create(any()) } returns rootAdapter
        }
    private val bottomNavigationAdapterFactory =
        mockk<BottomNavigationAdapterFactory> {
            every { create(any()) } returns bottomAdapter
        }

    private val sut =
        DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = dispatcherRule.dispatcher,
        )

    @Test
    fun whenSetBottomNavigationSection_thenValueIsUpdated() = runTest {
        every { bottomAdapter.currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        sut.setupBottomNavigationAdapter(backStack)

        sut.setBottomNavigationSection(TabNavigationSection.Profile)

        verify { bottomAdapter.navigate(TabNavigationSection.Profile) }
    }

    @Test
    fun whenSetBottomNavigationSectionTwice_thenOnDoubleTabSelectionTriggered() = runTest {
        every { bottomAdapter.currentSection } returns MutableStateFlow(TabNavigationSection.Profile)
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Profile)
        sut.setupBottomNavigationAdapter(backStack)

        launch {
            delay(DELAY)
            sut.setBottomNavigationSection(TabNavigationSection.Profile)
        }

        sut.onDoubleTabSelection.test {
            val section = awaitItem()
            assertEquals(TabNavigationSection.Profile, section)
        }
        verify(exactly = 0) { bottomAdapter.navigate(any()) }
    }

    @Test
    fun givenNavigatorCanPop_whenRootNavigatorSet_thenCanPopIsUpdated() = runTest {
        val initial = sut.canPop.value
        assertFalse(initial)
        every { rootAdapter.canPop } returns MutableStateFlow(true)
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)

        sut.setupRootNavigationAdapter(backStack)

        val value = sut.canPop.value
        assertTrue(value)
    }

    @Test
    fun whenSubmitDeeplink_thenValueIsEmitted() = runTest {
        val url = "deeplink-url"
        sut.submitDeeplink(url)

        sut.deepLinkUrl.test {
            val value = awaitItem()
            assertEquals(url, value)
        }
    }

    @Test
    fun whenSetInboxUnread_thenValueIsUpdated() = runTest {
        val count = 5
        sut.setInboxUnread(count)
        val value = sut.inboxUnread.value
        assertEquals(count, value)
    }

    @Test
    fun whenSetExitMessageVisible_thenValueIsUpdated() = runTest {
        val initial = sut.exitMessageVisible.value
        assertFalse(initial)

        sut.setExitMessageVisible(true)
        val value = sut.exitMessageVisible.value
        assertTrue(value)
    }

    @Test
    fun whenPushScreen_thenInteractionsAreAsExpected() = runTest {
        val destination = Destination.WebInternal(url = "www.example.com")
        every { rootAdapter.canPop } returns MutableStateFlow(true)
        val backStack = NavBackStack<NavKey>(Destination.Main)
        sut.setupRootNavigationAdapter(backStack)

        launch {
            sut.push(destination)
        }
        delay(DELAY)

        val canPop = sut.canPop.value
        assertTrue(canPop)
        verify {
            rootAdapter.navigate(destination)
        }
    }

    @Test
    fun whenReplaceScreen_thenInteractionsAreAsExpected() = runTest {
        val destination = Destination.WebInternal(url = "www.example.com")
        val backStack = NavBackStack<NavKey>(Destination.Main)
        sut.setupRootNavigationAdapter(backStack)

        sut.replace(destination)

        verify {
            rootAdapter.navigate(destination, replaceTop = true)
        }
    }

    @Test
    fun whenPopScreen_thenInteractionsAreAsExpected() = runTest {
        every { rootAdapter.canPop } returns MutableStateFlow(false)
        val backStack = NavBackStack<NavKey>(Destination.Main)
        sut.setupRootNavigationAdapter(backStack)

        launch {
            sut.pop()
        }
        advanceTimeBy(DELAY)

        val canPop = sut.canPop.value
        assertFalse(canPop)
        verify {
            rootAdapter.pop()
        }
    }

    @Test
    fun whenShowSideMenu_thenInteractionsAreAsExpected() = runTest {
        val content = @Composable {}
        launch {
            delay(DELAY)
            sut.openSideMenu(content)
        }

        sut.sideMenuEvents.test {
            val item = awaitItem()
            assertEquals(SideMenuEvents.Open(content), item)
        }
    }

    @Test
    fun givenAlreadyOpen_whenShowSideMenu_thenInteractionsAreAsExpected() = runTest {
        val content = @Composable {}
        launch {
            delay(DELAY)
            sut.openSideMenu(content)
            sut.openSideMenu(content)
        }

        sut.sideMenuEvents.test {
            val item = awaitItem()
            assertEquals(SideMenuEvents.Open(content), item)
            expectNoEvents()
        }
    }

    @Test
    fun whenCloseSideMenu_thenInteractionsAreAsExpected() = runTest {
        val content = @Composable {}
        sut.openSideMenu(content)
        launch {
            delay(DELAY)
            sut.closeSideMenu()
        }

        sut.sideMenuEvents.test {
            val item = awaitItem()
            assertEquals(SideMenuEvents.Close, item)
        }
    }

    @Test
    fun whenSubmitComposeEvent_thenInteractionsAreAsExpected() = runTest {
        launch {
            delay(DELAY)
            sut.submitComposeEvent(ComposeEvent.WithText("text"))
        }

        sut.composeEvents.test {
            val item = awaitItem()
            assertEquals(ComposeEvent.WithText("text"), item)
        }
    }

    @Test
    fun whenShowGlobalMessage_thenInteractionsAreAsExpected() = runTest {
        val message = "test message"
        launch {
            delay(DELAY)
            sut.showGlobalMessage(message)
        }

        sut.globalMessage.test {
            val item = awaitItem()
            assertEquals(message, item)
        }
    }

    @Test
    fun whenPopUntilRoot_thenInteractionsAreAsExpected() = runTest {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        sut.setupRootNavigationAdapter(backStack)

        sut.popUntilRoot()

        verify {
            rootAdapter.popUntilRoot()
        }
    }

    companion object {
        private val DELAY = 250.milliseconds
    }
}
