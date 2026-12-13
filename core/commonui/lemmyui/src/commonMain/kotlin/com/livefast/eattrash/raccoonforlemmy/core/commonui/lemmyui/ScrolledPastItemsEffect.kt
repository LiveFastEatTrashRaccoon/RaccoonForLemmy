package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel

private data class VisibleLayout(val firstVisibleIndex: Int, val visibleEntries: List<VisibleEntry>) {
    companion object {
        val EMPTY = VisibleLayout(
            firstVisibleIndex = 0,
            visibleEntries = emptyList(),
        )
    }
}

private data class VisibleEntry(val index: Int, val key: Any)

/**
 * Key identifying a post in a lazy list. It includes the last update date so that the item is recreated when
 * the post is edited.
 */
fun PostModel.toLazyListKey(): String {
    val lastChangeDate = updateDate ?: publishDate
    return id.toString() + lastChangeDate
}

/**
 * Invokes [onItemScrolledPast] for each of [items] that leaves the viewport of [lazyListState] through its
 * top edge.
 */
@Composable
fun <T> ScrolledPastItemsEffect(
    lazyListState: LazyListState,
    items: List<T>,
    key: (T) -> Any,
    enabled: Boolean = true,
    onItemScrolledPast: (T) -> Unit,
) {
    val currentItems by rememberUpdatedState(items)
    val currentKey by rememberUpdatedState(key)
    val currentOnItemScrolledPast by rememberUpdatedState(onItemScrolledPast)
    LaunchedEffect(lazyListState, enabled) {
        if (!enabled) {
            return@LaunchedEffect
        }

        var previousLayout = VisibleLayout.EMPTY
        snapshotFlow { lazyListState.toVisibleLayout() }
            .collect { currentLayout ->
                val scrolledPastKeys = findScrolledPastKeys(previous = previousLayout, current = currentLayout)
                previousLayout = currentLayout
                if (scrolledPastKeys.isEmpty()) {
                    return@collect
                }

                val itemsByKey = currentItems.associateBy(currentKey)
                for (scrolledPastKey in scrolledPastKeys) {
                    val item = itemsByKey[scrolledPastKey] ?: continue
                    currentOnItemScrolledPast(item)
                }
            }
    }
}

private fun LazyListState.toVisibleLayout(): VisibleLayout {
    val visibleEntries =
        layoutInfo.visibleItemsInfo.map { info ->
            VisibleEntry(
                index = info.index,
                key = info.key,
            )
        }
    return VisibleLayout(
        firstVisibleIndex = firstVisibleItemIndex,
        visibleEntries = visibleEntries,
    )
}

/** Keys of the entries that were visible in [previous] and have since left the viewport through its top edge */
private fun findScrolledPastKeys(previous: VisibleLayout, current: VisibleLayout): List<Any> {
    val currentlyVisibleKeys = current.visibleEntries.map {
        it.key
    }.toSet()
    return previous.visibleEntries
        .filter { entry ->
            val isAboveViewport = entry.index < current.firstVisibleIndex
            val isNoLongerVisible = entry.key !in currentlyVisibleKeys
            isAboveViewport && isNoLongerVisible
        }.map { it.key }
}
