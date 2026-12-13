package com.livefast.eattrash.raccoonforlemmy.core.navigation

import app.cash.turbine.test
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultDrawerCoordinatorTest {
    private val sut = DefaultDrawerCoordinator()

    @Test
    fun `when toggled then event is emitted`() = runTest {
        launch {
            sut.toggleDrawer()
        }

        sut.events.test {
            val evt = awaitItem()
            assertEquals(DrawerEvent.Toggle, evt)
        }
    }

    @Test
    fun `when closed then event is emitted`() = runTest {
        launch {
            sut.closeDrawer()
        }

        sut.events.test {
            val evt = awaitItem()
            assertEquals(DrawerEvent.Close, evt)
        }
    }

    @Test
    fun `when set gestures enabled then state is updated`() = runTest {
        val initial = sut.gesturesEnabled.value
        assertTrue(initial)

        sut.setGesturesEnabled(false)

        val value = sut.gesturesEnabled.value
        assertFalse(value)
    }

    @Test
    fun `when send event then event is emitted`() = runTest {
        val community = CommunityModel(id = 0, name = "test")
        launch {
            sut.sendEvent(DrawerEvent.OpenCommunity(community))
        }
        sut.events.test {
            val evt = awaitItem()
            assertEquals(DrawerEvent.OpenCommunity(community), evt)
        }
    }
}
