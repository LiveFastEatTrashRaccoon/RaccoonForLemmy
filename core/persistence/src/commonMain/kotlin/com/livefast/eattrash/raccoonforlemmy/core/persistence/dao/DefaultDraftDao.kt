package com.livefast.eattrash.raccoonforlemmy.core.persistence.dao

import app.cash.sqldelight.Query
import com.livefast.eattrash.raccoonforlemmy.core.persistence.DraftEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.DraftsQueries

internal class DefaultDraftDao(private val queries: DraftsQueries) : DraftDao {
    override fun getAllBy(type: Long, accountId: Long?): Query<DraftEntity> = queries.getAllBy(type, accountId)

    override fun getBy(id: Long): Query<DraftEntity> = queries.getBy(id)

    override fun create(params: DraftCreateParams) {
        queries.create(
            type = params.type,
            body = params.body,
            title = params.title,
            url = params.url,
            postId = params.postId,
            parentId = params.parentId,
            communityId = params.communityId,
            languageId = params.languageId,
            nsfw = params.nsfw,
            date = params.date,
            info = params.info,
            account_id = params.accountId,
        )
    }

    override fun update(params: DraftUpdateParams) {
        queries.update(
            body = params.body,
            title = params.title,
            url = params.url,
            communityId = params.communityId,
            languageId = params.languageId,
            nsfw = params.nsfw,
            date = params.date,
            info = params.info,
            id = params.id,
        )
    }

    override fun delete(id: Long) {
        queries.delete(id)
    }
}
