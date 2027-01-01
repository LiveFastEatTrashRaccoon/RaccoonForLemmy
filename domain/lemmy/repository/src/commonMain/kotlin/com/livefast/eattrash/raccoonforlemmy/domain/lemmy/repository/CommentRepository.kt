package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType

interface CommentRepository {
    companion object {
        const val DEFAULT_PAGE_SIZE = 20
        const val MAX_COMMENT_DEPTH = 6
    }

    suspend fun getAll(
        auth: String? = null,
        page: Int,
        params: CommentQueryParams = CommentQueryParams(),
    ): List<CommentModel>?

    suspend fun getBy(id: Long, auth: String?, instance: String? = null): CommentModel?

    suspend fun getChildren(
        parentId: Long,
        auth: String? = null,
        params: CommentChildrenParams = CommentChildrenParams(),
    ): List<CommentModel>?

    fun asUpVoted(comment: CommentModel, voted: Boolean): CommentModel

    fun asUpVoted(mention: PersonMentionModel, voted: Boolean): PersonMentionModel

    suspend fun upVote(comment: CommentModel, auth: String, voted: Boolean): Boolean

    fun asDownVoted(comment: CommentModel, downVoted: Boolean): CommentModel

    fun asDownVoted(mention: PersonMentionModel, downVoted: Boolean): PersonMentionModel

    suspend fun downVote(comment: CommentModel, auth: String, downVoted: Boolean): Boolean

    fun asSaved(comment: CommentModel, saved: Boolean): CommentModel

    suspend fun save(comment: CommentModel, auth: String, saved: Boolean): Boolean

    suspend fun create(postId: Long, parentId: Long?, text: String, languageId: Long? = null, auth: String)

    suspend fun edit(commentId: Long, text: String, languageId: Long? = null, auth: String)

    suspend fun delete(commentId: Long, auth: String): CommentModel?

    suspend fun restore(commentId: Long, auth: String): CommentModel?

    suspend fun report(commentId: Long, reason: String, auth: String)

    suspend fun remove(commentId: Long, auth: String, removed: Boolean, reason: String): CommentModel?

    suspend fun distinguish(commentId: Long, auth: String, distinguished: Boolean): CommentModel?

    suspend fun getReports(
        auth: String,
        communityId: Long? = null,
        page: Int,
        limit: Int = PostRepository.DEFAULT_PAGE_SIZE,
        unresolvedOnly: Boolean = true,
    ): List<CommentReportModel>?

    suspend fun resolveReport(reportId: Long, auth: String, resolved: Boolean): CommentReportModel?

    suspend fun purge(auth: String?, commentId: Long, reason: String? = null)

    suspend fun getResolved(query: String, auth: String?): CommentModel?
}

data class CommentQueryParams(
    val postId: Long? = null,
    val instance: String? = null,
    val limit: Int = CommentRepository.DEFAULT_PAGE_SIZE,
    val type: ListingType = ListingType.All,
    val sort: SortType = SortType.New,
    val maxDepth: Int = CommentRepository.MAX_COMMENT_DEPTH,
)

data class CommentChildrenParams(
    val instance: String? = null,
    val limit: Int = CommentRepository.DEFAULT_PAGE_SIZE,
    val type: ListingType = ListingType.All,
    val sort: SortType = SortType.New,
    val maxDepth: Int = CommentRepository.MAX_COMMENT_DEPTH,
)
