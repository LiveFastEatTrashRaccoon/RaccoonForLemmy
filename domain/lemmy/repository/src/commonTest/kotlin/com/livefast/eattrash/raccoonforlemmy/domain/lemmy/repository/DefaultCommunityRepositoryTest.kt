package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.AddModToCommunityResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BanFromCommunityResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockCommunityResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetCommunityResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListCommunitiesResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ResolveObjectResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SearchResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SearchType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommunityServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResult
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class DefaultCommunityRepositoryTest {
    private val communityServiceV3 = mock<CommunityServiceV3>()
    private val searchServiceV3 = mock<SearchServiceV3>()
    private val siteServiceV3 = mock<SiteServiceV3>()
    private val v3Services =
        mock<V3> {
            every { community } returns communityServiceV3
            every { search } returns searchServiceV3
            every { site } returns siteServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
        }
    private val customServiceProvider =
        mock<ServiceProvider>(MockMode.autoUnit) {
            every { v3 } returns v3Services
        }
    private val sut =
        DefaultCommunityRepository(
            services = serviceProvider,
            customServices = customServiceProvider,
        )

    @Test
    fun `given success when search then result is as expected`() = runTest {
        everySuspend {
            searchServiceV3.search(
                authHeader = any(),
                auth = any(),
                q = any(),
                communityId = any(),
                communityName = any(),
                creatorId = any(),
                type = any(),
                sort = any(),
                listingType = any(),
                page = any(),
                limit = any(),
            )
        } returns
            SearchResponse(
                type = SearchType.Communities,
                comments = emptyList(),
                posts = emptyList(),
                communities = listOf(fakeCommunityView()),
                users = emptyList(),
            )

        val token = AUTH_TOKEN
        val query = "q"
        val res =
            sut.search(
                query = query,
                auth = token,
                page = 1,
                params =
                CommunitySearchParams(
                    limit = 20,
                    listingType = ListingType.All,
                    sortType = SortType.Active,
                    resultType = SearchResultType.Communities,
                ),
            )

        assertEquals(1, res.size)
        assertIs<SearchResult.Community>(res.first())
        verifySuspend {
            searchServiceV3.search(
                authHeader = token.toAuthHeader(),
                auth = token,
                q = query,
                communityId = null,
                communityName = null,
                creatorId = null,
                type = SearchType.Communities,
                sort = SortType.Active.toDto(),
                listingType = ListingType.All.toDto(),
                page = 1,
                limit = 20,
            )
        }
        verifyNoMoreCalls(customServiceProvider)
    }

    @Test
    fun `given success when get list then result is as expected`() = runTest {
        everySuspend {
            communityServiceV3.getAll(
                authHeader = any(),
                auth = any(),
                sort = any(),
                page = any(),
                limit = any(),
                showNsfw = any(),
            )
        } returns ListCommunitiesResponse(communities = listOf(fakeCommunityView()))

        val otherInstance = "other-instance"
        val res =
            sut.getList(
                page = 1,
                instance = otherInstance,
                limit = 20,
                sortType = SortType.Active,
            )

        assertEquals(1, res.size)
        verify {
            customServiceProvider.changeInstance(otherInstance)
        }
        verifySuspend {
            communityServiceV3.getAll(
                authHeader = null,
                auth = null,
                page = 1,
                showNsfw = any(),
                limit = 20,
                sort = SortType.Active.toDto(),
            )
        }
        verifyNoMoreCalls(serviceProvider)
    }

    @Test
    fun `given success when get resolved then result is as expected`() = runTest {
        everySuspend {
            searchServiceV3.resolveObject(
                authHeader = any(),
                q = any(),
            )
        } returns ResolveObjectResponse(community = fakeCommunityView())

        val token = AUTH_TOKEN
        val query = "q"
        val res =
            sut.getResolved(
                query = query,
                auth = token,
            )

        assertNotNull(res)
        verifySuspend {
            searchServiceV3.resolveObject(
                authHeader = token.toAuthHeader(),
                q = query,
            )
        }
    }

    @Test
    fun `given success when get subscribed then result is as expected`() = runTest {
        everySuspend {
            searchServiceV3.search(
                authHeader = any(),
                auth = any(),
                q = any(),
                communityId = any(),
                communityName = any(),
                creatorId = any(),
                type = any(),
                sort = any(),
                listingType = any(),
                page = any(),
                limit = any(),
            )
        } returns
            SearchResponse(
                type = SearchType.Communities,
                comments = emptyList(),
                posts = emptyList(),
                communities = listOf(fakeCommunityView()),
                users = emptyList(),
            )

        val token = AUTH_TOKEN
        val res =
            sut.getSubscribed(
                auth = token,
                page = 1,
            )

        assertEquals(1, res.size)
        verifySuspend {
            searchServiceV3.search(
                authHeader = token.toAuthHeader(),
                auth = token,
                q = "",
                communityId = null,
                communityName = null,
                creatorId = null,
                type = SearchType.Communities,
                sort = null,
                listingType = ListingType.Subscribed.toDto(),
                page = 1,
                limit = 20,
            )
        }
    }

    @Test
    fun `given success when get then result is as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.get(
                authHeader = any(),
                auth = any(),
                id = any(),
                name = any(),
            )
        } returns
            GetCommunityResponse(
                communityView = fakeCommunityView(community = fakeCommunity(id = communityId)),
                moderators = emptyList(),
                discussionLanguages = emptyList(),
            )

        val token = AUTH_TOKEN
        val res =
            sut.get(
                auth = token,
                id = communityId,
            )

        assertNotNull(res)
        assertEquals(communityId, res.id)
        verifySuspend {
            communityServiceV3.get(
                id = communityId,
                name = null,
                auth = token,
                authHeader = token.toAuthHeader(),
            )
        }
    }

    @Test
    fun `given success when get moderators then result is as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.get(
                authHeader = any(),
                auth = any(),
                id = any(),
                name = any(),
            )
        } returns
            GetCommunityResponse(
                communityView = fakeCommunityView(community = fakeCommunity(id = communityId)),
                moderators = listOf(fakeCommunityModeratorView()),
                discussionLanguages = emptyList(),
            )

        val token = AUTH_TOKEN
        val res =
            sut.getModerators(
                auth = token,
                id = communityId,
            )

        assertEquals(1, res.size)
        verifySuspend {
            communityServiceV3.get(
                id = communityId,
                name = null,
                auth = token,
                authHeader = token.toAuthHeader(),
            )
        }
    }

    @Test
    fun `given success when subscribe then result is as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.follow(any(), any())
        } returns fakeCommunityResponse(fakeCommunityView(community = fakeCommunity(id = communityId)))

        val token = AUTH_TOKEN
        val res =
            sut.subscribe(
                auth = token,
                id = communityId,
            )

        assertNotNull(res)
        assertEquals(communityId, res.id)
        verifySuspend {
            communityServiceV3.follow(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.communityId == communityId && data.follow
                },
            )
        }
    }

    @Test
    fun `given success when unsubscribe then result is as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.follow(any(), any())
        } returns fakeCommunityResponse(fakeCommunityView(community = fakeCommunity(id = communityId)))

        val token = AUTH_TOKEN
        val res =
            sut.unsubscribe(
                auth = token,
                id = communityId,
            )

        assertNotNull(res)
        assertEquals(communityId, res.id)
        verifySuspend {
            communityServiceV3.follow(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.communityId == communityId && !data.follow
                },
            )
        }
    }

    @Test
    fun `given success when block then result is as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.block(any(), any())
        } returns BlockCommunityResponse(communityView = fakeCommunityView(), blocked = true)
        val token = AUTH_TOKEN

        sut.block(
            auth = token,
            id = communityId,
            blocked = true,
        )

        verifySuspend {
            communityServiceV3.block(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.communityId == communityId && data.block
                },
            )
        }
    }

    @Test
    fun `given success when ban user then interactions are as expected`() = runTest {
        val communityId = 1L
        val userId = 2L
        everySuspend {
            communityServiceV3.ban(any(), any())
        } returns BanFromCommunityResponse(personView = fakePersonView(), banned = true)

        val token = AUTH_TOKEN
        sut.banUser(
            auth = token,
            params =
            BanUserParams(
                communityId = communityId,
                userId = userId,
                ban = true,
            ),
        )

        verifySuspend {
            communityServiceV3.ban(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.communityId == communityId &&
                        data.personId == userId &&
                        data.ban
                },
            )
        }
    }

    @Test
    fun `given success when add moderator then interactions are as expected`() = runTest {
        val communityId = 1L
        val userId = 2L
        everySuspend {
            communityServiceV3.addMod(any(), any())
        } returns AddModToCommunityResponse(moderators = emptyList())

        val token = AUTH_TOKEN
        sut.addModerator(
            auth = token,
            communityId = communityId,
            userId = userId,
            added = true,
        )

        verifySuspend {
            communityServiceV3.addMod(
                authHeader = token.toAuthHeader(),
                form =
                matches { data ->
                    data.communityId == communityId &&
                        data.personId == userId &&
                        data.added
                },
            )
        }
    }

    @Test
    fun `given success when update then interactions are as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.edit(any(), any())
        } returns fakeCommunityResponse()

        val token = AUTH_TOKEN
        val newName = "fake-community-name"
        val data = CommunityModel(id = communityId, title = newName)
        sut.update(
            auth = token,
            community = data,
        )

        verifySuspend {
            communityServiceV3.edit(
                authHeader = token.toAuthHeader(),
                form =
                matches { form ->
                    form.communityId == communityId && form.title == newName
                },
            )
        }
    }

    @Test
    fun `given success when create then interactions are as expected`() = runTest {
        everySuspend {
            communityServiceV3.create(any(), any())
        } returns fakeCommunityResponse()

        val token = AUTH_TOKEN
        val newName = "fake-community-name"
        val data = CommunityModel(name = newName)

        val res =
            sut.create(
                auth = token,
                community = data,
            )

        assertNotNull(res)
        verifySuspend {
            communityServiceV3.create(
                authHeader = token.toAuthHeader(),
                form =
                matches { form ->
                    form.name == newName
                },
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.delete(any(), any())
        } returns fakeCommunityResponse()

        sut.delete(
            auth = AUTH_TOKEN,
            communityId = communityId,
        )

        verifySuspend {
            communityServiceV3.delete(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.communityId == 1L && it.deleted
                },
            )
        }
    }

    @Test
    fun `when hide then interactions are as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.hide(any(), any())
        } returns SuccessResponse(success = true)

        sut.hide(
            auth = AUTH_TOKEN,
            communityId = communityId,
            hidden = true,
            reason = "fake-reason",
        )

        verifySuspend {
            communityServiceV3.hide(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.communityId == 1L &&
                        it.hidden &&
                        it.reason == "fake-reason"
                },
            )
        }
    }

    @Test
    fun `when purge then interactions are as expected`() = runTest {
        val communityId = 1L
        everySuspend {
            communityServiceV3.purge(any(), any())
        } returns SuccessResponse(success = true)

        sut.purge(
            auth = AUTH_TOKEN,
            communityId = communityId,
            reason = "fake-reason",
        )

        verifySuspend {
            communityServiceV3.purge(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.communityId == 1L && it.reason == "fake-reason"
                },
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-token"
    }
}
