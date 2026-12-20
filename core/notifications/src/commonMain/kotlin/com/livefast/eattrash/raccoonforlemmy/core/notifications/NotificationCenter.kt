package com.livefast.eattrash.raccoonforlemmy.core.notifications

import kotlinx.coroutines.flow.Flow
import kotlin.reflect.KClass

/**
 * Utility to publish and subscribe for broadcast notifications.
 */
interface NotificationCenter {
    fun send(event: NotificationCenterEvent)

    fun <T : NotificationCenterEvent> subscribe(clazz: KClass<T>): Flow<T>
}
