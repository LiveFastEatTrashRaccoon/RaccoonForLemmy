package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

/**
 * Returns a new list where any [SearchResult.Post] matching [id] is updated by invoking [block].
 */
fun List<SearchResult>.updateMatchingPost(id: Long, block: (PostModel) -> PostModel): List<SearchResult> = map { item ->
    if (item is SearchResult.Post && item.model.id == id) {
        item.copy(model = block(item.model))
    } else {
        item
    }
}

/**
 * Returns a new list excluding any [SearchResult.Post] matching [id].
 */
fun List<SearchResult>.removeMatchingPost(id: Long): List<SearchResult> =
    filterNot { item -> item is SearchResult.Post && item.model.id == id }

/**
 * Returns a new list where any [SearchResult.Comment] matching [id] is updated by invoking [block].
 */
fun List<SearchResult>.updateMatchingComment(id: Long, block: (CommentModel) -> CommentModel): List<SearchResult> =
    map { item ->
        if (item is SearchResult.Comment && item.model.id == id) {
            item.copy(model = block(item.model))
        } else {
            item
        }
    }

/**
 * Returns a new list excluding any [SearchResult.Comment] matching [id].
 */
fun List<SearchResult>.removeMatchingComment(id: Long): List<SearchResult> =
    filterNot { item -> item is SearchResult.Comment && item.model.id == id }

/**
 * Returns a new list where any [SearchResult.Community] matching [id] is updated by invoking [block].
 */
fun List<SearchResult>.updateMatchingCommunity(
    id: Long,
    block: (CommunityModel) -> CommunityModel,
): List<SearchResult> = map { item ->
    if (item is SearchResult.Community && item.model.id == id) {
        item.copy(model = block(item.model))
    } else {
        item
    }
}

/**
 * Returns a new list excluding any [SearchResult.Community] matching [id].
 */
fun List<SearchResult>.removeMatchingCommunity(id: Long): List<SearchResult> =
    filterNot { item -> item is SearchResult.Community && item.model.id == id }
