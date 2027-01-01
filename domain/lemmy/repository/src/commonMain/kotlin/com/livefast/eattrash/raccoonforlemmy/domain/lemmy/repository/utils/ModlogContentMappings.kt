package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AdminPurgeCommentView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AdminPurgeCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AdminPurgePersonView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AdminPurgePostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModFeaturePostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModLockPostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemoveCommentView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemovePostView
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ModlogItem

internal fun AdminPurgeCommunityView.toDto() = ModlogItem.AdminPurgeCommunity(
    id = adminPurgeCommunity.id,
    date = adminPurgeCommunity.date,
    admin = admin?.toModel(),
)

internal fun AdminPurgeCommentView.toDto() = ModlogItem.AdminPurgeComment(
    id = adminPurgeComment.id,
    date = adminPurgeComment.date,
    admin = admin?.toModel(),
    post = post.toModel(),
)

internal fun AdminPurgePersonView.toDto() = ModlogItem.AdminPurgePerson(
    id = adminPurgePerson.id,
    date = adminPurgePerson.date,
    admin = admin?.toModel(),
)

internal fun AdminPurgePostView.toDto() = ModlogItem.AdminPurgePost(
    id = adminPurgePost.id,
    date = adminPurgePost.date,
    admin = admin?.toModel(),
)

internal fun ModFeaturePostView.toDto() = ModlogItem.ModFeaturePost(
    id = modFeaturePost.id,
    date = modFeaturePost.date,
    featured = modFeaturePost.featured,
    moderator = moderator?.toModel(),
    post = post.toModel(),
)

internal fun ModLockPostView.toDto() = ModlogItem.ModLockPost(
    id = modLockPost.id,
    date = modLockPost.date,
    locked = modLockPost.locked,
    moderator = moderator?.toModel(),
    post = post.toModel(),
)

internal fun ModRemovePostView.toDto() = ModlogItem.ModRemovePost(
    id = modRemovePost.id,
    date = modRemovePost.date,
    removed = modRemovePost.removed,
    moderator = moderator?.toModel(),
    post = post.toModel(),
)

internal fun ModRemoveCommentView.toDto() = ModlogItem.ModRemoveComment(
    id = modRemoveComment.id,
    date = modRemoveComment.date,
    removed = modRemoveComment.removed,
    moderator = moderator?.toModel(),
    comment = comment.toModel(),
    post = post.toModel(),
)
