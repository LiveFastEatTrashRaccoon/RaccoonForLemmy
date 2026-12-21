package com.livefast.eattrash.raccoonforlemmy.core.utils.debug

import co.touchlab.kermit.Logger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultLogInitializerTest {
    private val originalWriters = Logger.config.logWriterList

    private val sut = DefaultLogInitializer()

    @AfterTest
    fun teardown() {
        Logger.setLogWriters(originalWriters)
    }

    @Test
    fun `given debug true when initialize then configures platform log writer`() {
        sut.initialize(isDebug = true)

        assertEquals(1, Logger.config.logWriterList.size)
    }

    @Test
    fun `given debug false when initialize then clears log writers`() {
        sut.initialize(isDebug = false)

        assertTrue(Logger.config.logWriterList.isEmpty())
    }
}
