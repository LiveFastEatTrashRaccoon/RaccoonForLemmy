package com.livefast.eattrash.raccoonforlemmy.core.utils.zombiemode

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultZombieModeHelperTest {
    private val sut =
        DefaultZombieModeHelper(
            dispatcher = Dispatchers.Default,
        )
    private val interval = 1.seconds

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when start then index is as expected`() = runTest {
        sut.start(initialValue = 0, interval = interval)
        sut.index.test {
            val i0 = awaitItem()
            assertEquals(0, i0)
            advanceTimeBy(2.seconds)
            val i1 = awaitItem()
            assertEquals(1, i1)
        }
    }

    @Test
    fun `when pause then index is as expected`() = runTest {
        sut.start(initialValue = 0, interval = interval)
        sut.index.test {
            val i0 = awaitItem()
            assertEquals(0, i0)
            sut.pause()
            val i1 = awaitItem()
            assertEquals(-1, i1)
            expectNoEvents()
        }
    }
}
