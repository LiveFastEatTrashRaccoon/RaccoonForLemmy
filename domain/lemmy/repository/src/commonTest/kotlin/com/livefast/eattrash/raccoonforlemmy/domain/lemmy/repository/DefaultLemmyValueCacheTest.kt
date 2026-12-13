package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.MyUserInfo
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultLemmyValueCacheTest {
    private val siteServiceV3 = mock<SiteServiceV3>()
    private val v3Services =
        mock<V3> {
            every { site } returns siteServiceV3
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
            every { currentInstance } returns "feddit.it"
        }
    private val sut =
        DefaultLemmyValueCache(
            services = serviceProvider,
        )

    @Test
    fun `when refresh then interactions are as expected`() = runTest {
        val userId = 1L
        everySuspend { siteServiceV3.get(any(), any()) } returns
            GetSiteResponse(
                myUser =
                MyUserInfo(
                    localUserView = fakeLocalUserView(person = fakePerson(id = userId)),
                    moderates = listOf(fakeCommunityModeratorView()),
                ),
                admins = listOf(fakePersonView(person = fakePerson(id = userId))),
                siteView =
                fakeSiteView(
                    communityCreationAdminOnly = true,
                    enableDownvotes = false,
                ),
            )

        sut.refresh(auth = AUTH_TOKEN)

        val isAdmin = sut.isCurrentUserAdmin.value
        val isCommunityCreationAdminOnly = sut.isCommunityCreationAdminOnly.value
        val isDownVoteEnabled = sut.isDownVoteEnabled.value
        val isCurrentUserModerator = sut.isCurrentUserModerator.value
        assertTrue(isAdmin)
        assertTrue(isCommunityCreationAdminOnly)
        assertFalse(isDownVoteEnabled)
        assertTrue(isCurrentUserModerator)

        verifySuspend {
            siteServiceV3.get(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
            )
        }
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
    }
}
