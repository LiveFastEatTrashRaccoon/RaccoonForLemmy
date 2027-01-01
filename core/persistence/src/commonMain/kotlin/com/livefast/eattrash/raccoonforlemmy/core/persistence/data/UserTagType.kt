package com.livefast.eattrash.raccoonforlemmy.core.persistence.data

private const val TAG_TYPE_REGULAR = 0
private const val TAG_TYPE_ADMIN = 1
private const val TAG_TYPE_BOT = 2
private const val TAG_TYPE_ME = 3
private const val TAG_TYPE_MODERATOR = 4
private const val TAG_TYPE_ORIGINAL_POSTER = 5

sealed interface UserTagType {
    data object Admin : UserTagType

    data object Bot : UserTagType

    data object Me : UserTagType

    data object Moderator : UserTagType

    data object OriginalPoster : UserTagType

    data object Regular : UserTagType
}

fun UserTagType.toInt(): Int = when (this) {
    UserTagType.Admin -> TAG_TYPE_ADMIN
    UserTagType.Bot -> TAG_TYPE_BOT
    UserTagType.Me -> TAG_TYPE_ME
    UserTagType.Moderator -> TAG_TYPE_MODERATOR
    UserTagType.OriginalPoster -> TAG_TYPE_ORIGINAL_POSTER
    else -> TAG_TYPE_REGULAR
}

fun Int.toUserTagType(): UserTagType = when (this) {
    TAG_TYPE_ADMIN -> UserTagType.Admin
    TAG_TYPE_BOT -> UserTagType.Bot
    TAG_TYPE_ME -> UserTagType.Me
    TAG_TYPE_MODERATOR -> UserTagType.Moderator
    TAG_TYPE_ORIGINAL_POSTER -> UserTagType.OriginalPoster
    else -> UserTagType.Regular
}
