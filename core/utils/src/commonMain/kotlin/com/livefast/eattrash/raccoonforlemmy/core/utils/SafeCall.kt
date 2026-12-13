package com.livefast.eattrash.raccoonforlemmy.core.utils

import kotlinx.coroutines.CancellationException

/**
 * Execute a [block] of code catching all exceptions but [CancellationException].
 *
 * @param block lambda to execute
 */
inline fun <T> safeCall(block: () -> T?): T? = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}

/**
 * Execute a [block] of code returning a result of type [T] catching all exceptions but [CancellationException].
 *
 * @param block lambda to execute returning [T]
 * @return result of the execution of block
 */
suspend inline fun <T> safeCallSuspend(block: suspend () -> T?): T? = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}
