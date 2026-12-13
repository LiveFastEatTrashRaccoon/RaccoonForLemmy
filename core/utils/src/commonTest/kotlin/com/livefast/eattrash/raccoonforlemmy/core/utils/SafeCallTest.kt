package com.livefast.eattrash.raccoonforlemmy.core.utils

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SafeCallTest {
    @Test
    fun `given successful block when safeCall then returns value`() {
        val result = safeCall { 42 }

        assertEquals(42, result)
    }

    @Test
    fun `given null returning block when safeCall then returns null`() {
        val result = safeCall<Int> { null }

        assertNull(result)
    }

    @Test
    fun `given failing block when safeCall then returns null`() {
        val result =
            safeCall<Int> {
                error("failure")
            }

        assertNull(result)
    }

    @Test
    fun `given cancellation exception when safeCall then rethrows`() {
        assertFailsWith<CancellationException> {
            safeCall<Int> {
                throw CancellationException("cancelled")
            }
        }
    }

    @Test
    fun `given successful suspend block when safeCallSuspend then returns value`() = runTest {
        val result =
            safeCallSuspend {
                yield()
                "ok"
            }

        assertEquals("ok", result)
    }

    @Test
    fun `given null returning suspend block when safeCallSuspend then returns null`() = runTest {
        val result =
            safeCallSuspend<String> {
                yield()
                null
            }

        assertNull(result)
    }

    @Test
    fun `given failing suspend block when safeCallSuspend then returns null`() = runTest {
        val result =
            safeCallSuspend<String> {
                yield()
                error("failure")
            }

        assertNull(result)
    }

    @Test
    fun `given cancellation exception when safeCallSuspend then rethrows`() = runTest {
        assertFailsWith<CancellationException> {
            safeCallSuspend<String> {
                yield()
                throw CancellationException("cancelled")
            }
        }
    }
}
