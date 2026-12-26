package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import kotlin.jvm.JvmName

/**
 * Returns a new list where any [PostModel] matching [id] is updated by invoking [block].
 */
@JvmName("updateMatchingPost")
fun List<PostModel>.updateMatching(id: Long, block: (PostModel) -> PostModel): List<PostModel> = map {
    if (it.id == id) {
        block(it)
    } else {
        it
    }
}

/**
 * Returns a new list excluding any [PostModel] matching [id].
 */
@JvmName("removeMatchingPost")
fun List<PostModel>.removeMatching(id: Long): List<PostModel> = filterNot { it.id == id }

/**
 * Returns a new list where any [CommentModel] matching [id] is updated by invoking [block].
 */
@JvmName("updateMatchingComment")
fun List<CommentModel>.updateMatching(id: Long, block: (CommentModel) -> CommentModel): List<CommentModel> = map {
    if (it.id == id) {
        block(it)
    } else {
        it
    }
}

/**
 * Returns a new list excluding any [CommentModel] matching [id].
 */
@JvmName("removeMatchingComment")
fun List<CommentModel>.removeMatching(id: Long): List<CommentModel> = filterNot { it.id == id }

/**
 * Returns a new list where any [CommunityModel] matching [id] is updated by invoking [block].
 */
@JvmName("updateMatchingCommunity")
fun List<CommunityModel>.updateMatching(id: Long, block: (CommunityModel) -> CommunityModel): List<CommunityModel> =
    map {
        if (it.id == id) {
            block(it)
        } else {
            it
        }
    }

/**
 * Returns a new list excluding any [CommunityModel] matching [id].
 */
@JvmName("removeMatchingCommunity")
fun List<CommunityModel>.removeMatching(id: Long): List<CommunityModel> = filterNot { it.id == id }

/**
 * Returns a new list where any [PersonMentionModel] matching [id] is updated by invoking [block].
 */
@JvmName("updateMatchingPersonMention")
fun List<PersonMentionModel>.updateMatching(
    id: Long,
    block: (PersonMentionModel) -> PersonMentionModel,
): List<PersonMentionModel> = map {
    if (it.id == id) {
        block(it)
    } else {
        it
    }
}

/**
 * Returns a new list excluding any [PersonMentionModel] matching [id].
 */
@JvmName("removeMatchingPersonMention")
fun List<PersonMentionModel>.removeMatching(id: Long): List<PersonMentionModel> = filterNot { it.id == id }
