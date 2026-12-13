package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import app.cash.turbine.test
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNavigationCoordinatorTest {
    private val dispatcher = UnconfinedTestDispatcher()

    private val rootAdapter =
        mock<NavigationAdapter>(MockMode.autoUnit) {
            every { canPop } returns MutableStateFlow(false)
        }
    private val bottomAdapter =
        mock<BottomNavigationAdapter>(MockMode.autoUnit) {
            every { currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        }
    private val navigationAdapterFactory =
        mock<NavigationAdapterFactory> {
            every { create(any()) } returns rootAdapter
        }
    private val bottomNavigationAdapterFactory =
        mock<BottomNavigationAdapterFactory> {
            every { create(any()) } returns bottomAdapter
        }

    private val sut =
        DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = dispatcher,
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when set bottom navigation section then value is updated`() = runTest {
        every { bottomAdapter.currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        sut.setupBottomNavigationAdapter(backStack)

        sut.setBottomNavigationSection(TabNavigationSection.Profile)

        verify { bottomAdapter.navigate(TabNavigationSection.Profile) }
    }

    @Test
    fun `when set bottom navigation section twice then on Double tab selection triggered`() = runTest {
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
        verify(VerifyMode.not) { bottomAdapter.navigate(any()) }
    }

    @Test
    fun `given navigator can pop when root navigator set then can pop is updated`() = runTest {
        val initial = sut.canPop.value
        assertFalse(initial)
        every { rootAdapter.canPop } returns MutableStateFlow(true)
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)

        sut.setupRootNavigationAdapter(backStack)

        val value = sut.canPop.value
        assertTrue(value)
    }

    @Test
    fun `when submit deeplink then value is emitted`() = runTest {
        val url = "deeplink-url"
        sut.submitDeeplink(url)

        sut.deepLinkUrl.test {
            val value = awaitItem()
            assertEquals(url, value)
        }
    }

    @Test
    fun `when set inbox unread then value is updated`() = runTest {
        val count = 5
        sut.setInboxUnread(count)
        val value = sut.inboxUnread.value
        assertEquals(count, value)
    }

    @Test
    fun `when set exit message visible then value is updated`() = runTest {
        val initial = sut.exitMessageVisible.value
        assertFalse(initial)

        sut.setExitMessageVisible(true)
        val value = sut.exitMessageVisible.value
        assertTrue(value)
    }

    @Test
    fun `when push screen then interactions are as expected`() = runTest {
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
    fun `when replace screen then interactions are as expected`() = runTest {
        val destination = Destination.WebInternal(url = "www.example.com")
        val backStack = NavBackStack<NavKey>(Destination.Main)
        sut.setupRootNavigationAdapter(backStack)

        sut.replace(destination)

        verify {
            rootAdapter.navigate(destination, replaceTop = true)
        }
    }

    @Test
    fun `when pop screen then interactions are as expected`() = runTest {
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
    fun `when show side menu then interactions are as expected`() = runTest {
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
    fun `given already open when show side menu then interactions are as expected`() = runTest {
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
    fun `when close side menu then interactions are as expected`() = runTest {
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
    fun `when submit compose event then interactions are as expected`() = runTest {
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
    fun `when show global message then interactions are as expected`() = runTest {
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
    fun `when pop until root then interactions are as expected`() = runTest {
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
