package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPostLastSeenDateRepository(
    private val keyStore: TemporaryKeyStore,
    private val serializer: LongToLongMapSerializer,
) : PostLastSeenDateRepository {
    override suspend fun get(postId: Long): Long? {
        val map =
            keyStore.get(SETTINGS_KEY, emptyList()).let {
                serializer.deserializeMap(it)
            }
        return map[postId]
    }

    override suspend fun save(postId: Long, timestamp: Long) {
        val map =
            keyStore.get(SETTINGS_KEY, emptyList()).let {
                serializer.deserializeMap(it)
            }
        map[postId] = timestamp
        val newValue = serializer.serializeMap(map)
        keyStore.save(SETTINGS_KEY, newValue)
    }

    override suspend fun clear() {
        keyStore.remove(SETTINGS_KEY)
    }

    companion object {
        private const val SETTINGS_KEY = "postLastSeenDate"
    }
}
