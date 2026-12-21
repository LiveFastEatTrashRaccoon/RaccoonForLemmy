package com.livefast.eattrash.raccoonforlemmy.core.utils.debug

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class DefaultLogFactoryTest {
    private data class LogEntry(
        val severity: Severity,
        val message: String,
        val tag: String,
        val throwable: Throwable?,
    )

    private val entries = mutableListOf<LogEntry>()
    private val originalWriters = Logger.config.logWriterList
    private val originalMinSeverity = Logger.config.minSeverity

    private val recordingWriter =
        object : LogWriter() {
            override fun log(
                severity: Severity,
                message: String,
                tag: String,
                throwable: Throwable?,
            ) {
                entries += LogEntry(severity, message, tag, throwable)
            }
        }

    private val sut = DefaultLogFactory()

    @BeforeTest
    fun setup() {
        entries.clear()
        Logger.setMinSeverity(Severity.Verbose)
        Logger.setLogWriters(listOf(recordingWriter))
    }

    @AfterTest
    fun teardown() {
        Logger.setLogWriters(originalWriters)
        Logger.setMinSeverity(originalMinSeverity)
    }

    @Test
    fun `given created log when v called then forwards verbose log with tag`() {
        val log = sut.create("test.tag")

        log.v { "verbose message" }

        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals(Severity.Verbose, entry.severity)
        assertEquals("verbose message", entry.message)
        assertEquals("test.tag", entry.tag)
        assertNull(entry.throwable)
    }

    @Test
    fun `given created log when d called then forwards debug log with tag`() {
        val log = sut.create("test.tag")

        log.d { "debug message" }

        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals(Severity.Debug, entry.severity)
        assertEquals("debug message", entry.message)
        assertEquals("test.tag", entry.tag)
        assertNull(entry.throwable)
    }

    @Test
    fun `given created log when i called then forwards info log with tag`() {
        val log = sut.create("test.tag")

        log.i { "info message" }

        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals(Severity.Info, entry.severity)
        assertEquals("info message", entry.message)
        assertEquals("test.tag", entry.tag)
        assertNull(entry.throwable)
    }

    @Test
    fun `given created log when w called then forwards warn log with tag`() {
        val log = sut.create("test.tag")

        log.w { "warn message" }

        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals(Severity.Warn, entry.severity)
        assertEquals("warn message", entry.message)
        assertEquals("test.tag", entry.tag)
        assertNull(entry.throwable)
    }

    @Test
    fun `given created log when e called with throwable then forwards error log with tag and throwable`() {
        val log = sut.create("test.tag")
        val error = IllegalStateException("boom")

        log.e(error) { "error message" }

        assertEquals(1, entries.size)
        val entry = entries.single()
        assertEquals(Severity.Error, entry.severity)
        assertEquals("error message", entry.message)
        assertEquals("test.tag", entry.tag)
        assertSame(error, entry.throwable)
    }
}
