package com.livefast.eattrash.raccoonforlemmy.core.architecture

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Default implementation of [MviDelegate].
 *
 * @param initialState initial UI state
 */
class DefaultMviDelegate<Intent, State, Effect>(initialState: State) : MviDelegate<Intent, State, Effect> {
    override val uiState = MutableStateFlow(initialState)
    override val effects = MutableSharedFlow<Effect>()
    private val mutex = Mutex()

    override suspend fun emitEffect(value: Effect) {
        effects.emit(value)
    }

    override suspend fun updateState(block: (State) -> State) {
        mutex.withLock {
            uiState.update { block(uiState.value) }
        }
    }

    override fun reduce(intent: Intent) = Unit
}
