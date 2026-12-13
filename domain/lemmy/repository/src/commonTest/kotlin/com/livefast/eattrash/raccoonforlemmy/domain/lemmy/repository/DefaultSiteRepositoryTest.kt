package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockInstanceResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteMetadataResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Language
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.MyUserInfo
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SaveUserSettingsResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SiteMetadata
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.AccountServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.V4
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountSettingsModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DefaultSiteRepositoryTest {
    private val siteServiceV3 = mock<SiteServiceV3>()
    private val postServiceV3 = mock<PostServiceV3>()
    private val userServiceV3 = mock<UserServiceV3>()
    private val accountServiceV4 = mock<AccountServiceV4>()
    private val v3Services =
        mock<V3> {
            every { site } returns siteServiceV3
            every { post } returns postServiceV3
            every { user } returns userServiceV3
        }
    private val v4Services =
        mock<V4> {
            every { account } returns accountServiceV4
        }
    private val serviceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
            every { v4 } returns v4Services
            every { currentInstance } returns "feddit.it"
        }
    private val customServiceProvider =
        mock<ServiceProvider> {
            every { v3 } returns v3Services
            every { currentInstance } returns "lemmy.ml"
        }
    private val siteVersionDataSource =
        mock<SiteVersionDataSource> {
            everySuspend {
                isAtLeast(
                    major = any(),
                    minor = any(),
                    patch = any(),
                    otherInstance = any(),
                )
            } returns false
        }

    private val sut =
        DefaultSiteRepository(
            services = serviceProvider,
            customServices = customServiceProvider,
            siteVersionDataSource = siteVersionDataSource,
        )

    @Test
    fun `given V3 when get current user then result and interactions are as expected`() = runTest {
        val userId = 1L
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns
            GetSiteResponse(
                myUser =
                MyUserInfo(
                    localUserView = fakeLocalUserView(person = fakePerson(id = userId)),
                ),
            )

        val res = sut.getCurrentUser(auth = AUTH_TOKEN)

        assertNotNull(res)
        assertEquals(userId, res.id)
        verifySuspend {
            siteServiceV3.get(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
            )
        }
        verifyNoMoreCalls(accountServiceV4)
    }

    @Test
    fun `given V4 when get current user then result and interactions are as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true
        val userId = 1L
        everySuspend {
            accountServiceV4.get(authHeader = any())
        } returns
            MyUserInfo(
                localUserView = fakeLocalUserView(person = fakePerson(id = userId)),
            )

        val res = sut.getCurrentUser(auth = AUTH_TOKEN)

        assertNotNull(res)
        assertEquals(userId, res.id)
        verifySuspend {
            accountServiceV4.get(authHeader = AUTH_TOKEN.toAuthHeader())
        }
        verifyNoMoreCalls(siteServiceV3)
    }

    @Test
    fun `when get site version then result and interactions are as expected`() = runTest {
        val versionValue = "0.19.1"
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns GetSiteResponse(version = versionValue)

        val res = sut.getSiteVersion()

        assertEquals(versionValue, res)
        verifySuspend {
            siteServiceV3.get()
        }
    }

    @Test
    fun `when block then result and interactions are as expected`() = runTest {
        val instanceId = 1L
        everySuspend {
            siteServiceV3.block(authHeader = any(), form = any())
        } returns BlockInstanceResponse(blocked = true)

        sut.block(
            auth = AUTH_TOKEN,
            id = instanceId,
            blocked = true,
        )

        verifySuspend {
            siteServiceV3.block(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.block && it.instanceId == instanceId
                },
            )
        }
    }

    @Test
    fun `when get metadata then result and interactions are as expected`() = runTest {
        val instanceTitle = "feddit.it"
        val siteMetadata = SiteMetadata(title = instanceTitle)
        everySuspend {
            postServiceV3.getSiteMetadata(any(), any())
        } returns GetSiteMetadataResponse(metadata = siteMetadata)

        val res = sut.getMetadata("https://$instanceTitle")

        assertNotNull(res)
        assertEquals(instanceTitle, res.title)
        verifySuspend {
            postServiceV3.getSiteMetadata(
                url = "https://$instanceTitle",
            )
        }
    }

    @Test
    fun `when get languages then result and interactions are as expected`() = runTest {
        val languages = listOf(Language(id = 0, code = "en", name = "English"))
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns GetSiteResponse(allLanguages = languages)

        val res = sut.getLanguages(auth = AUTH_TOKEN)

        assertEquals(1, res.size)
        assertEquals(0L, res.first().id)
        assertEquals("en", res.first().code)
        verifySuspend {
            siteServiceV3.get(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
            )
        }
    }

    @Test
    fun `when get account settings then result and interactions are as expected`() = runTest {
        val personBio = "fake-bio"
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns
            GetSiteResponse(
                myUser =
                MyUserInfo(
                    localUserView = fakeLocalUserView(person = fakePerson(bio = personBio)),
                ),
            )

        val res = sut.getAccountSettings(auth = AUTH_TOKEN)

        assertNotNull(res)
        assertEquals(personBio, res.bio)
        verifySuspend {
            siteServiceV3.get(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
            )
        }
    }

    @Test
    fun `when update account settings then result and interactions are as expected`() = runTest {
        val personBio = "fake-bio"
        everySuspend {
            userServiceV3.saveUserSettings(authHeader = any(), form = any())
        } returns SaveUserSettingsResponse()

        sut.updateAccountSettings(
            auth = AUTH_TOKEN,
            value = AccountSettingsModel(bio = personBio),
        )

        verifySuspend {
            userServiceV3.saveUserSettings(
                authHeader = AUTH_TOKEN.toAuthHeader(),
                form =
                matches {
                    it.bio == personBio
                },
            )
        }
    }

    @Test
    fun `when get bans then result and interactions are as expected`() = runTest {
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns
            GetSiteResponse(
                myUser =
                MyUserInfo(
                    personBlocks = listOf(fakePersonBlockView(targetId = 1L)),
                    communityBlocks = listOf(fakeCommunityBlockView(communityId = 2L)),
                    instanceBlocks = listOf(fakeInstanceBlockView(instanceId = 3L)),
                ),
            )
        val res = sut.getBans(auth = AUTH_TOKEN)

        assertNotNull(res)
        assertTrue(res.users.isNotEmpty())
        assertEquals(1L, res.users.first().id)
        assertTrue(res.communities.isNotEmpty())
        assertEquals(2L, res.communities.first().id)
        assertTrue(res.instances.isNotEmpty())
        assertEquals(3L, res.instances.first().id)
        verifySuspend {
            siteServiceV3.get(
                auth = AUTH_TOKEN,
                authHeader = AUTH_TOKEN.toAuthHeader(),
            )
        }
    }

    @Test
    fun `when get admins then result and interactions are as expected`() = runTest {
        everySuspend {
            siteServiceV3.get(auth = any(), authHeader = any())
        } returns GetSiteResponse(admins = listOf(fakePersonView(person = fakePerson(id = 1L))))

        val res = sut.getAdmins()

        assertTrue(res.isNotEmpty())
        assertEquals(1L, res.first().id)
    }

    companion object {
        private const val AUTH_TOKEN = "fake-auth-token"
    }
}
