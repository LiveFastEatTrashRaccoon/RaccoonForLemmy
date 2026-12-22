package com.livefast.eattrash.raccoonforlemmy.core.architecture

/**
 * Delegate interface which exposes some utility functions to all [Mvi] implementors.
 *
 * @param Intent class of view intents
 * @param State class of UI state
 * @param Effect class of effects
 */
interface MviDelegate<Intent, State, Effect> : Mvi<Intent, State, Effect> {
    /**
     * Emit an effect (one-shot event).
     *
     * @param value Value
     */
    suspend fun emitEffect(value: Effect)

    /**
     * Update the UI state.
     *
     * @param block Block
     */
    suspend fun updateState(block: (State) -> State)
}
