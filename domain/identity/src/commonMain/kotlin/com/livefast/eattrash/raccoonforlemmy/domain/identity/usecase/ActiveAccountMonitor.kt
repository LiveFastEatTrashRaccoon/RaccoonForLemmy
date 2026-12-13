package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import kotlinx.coroutines.flow.StateFlow

interface ActiveAccountMonitor {
    val isReady: StateFlow<Boolean>

    fun start()

    suspend fun syncActiveAccount()

    suspend fun forceRefresh()
}
