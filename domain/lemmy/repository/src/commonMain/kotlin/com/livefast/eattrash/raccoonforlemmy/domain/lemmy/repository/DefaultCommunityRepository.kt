package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AddModToCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BanFromCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CreateCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.DeleteCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.EditCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.FollowCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.HideCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PurgeCommunityForm
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultCommunityRepository(
    @Named("default") private val services: ServiceProvider,
    @Named("custom") private val customServices: ServiceProvider,
) : CommunityRepository {
    override suspend fun search(
        query: String,
        auth: String?,
        page: Int,
        limit: Int,
        communityId: Long?,
        instance: String?,
        listingType: ListingType,
        sortType: SortType,
        resultType: SearchResultType,
    ): List<SearchResult> = try {
        val searchResponse =
            if (instance.isNullOrEmpty()) {
                services.v3.search.search(
                    authHeader = auth.toAuthHeader(),
                    q = query,
                    auth = auth,
                    page = page,
                    limit = limit,
                    communityId = communityId,
                    type = resultType.toDto(),
                    listingType = listingType.toDto(),
                    sort = sortType.toDto(),
                )
            } else {
                customServices.changeInstance(instance)
                customServices.v3.search.search(
                    authHeader = auth.toAuthHeader(),
                    q = query,
                    auth = auth,
                    page = page,
                    limit = limit,
                    communityId = communityId,
                    type = resultType.toDto(),
                    listingType = listingType.toDto(),
                    sort = sortType.toDto(),
                )
            }
        buildList<SearchResult> {
            val posts = searchResponse.posts.map { it.toModel() }
            this += posts.map { SearchResult.Post(it) }

            val comments = searchResponse.comments.map { it.toModel() }
            this += comments.map { SearchResult.Comment(it) }

            val communities = searchResponse.communities.map { it.toModel() }
            this += communities.map { SearchResult.Community(it) }

            val users = searchResponse.users.map { it.toModel() }
            this += users.map { SearchResult.User(it) }
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        emptyList()
    }

    override suspend fun getList(instance: String, page: Int, limit: Int, sortType: SortType): List<CommunityModel> =
        try {
            customServices.changeInstance(instance)
            val response =
                customServices.v3.community.getAll(
                    page = page,
                    limit = limit,
                    sort = sortType.toDto(),
                )
            response.communities.map {
                it.toModel()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptyList()
        }

    override suspend fun getResolved(query: String, auth: String?): CommunityModel? = try {
        val resolveResponse =
            services.v3.search.resolveObject(
                authHeader = auth.toAuthHeader(),
                q = query,
            )
        resolveResponse.community?.toModel()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }

    override suspend fun getSubscribed(auth: String?, page: Int, limit: Int, query: String): List<CommunityModel> =
        try {
            val response =
                services.v3.search.search(
                    authHeader = auth.toAuthHeader(),
                    q = query,
                    auth = auth,
                    page = page,
                    limit = limit,
                    type = SearchResultType.Communities.toDto(),
                    listingType = ListingType.Subscribed.toDto(),
                )
            response.communities.map { it.toModel() }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptyList()
        }

    override suspend fun get(auth: String?, id: Long?, name: String?, instance: String?): CommunityModel? = try {
        val response =
            if (instance.isNullOrEmpty()) {
                services.v3.community.get(
                    authHeader = auth.toAuthHeader(),
                    auth = auth,
                    id = id,
                    name = name,
                )
            } else {
                customServices.changeInstance(instance)
                customServices.v3.community.get(name = name)
            }
        response.communityView.toModel()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }

    override suspend fun getModerators(auth: String?, id: Long?): List<UserModel> = try {
        val response =
            services.v3.community.get(
                authHeader = auth.toAuthHeader(),
                auth = auth,
                id = id,
            )
        response.moderators.map {
            it.moderator.toModel()
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        emptyList()
    }

    override suspend fun subscribe(auth: String?, id: Long): CommunityModel? = try {
        val data =
            FollowCommunityForm(
                auth = auth.orEmpty(),
                communityId = id,
                follow = true,
            )
        val response =
            services.v3.community.follow(
                authHeader = auth.toAuthHeader(),
                form = data,
            )
        response.communityView.toModel()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }

    override suspend fun unsubscribe(auth: String?, id: Long): CommunityModel? = try {
        val data =
            FollowCommunityForm(
                auth = auth.orEmpty(),
                communityId = id,
                follow = false,
            )
        val response =
            services.v3.community.follow(
                authHeader = auth.toAuthHeader(),
                form = data,
            )
        response.communityView.toModel()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }

    override suspend fun block(id: Long, blocked: Boolean, auth: String?) {
        val data =
            BlockCommunityForm(
                communityId = id,
                block = blocked,
                auth = auth.orEmpty(),
            )
        services.v3.community.block(
            authHeader = auth.toAuthHeader(),
            form = data,
        )
    }

    override suspend fun banUser(
        auth: String?,
        userId: Long,
        communityId: Long,
        ban: Boolean,
        removeData: Boolean,
        reason: String?,
        expires: Long?,
    ): UserModel? = try {
        val data =
            BanFromCommunityForm(
                auth = auth.orEmpty(),
                ban = ban,
                removeData = removeData,
                personId = userId,
                communityId = communityId,
                reason = reason,
                expires = expires,
            )
        val response =
            services.v3.community.ban(
                authHeader = auth.toAuthHeader(),
                form = data,
            )
        response.personView.toModel().copy(banned = ban)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }

    override suspend fun addModerator(
        auth: String?,
        communityId: Long,
        userId: Long,
        added: Boolean,
    ): List<UserModel> = try {
        val data =
            AddModToCommunityForm(
                auth = auth.orEmpty(),
                added = added,
                personId = userId,
                communityId = communityId,
            )
        val response =
            services.v3.community.addMod(
                authHeader = auth.toAuthHeader(),
                form = data,
            )
        response.moderators
            ?.map {
                it.moderator.toModel()
            }.orEmpty()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        emptyList()
    }

    override suspend fun create(auth: String?, community: CommunityModel): CommunityModel {
        val data =
            CreateCommunityForm(
                name = community.name,
                icon = community.icon,
                banner = community.banner,
                title = community.name,
                description = community.description,
                nsfw = community.nsfw,
                postingRestrictedToMods = community.postingRestrictedToMods,
            )
        val res =
            services.v3.community.create(
                authHeader = auth.toAuthHeader(),
                form = data,
            )
        return res.communityView.toModel()
    }

    override suspend fun update(auth: String?, community: CommunityModel) {
        val data =
            EditCommunityForm(
                communityId = community.id,
                icon = community.icon,
                banner = community.banner,
                title = community.title,
                description = community.description,
                nsfw = community.nsfw,
                postingRestrictedToMods = community.postingRestrictedToMods,
            )
        services.v3.community.edit(
            authHeader = auth.toAuthHeader(),
            form = data,
        )
    }

    override suspend fun delete(auth: String, communityId: Long) {
        val data =
            DeleteCommunityForm(
                communityId = communityId,
                deleted = true,
            )
        services.v3.community.delete(
            form = data,
            authHeader = auth.toAuthHeader(),
        )
    }

    override suspend fun hide(auth: String?, communityId: Long, hidden: Boolean, reason: String?) {
        val data =
            HideCommunityForm(
                communityId = communityId,
                reason = reason,
                hidden = hidden,
            )
        val response =
            services.v3.community.hide(
                form = data,
                authHeader = auth.toAuthHeader(),
            )
        require(response.success)
    }

    override suspend fun purge(auth: String?, communityId: Long, reason: String?) {
        val data =
            PurgeCommunityForm(
                communityId = communityId,
                reason = reason,
            )
        val response =
            services.v3.community.purge(
                form = data,
                authHeader = auth.toAuthHeader(),
            )
        require(response.success)
    }
}
