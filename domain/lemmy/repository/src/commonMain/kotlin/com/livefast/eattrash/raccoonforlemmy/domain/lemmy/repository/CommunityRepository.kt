package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel

interface CommunityRepository {
    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }

    suspend fun search(
        query: String = "",
        auth: String? = null,
        page: Int,
        params: CommunitySearchParams = CommunitySearchParams(),
    ): List<SearchResult>

    suspend fun getList(
        instance: String,
        page: Int,
        limit: Int = DEFAULT_PAGE_SIZE,
        sortType: SortType = SortType.Active,
    ): List<CommunityModel>

    suspend fun getResolved(query: String, auth: String? = null): CommunityModel?

    suspend fun getSubscribed(
        auth: String? = null,
        page: Int,
        limit: Int = DEFAULT_PAGE_SIZE,
        query: String = "",
    ): List<CommunityModel>

    suspend fun get(
        auth: String? = null,
        id: Long? = null,
        name: String? = null,
        instance: String? = null,
    ): CommunityModel?

    suspend fun getModerators(auth: String? = null, id: Long? = null): List<UserModel>

    suspend fun subscribe(auth: String? = null, id: Long): CommunityModel?

    suspend fun unsubscribe(auth: String? = null, id: Long): CommunityModel?

    suspend fun block(id: Long, blocked: Boolean, auth: String?)

    suspend fun banUser(auth: String?, params: BanUserParams): UserModel?

    suspend fun addModerator(auth: String? = null, communityId: Long, userId: Long, added: Boolean): List<UserModel>

    suspend fun create(auth: String? = null, community: CommunityModel): CommunityModel?

    suspend fun update(auth: String? = null, community: CommunityModel)

    suspend fun delete(auth: String, communityId: Long)

    suspend fun hide(auth: String?, communityId: Long, hidden: Boolean, reason: String? = null)

    suspend fun purge(auth: String?, communityId: Long, reason: String? = null)
}

data class CommunitySearchParams(
    val limit: Int = CommunityRepository.DEFAULT_PAGE_SIZE,
    val communityId: Long? = null,
    val instance: String? = null,
    val listingType: ListingType = ListingType.All,
    val sortType: SortType = SortType.Active,
    val resultType: SearchResultType = SearchResultType.All,
)

data class BanUserParams(
    val userId: Long,
    val communityId: Long,
    val ban: Boolean,
    val removeData: Boolean = false,
    val reason: String? = null,
    val expires: Long? = null,
)
