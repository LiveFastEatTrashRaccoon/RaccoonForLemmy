package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultDomainBlocklistRepository(private val keyStore: TemporaryKeyStore) : DomainBlocklistRepository {
    override suspend fun get(accountId: Long?): List<String> {
        val key = getKey(accountId)
        val res = keyStore.get(key, emptyList())
        return res.filter { it.isNotEmpty() }
    }

    override suspend fun update(accountId: Long?, items: List<String>) {
        val key = getKey(accountId)
        keyStore.save(key, items)
    }

    private fun getKey(accountId: Long?): String = buildString {
        append("DomainBlocklistRepository")
        if (accountId != null) {
            append(".")
            append(accountId)
        }
        append(".items")
    }
}
