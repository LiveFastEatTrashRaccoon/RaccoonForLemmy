package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSortSerializer : SortSerializer {
    override fun deserializeMap(list: List<String>): MutableMap<String, Int> = list
        .mapNotNull {
            it.split(":").takeIf { e -> e.size == 2 }?.let { e -> e[0] to e[1] }
        }.let { pairs ->
            val res = mutableMapOf<String, Int>()
            for (pair in pairs) {
                res[pair.first] = pair.second.toInt()
            }
            res
        }

    override fun serializeMap(map: Map<String, Int>): List<String> = map.map { e ->
        buildString {
            append(e.key)
            append(":")
            append(e.value)
        }
    }
}
