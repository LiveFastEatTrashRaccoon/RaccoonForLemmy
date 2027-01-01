package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunitySearchParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostQueryParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserContentQueryParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserLikedPostsQueryParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@ContributesBinding(AppScope::class)
@Inject
class DefaultPostPaginationManager(
    private val identityRepository: IdentityRepository,
    private val accountRepository: AccountRepository,
    private val postRepository: PostRepository,
    private val communityRepository: CommunityRepository,
    private val userRepository: UserRepository,
    private val multiCommunityPaginator: MultiCommunityPaginator,
    private val domainBlocklistRepository: DomainBlocklistRepository,
    private val stopWordRepository: StopWordRepository,
    private val userTagHelper: UserTagHelper,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    notificationCenter: NotificationCenter,
) : PostPaginationManager {
    override var canFetchMore: Boolean = true
    override val history: MutableList<PostModel> = mutableListOf()

    private var specification: PostPaginationSpecification? = null
    private var currentPage: Int = 1
    private var pageCursor: String? = null
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
    private var blockedDomains: List<String>? = null
    private var stopWords: List<String>? = null

    init {
        notificationCenter
            .subscribe(NotificationCenterEvent.PostUpdated::class)
            .onEach { evt ->
                handlePostUpdate(evt.model)
            }.launchIn(scope)
    }

    override fun reset(specification: PostPaginationSpecification?) {
        this.specification = specification
        history.clear()
        canFetchMore = true
        currentPage = 1
        pageCursor = null
        multiCommunityPaginator.reset()
        blockedDomains = null
        stopWords = null
        (specification as? PostPaginationSpecification.MultiCommunity)?.also {
            multiCommunityPaginator.setCommunities(it.communityIds)
        }
    }

    override suspend fun loadNextPage(): List<PostModel> {
        val specification = specification ?: return emptyList()
        val auth = identityRepository.authToken.value.orEmpty()
        ensureFiltersLoaded()

        val result =
            fetchPosts(specification = specification, auth = auth)
                .applyPostFilters(specification = specification)

        history.addAll(result)
        // returns a copy of the whole history
        return history.toList()
    }

    private suspend fun ensureFiltersLoaded() {
        val accountId = accountRepository.getActive()?.id
        if (blockedDomains == null) {
            blockedDomains = domainBlocklistRepository.get(accountId)
        }
        if (stopWords == null) {
            stopWords = stopWordRepository.get(accountId)
        }
    }

    private suspend fun fetchPosts(specification: PostPaginationSpecification, auth: String): List<PostModel> =
        when (specification) {
            is PostPaginationSpecification.Listing ->
                advanceCursorPagination(
                    postRepository.getAll(
                        auth = auth,
                        page = currentPage,
                        pageCursor = pageCursor,
                        params =
                        PostQueryParams(
                            type = specification.listingType,
                            sort = specification.sortType,
                        ),
                    ),
                )

            is PostPaginationSpecification.Community ->
                advanceCursorPagination(fetchCommunityPosts(specification = specification, auth = auth))

            is PostPaginationSpecification.MultiCommunity -> {
                val itemList =
                    multiCommunityPaginator.loadNextPage(
                        auth = auth,
                        sort = specification.sortType,
                    )
                canFetchMore = multiCommunityPaginator.canFetchMore
                itemList
            }

            is PostPaginationSpecification.User ->
                advancePagePagination(
                    userRepository.getPosts(
                        auth = auth,
                        id = specification.id,
                        page = currentPage,
                        params =
                        UserContentQueryParams(
                            username = specification.name,
                            otherInstance = specification.otherInstance,
                            sort = SortType.New,
                        ),
                    ),
                )

            is PostPaginationSpecification.Votes ->
                advanceCursorPagination(
                    userRepository.getLikedPosts(
                        auth = auth,
                        page = currentPage,
                        pageCursor = pageCursor,
                        params =
                        UserLikedPostsQueryParams(
                            liked = specification.liked,
                            sort = SortType.New,
                        ),
                    ),
                )

            is PostPaginationSpecification.Saved ->
                advancePagePagination(
                    userRepository.getSavedPosts(
                        auth = auth,
                        page = currentPage,
                        sort = specification.sortType,
                        id = identityRepository.cachedUser?.id ?: 0,
                    ),
                )

            is PostPaginationSpecification.Hidden ->
                advanceCursorPagination(
                    userRepository.getHiddenPosts(
                        auth = auth,
                        page = currentPage,
                        pageCursor = pageCursor,
                        sort = SortType.New,
                    ),
                )
        }

    private suspend fun fetchCommunityPosts(
        specification: PostPaginationSpecification.Community,
        auth: String,
    ): Pair<List<PostModel>, String?>? = if (!specification.query.isNullOrEmpty()) {
        communityRepository
            .search(
                auth = auth,
                page = currentPage,
                query = specification.query,
                params =
                CommunitySearchParams(
                    communityId = specification.id,
                    sortType = specification.sortType,
                    resultType = SearchResultType.Posts,
                ),
            ).mapNotNull {
                (it as? SearchResult.Post)?.model
            } to null
    } else {
        postRepository.getAll(
            auth = auth,
            page = currentPage,
            pageCursor = pageCursor,
            params =
            PostQueryParams(
                otherInstance = specification.otherInstance,
                communityId = specification.id,
                communityName = specification.name,
                sort = specification.sortType,
            ),
        )
    }

    private fun advanceCursorPagination(pageResult: Pair<List<PostModel>, String?>?): List<PostModel> {
        val (itemList, nextPage) = pageResult ?: (null to null)
        if (!itemList.isNullOrEmpty()) {
            currentPage++
        }
        if (nextPage != null) {
            pageCursor = nextPage
        }
        canFetchMore = itemList?.isEmpty() != true
        return itemList.orEmpty()
    }

    private fun advancePagePagination(itemList: List<PostModel>?): List<PostModel> {
        if (!itemList.isNullOrEmpty()) {
            currentPage++
        }
        canFetchMore = itemList?.isEmpty() != true
        return itemList.orEmpty()
    }

    private suspend fun List<PostModel>.applyPostFilters(specification: PostPaginationSpecification): List<PostModel> =
        deduplicate()
            .filterNsfw(specification.includeNsfwOrDefault())
            .filterDeleted(includeCurrentCreator = specification.includeDeletedForCurrentCreator())
            .filterByUrlDomain()
            .filterByStopWords()
            .let { posts ->
                if (specification is PostPaginationSpecification.User) {
                    posts
                } else {
                    posts.withUserTags()
                }
            }

    private fun PostPaginationSpecification.includeNsfwOrDefault(): Boolean = when (this) {
        is PostPaginationSpecification.Listing -> includeNsfw

        is PostPaginationSpecification.Community -> includeNsfw

        is PostPaginationSpecification.MultiCommunity -> includeNsfw

        is PostPaginationSpecification.User -> includeNsfw

        is PostPaginationSpecification.Votes,
        is PostPaginationSpecification.Saved,
        is PostPaginationSpecification.Hidden,
        -> true
    }

    private fun PostPaginationSpecification.includeDeletedForCurrentCreator(): Boolean = when (this) {
        is PostPaginationSpecification.Community,
        is PostPaginationSpecification.MultiCommunity,
        is PostPaginationSpecification.Votes,
        -> true

        is PostPaginationSpecification.User -> includeDeleted

        is PostPaginationSpecification.Listing,
        is PostPaginationSpecification.Saved,
        is PostPaginationSpecification.Hidden,
        -> false
    }

    override fun extractState(): PostPaginationManagerState = DefaultPostPaginationManagerState(
        specification = specification,
        currentPage = currentPage,
        pageCursor = pageCursor,
        blockedDomains = blockedDomains,
        stopWords = stopWords,
        history = history,
    )

    override fun restoreState(state: PostPaginationManagerState) {
        (state as? DefaultPostPaginationManagerState)?.also {
            currentPage = it.currentPage
            specification = it.specification
            pageCursor = it.pageCursor
            history.clear()
            blockedDomains = it.blockedDomains
            stopWords = it.stopWords
            history.addAll(it.history)
        }
    }

    private fun List<PostModel>.deduplicate(): List<PostModel> = filter { p1 ->
        // prevents accidental duplication
        history.none { p2 -> p2.id == p1.id }
    }

    private fun List<PostModel>.filterNsfw(includeNsfw: Boolean): List<PostModel> = if (includeNsfw) {
        this
    } else {
        filter { post -> !post.nsfw }
    }

    private fun List<PostModel>.filterDeleted(includeCurrentCreator: Boolean = false): List<PostModel> {
        val currentUserId = identityRepository.cachedUser?.id
        return filter { post ->
            !post.deleted || (includeCurrentCreator && post.creator?.id == currentUserId)
        }
    }

    private fun List<PostModel>.filterByUrlDomain(): List<PostModel> = filter { post ->
        blockedDomains?.takeIf { it.isNotEmpty() }?.let { blockList ->
            blockList.none { domain -> post.url?.contains(domain) ?: true }
        } ?: true
    }

    private fun List<PostModel>.filterByStopWords(): List<PostModel> = filter { post ->
        stopWords?.takeIf { it.isNotEmpty() }?.let { stopWordList ->
            stopWordList.none { domain ->
                post.title.contains(
                    other = domain,
                    ignoreCase = true,
                )
            }
        } ?: true
    }

    private suspend fun List<PostModel>.withUserTags(): List<PostModel> = map {
        with(userTagHelper) {
            it.copy(
                creator = it.creator.withTags(),
            )
        }
    }

    private fun handlePostUpdate(post: PostModel) {
        val index = history.indexOfFirst { it.id == post.id }.takeIf { it >= 0 } ?: return
        history.removeAt(index)
        history.add(index, post)
    }
}
