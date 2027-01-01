package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType

interface PostRepository {
    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }

    suspend fun getAll(
        auth: String? = null,
        page: Int,
        pageCursor: String? = null,
        params: PostQueryParams = PostQueryParams(),
    ): Pair<List<PostModel>, String?>?

    suspend fun get(id: Long, auth: String? = null, instance: String? = null): PostModel?

    fun asUpVoted(post: PostModel, voted: Boolean): PostModel

    suspend fun upVote(post: PostModel, auth: String, voted: Boolean): Boolean

    fun asDownVoted(post: PostModel, downVoted: Boolean): PostModel

    suspend fun downVote(post: PostModel, auth: String, downVoted: Boolean): Boolean

    fun asSaved(post: PostModel, saved: Boolean): PostModel

    suspend fun save(post: PostModel, auth: String, saved: Boolean): Boolean

    suspend fun create(communityId: Long, auth: String, content: PostContentParams)

    suspend fun edit(postId: Long, auth: String, content: PostContentParams)

    suspend fun setRead(read: Boolean, postId: Long, auth: String? = null): Boolean

    suspend fun hide(hidden: Boolean, postId: Long, auth: String? = null): Boolean

    suspend fun delete(id: Long, auth: String): PostModel?

    suspend fun restore(id: Long, auth: String): PostModel?

    suspend fun report(postId: Long, reason: String, auth: String)

    suspend fun featureInCommunity(postId: Long, auth: String, featured: Boolean): PostModel?

    suspend fun featureInInstance(postId: Long, auth: String, featured: Boolean): PostModel?

    suspend fun lock(postId: Long, auth: String, locked: Boolean): PostModel?

    suspend fun remove(postId: Long, auth: String, reason: String, removed: Boolean): PostModel?

    suspend fun getReports(
        auth: String,
        communityId: Long? = null,
        page: Int,
        limit: Int = DEFAULT_PAGE_SIZE,
        unresolvedOnly: Boolean = true,
    ): List<PostReportModel>?

    suspend fun resolveReport(reportId: Long, auth: String, resolved: Boolean): PostReportModel?

    suspend fun purge(auth: String?, postId: Long, reason: String? = null)

    suspend fun getResolved(query: String, auth: String?): PostModel?
}

data class PostQueryParams(
    val limit: Int = PostRepository.DEFAULT_PAGE_SIZE,
    val type: ListingType = ListingType.Local,
    val sort: SortType = SortType.Active,
    val communityId: Long? = null,
    val communityName: String? = null,
    val otherInstance: String? = null,
)

data class PostContentParams(
    val title: String,
    val body: String?,
    val url: String? = null,
    val nsfw: Boolean = false,
    val languageId: Long? = null,
)
