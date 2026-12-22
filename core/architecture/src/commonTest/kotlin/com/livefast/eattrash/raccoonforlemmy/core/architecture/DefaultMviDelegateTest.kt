package com.livefast.eattrash.raccoonforlemmy.core.architecture

import app.cash.turbine.test
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultMviDelegateTest {
    private sealed interface TestIntent {
        data object Sample : TestIntent
    }

    private data class TestState(val count: Int = 0)

    private sealed interface TestEffect {
        data class Message(val value: String) : TestEffect
    }

    @Test
    fun `given initial state when created then uiState exposes initial value`() {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState = TestState(count = 42))

        assertEquals(TestState(count = 42), sut.uiState.value)
    }

    @Test
    fun `given delegate when updateState then uiState reflects updated value`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState = TestState())

        sut.uiState.test {
            assertEquals(TestState(count = 0), awaitItem())

            sut.updateState { it.copy(count = it.count + 1) }
            assertEquals(TestState(count = 1), awaitItem())

            sut.updateState { it.copy(count = it.count + 2) }
            assertEquals(TestState(count = 3), awaitItem())
        }
    }

    @Test
    fun `given delegate when concurrent updateState calls then all updates are preserved`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState = TestState())
        val iterations = 100

        val jobs =
            List(iterations) {
                launch {
                    sut.updateState { it.copy(count = it.count + 1) }
                }
            }
        jobs.forEach { it.join() }

        assertEquals(TestState(count = iterations), sut.uiState.value)
    }

    @Test
    fun `given delegate when emitEffect then collector receives effect`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState = TestState())

        sut.effects.test {
            sut.emitEffect(TestEffect.Message("hello"))
            assertEquals(TestEffect.Message("hello"), awaitItem())
        }
    }

    @Test
    fun `given delegate when reduce then state and effects are unchanged`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState = TestState(count = 1))

        sut.effects.test {
            sut.reduce(TestIntent.Sample)
            assertEquals(TestState(count = 1), sut.uiState.value)
            expectNoEvents()
        }
    }
}
