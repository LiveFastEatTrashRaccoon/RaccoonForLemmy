package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLemmyItemCache(
    @Named("postCache") private val postCache: LocalItemCache<PostModel>,
    @Named("communityCache") private val communityCache: LocalItemCache<CommunityModel>,
    @Named("commentCache") private val commentCache: LocalItemCache<CommentModel>,
    @Named("userCache") private val userCache: LocalItemCache<UserModel>,
) : LemmyItemCache {
    override suspend fun putPost(value: PostModel) = postCache.put(value = value, key = value.id)

    override suspend fun getPost(id: Long): PostModel? = postCache.get(id)

    override suspend fun putComment(value: CommentModel) {
        commentCache.put(value = value, key = value.id)
    }

    override suspend fun getComment(id: Long): CommentModel? = commentCache.get(id)

    override suspend fun putCommunity(value: CommunityModel) {
        communityCache.put(value = value, key = value.id)
    }

    override suspend fun getCommunity(id: Long): CommunityModel? = communityCache.get(id)

    override suspend fun putUser(value: UserModel) {
        userCache.put(value = value, key = value.id)
    }

    override suspend fun getUser(id: Long): UserModel? = userCache.get(id)
}
