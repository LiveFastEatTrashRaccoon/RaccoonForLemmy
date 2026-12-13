package com.livefast.eattrash.raccoonforlemmy.core.notifications

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNotificationCenterTest {
    private val dispatcher = UnconfinedTestDispatcher()

    private val sut =
        DefaultNotificationCenter(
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
    fun `given subscription when send event then event is received just once`() = runTest {
        launch {
            sut.send(NotificationCenterEvent.Logout)
        }

        sut.subscribe(NotificationCenterEvent.Logout::class).test {
            val evt = awaitItem()
            assertEquals(NotificationCenterEvent.Logout, evt)
        }

        sut.subscribe(NotificationCenterEvent.Logout::class).test {
            expectNoEvents()
        }
    }
}
