package com.livefast.eattrash.raccoonforlemmy.core.persistence.dao

import app.cash.sqldelight.Query
import com.livefast.eattrash.raccoonforlemmy.core.persistence.DraftEntity

interface DraftDao {
    fun getAllBy(type: Long, accountId: Long?): Query<DraftEntity>

    fun getBy(id: Long): Query<DraftEntity>

    fun create(params: DraftCreateParams)

    fun update(params: DraftUpdateParams)

    fun delete(id: Long)
}

data class DraftCreateParams(
    val type: Long,
    val body: String,
    val title: String?,
    val url: String?,
    val postId: Long?,
    val parentId: Long?,
    val communityId: Long?,
    val languageId: Long?,
    val nsfw: Long?,
    val date: Long?,
    val info: String?,
    val accountId: Long?,
)

data class DraftUpdateParams(
    val id: Long,
    val body: String,
    val title: String?,
    val url: String?,
    val communityId: Long?,
    val languageId: Long?,
    val nsfw: Long?,
    val date: Long?,
    val info: String?,
)
